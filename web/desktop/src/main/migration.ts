import { existsSync, readFileSync, writeFileSync } from 'node:fs';
import { join } from 'node:path';
import type { BrowserWindow as BrowserWindowType, Cookie, CookiesSetDetails, Session } from 'electron';
import { HOST, LEGACY_HOST, SCHEME, serve } from './serve.ts';

/**
 * Safe, idempotent migration from legacy `persist:neptune` (`app://neptune`) to
 * canonical `persist:zura` (`app://zura`), translating legacy `opentune:*` and
 * `neptune:*` localStorage keys to `zura:*` while preserving cookies and sessions.
 */

export const LEGACY_PARTITION = 'persist:neptune';
export const ZURA_PARTITION = 'persist:zura';
export const MIGRATION_MARKER = 'zura-partition-migration.json';

const LEGACY_PREFIXES = ['opentune:', 'neptune:'] as const;

/** Translates a single legacy storage key (`opentune:*` or `neptune:*`) to `zura:*`. */
export function translateStorageKey(key: string): string {
  for (const prefix of LEGACY_PREFIXES) {
    if (key.startsWith(prefix)) return `zura:${key.slice(prefix.length)}`;
  }
  return key;
}

/**
 * Merges legacy `localStorage` entries into `zura:*` entries without overwriting
 * any `zura:*` key already written on the target origin (idempotent).
 */
export function translateStorageEntries(
  legacyEntries: Record<string, string>,
  existingTarget: Record<string, string> = {},
): Record<string, string> {
  const out: Record<string, string> = {};
  // Prefer explicit zura:* keys first, then neptune:*, then opentune:* when both exist in legacy storage.
  const orderedKeys = Object.keys(legacyEntries).sort((a, b) => {
    const rank = (k: string) => (k.startsWith('zura:') ? 0 : k.startsWith('neptune:') ? 1 : k.startsWith('opentune:') ? 2 : 0);
    return rank(a) - rank(b);
  });
  for (const key of orderedKeys) {
    const targetKey = translateStorageKey(key);
    if (Object.prototype.hasOwnProperty.call(existingTarget, targetKey)) continue;
    if (Object.prototype.hasOwnProperty.call(out, targetKey)) continue;
    const value = legacyEntries[key];
    if (typeof value === 'string') out[targetKey] = value;
  }
  return out;
}

/** Builds Electron `cookies.set` details from a stored Chromium cookie. */
export function cookieToSetDetails(cookie: Cookie): CookiesSetDetails | null {
  const rawDomain = cookie.domain ?? '';
  const cleanHost = rawDomain.replace(/^\./, '').trim();
  if (!cleanHost) return null;
  const scheme = cookie.secure ? 'https' : 'http';
  const path = cookie.path?.startsWith('/') ? cookie.path : `/${cookie.path ?? ''}`;
  const details: CookiesSetDetails = {
    url: `${scheme}://${cleanHost}${path}`,
    name: cookie.name,
    value: cookie.value,
    path,
    secure: Boolean(cookie.secure),
    httpOnly: Boolean(cookie.httpOnly),
  };
  if (!cookie.hostOnly && rawDomain) details.domain = rawDomain;
  if (typeof cookie.expirationDate === 'number') details.expirationDate = cookie.expirationDate;
  if (cookie.sameSite) details.sameSite = cookie.sameSite;
  return details;
}

function isAlreadyMigrated(markerPath: string): boolean {
  if (!existsSync(markerPath)) return false;
  try {
    const parsed = JSON.parse(readFileSync(markerPath, 'utf8')) as { version?: unknown };
    return parsed?.version === 1;
  } catch {
    return false;
  }
}

export interface PartitionMigrationDeps {
  userData: string;
  rendererDir: string;
  zuraSession: Session;
  fromPartition: (partition: string) => Session;
  createHiddenWindow: (session: Session) => BrowserWindowType;
}

export async function migrateLegacyElectronPartition(deps: PartitionMigrationDeps): Promise<void> {
  const markerPath = join(deps.userData, MIGRATION_MARKER);
  if (isAlreadyMigrated(markerPath)) return;

  const legacyPartitionDir = join(deps.userData, 'Partitions', 'neptune');
  if (!existsSync(legacyPartitionDir)) {
    writeFileSync(markerPath, `${JSON.stringify({ version: 1, status: 'fresh', completedAt: new Date().toISOString() }, null, 2)}\n`);
    return;
  }

  try {
    const legacySession = deps.fromPartition(LEGACY_PARTITION);

    // 1. Migrate cookies idempotently.
    let cookiesMigrated = 0;
    const cookies = await legacySession.cookies.get({}).catch(() => [] as Cookie[]);
    for (const cookie of cookies) {
      const details = cookieToSetDetails(cookie);
      if (!details) continue;
      const ok = await deps.zuraSession.cookies.set(details).then(() => true, () => false);
      if (ok) cookiesMigrated++;
    }

    // 2. Read localStorage from legacy `app://neptune` origin.
    legacySession.protocol.handle(SCHEME, (request) => serve(deps.rendererDir, request, LEGACY_HOST));
    let legacyEntries: Record<string, string> = {};
    const legacyWin = deps.createHiddenWindow(legacySession);
    try {
      await legacyWin.loadURL(`${SCHEME}://${LEGACY_HOST}/__zura_migrate__`);
      const dumped = (await legacyWin.webContents.executeJavaScript(
        '(() => { const out = {}; for (let i = 0; i < localStorage.length; i++) { const k = localStorage.key(i); if (k !== null) out[k] = localStorage.getItem(k) ?? ""; } return out; })()',
        true,
      )) as unknown;
      if (dumped && typeof dumped === 'object') legacyEntries = dumped as Record<string, string>;
    } finally {
      if (!legacyWin.isDestroyed()) legacyWin.destroy();
      try {
        legacySession.protocol.unhandle(SCHEME);
      } catch {
        /* already unhandled */
      }
    }

    // 3. Import translated `zura:*` keys into canonical `app://zura` origin without overwriting existing zura:* values.
    let keysMigrated = 0;
    if (Object.keys(legacyEntries).length > 0) {
      const targetWin = deps.createHiddenWindow(deps.zuraSession);
      try {
        await targetWin.loadURL(`${SCHEME}://${HOST}/__zura_migrate__`);
        const existing = ((await targetWin.webContents.executeJavaScript(
          '(() => { const out = {}; for (let i = 0; i < localStorage.length; i++) { const k = localStorage.key(i); if (k !== null) out[k] = localStorage.getItem(k) ?? ""; } return out; })()',
          true,
        )) ?? {}) as Record<string, string>;
        const toWrite = translateStorageEntries(legacyEntries, existing);
        keysMigrated = Object.keys(toWrite).length;
        if (keysMigrated > 0) {
          await targetWin.webContents.executeJavaScript(
            `((entries) => { for (const [k, v] of Object.entries(entries)) localStorage.setItem(k, v); return Object.keys(entries).length; })(${JSON.stringify(toWrite)})`,
            true,
          );
        }
      } finally {
        if (!targetWin.isDestroyed()) targetWin.destroy();
      }
    }

    writeFileSync(
      markerPath,
      `${JSON.stringify({ version: 1, status: 'migrated', keysMigrated, cookiesMigrated, completedAt: new Date().toISOString() }, null, 2)}\n`,
    );
  } catch {
    // Do not block application startup if legacy partition files are locked or unreadable;
    // leaving the marker unwritten lets the next startup retry cleanly.
  }
}
