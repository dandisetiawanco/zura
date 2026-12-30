/**
 * Isolated legacy web-storage migration adapter.
 *
 * Idempotently migrates legacy `opentune:*` and `neptune:*` localStorage entries to
 * canonical `zura:*` keys on startup before stores initialize, without overwriting
 * any `zura:*` key already saved.
 */

const LEGACY_PREFIXES = ['opentune:', 'neptune:'] as const;

export interface StorageLike {
  readonly length: number;
  key(index: number): string | null;
  getItem(key: string): string | null;
  setItem(key: string, value: string): void;
}

export function migrateLegacyWebStorage(storage?: StorageLike | null): number {
  const target = storage ?? (typeof globalThis !== 'undefined' ? (globalThis as { localStorage?: StorageLike }).localStorage : undefined);
  if (!target) return 0;
  try {
    const keys: string[] = [];
    for (let i = 0; i < target.length; i++) {
      const k = target.key(i);
      if (k !== null) keys.push(k);
    }
    // Prefer neptune:* over opentune:* when both legacy keys exist and zura:* does not yet exist.
    keys.sort((a, b) => {
      const rank = (k: string) => (k.startsWith('neptune:') ? 0 : k.startsWith('opentune:') ? 1 : 2);
      return rank(a) - rank(b);
    });
    let migrated = 0;
    for (const key of keys) {
      const prefix = LEGACY_PREFIXES.find((p) => key.startsWith(p));
      if (!prefix) continue;
      const nextKey = `zura:${key.slice(prefix.length)}`;
      if (target.getItem(nextKey) !== null) continue;
      const value = target.getItem(key);
      if (value === null) continue;
      target.setItem(nextKey, value);
      migrated++;
    }
    return migrated;
  } catch {
    return 0;
  }
}
