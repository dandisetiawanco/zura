import assert from 'node:assert/strict';
import { test } from 'node:test';
import { cookieToSetDetails, translateStorageEntries, translateStorageKey } from './migration.ts';

test('migration: legacy opentune:* and neptune:* keys map cleanly to zura:*', () => {
  assert.equal(translateStorageKey('opentune:player'), 'zura:player');
  assert.equal(translateStorageKey('opentune:reco:listens'), 'zura:reco:listens');
  assert.equal(translateStorageKey('neptune:yt-account'), 'zura:yt-account');
  assert.equal(translateStorageKey('zura:v4-welcome-dismissed'), 'zura:v4-welcome-dismissed');
  assert.equal(translateStorageKey('custom-key'), 'custom-key');
});

test('migration: storage translation is idempotent and never clobbers existing zura:* keys', () => {
  const legacy = {
    'opentune:session': '{"index":2}',
    'opentune:appearance': '{"theme":"dark"}',
    'neptune:yt-account': '{"name":"Dandi"}',
    'zura:v4-welcome-dismissed': '1',
  };
  const first = translateStorageEntries(legacy, {});
  assert.deepEqual(first, {
    'zura:session': '{"index":2}',
    'zura:appearance': '{"theme":"dark"}',
    'zura:yt-account': '{"name":"Dandi"}',
    'zura:v4-welcome-dismissed': '1',
  });

  // Second run when target already has updated zura:session must write nothing that clobbers it.
  const existing = { ...first, 'zura:session': '{"index":5}' };
  const second = translateStorageEntries(legacy, existing);
  assert.deepEqual(second, {});
});

test('migration: cookies convert to Electron set details preserving security flags', () => {
  const details = cookieToSetDetails({
    name: '__Secure-3PAPISID',
    value: 'secret',
    domain: '.youtube.com',
    hostOnly: false,
    path: '/',
    secure: true,
    httpOnly: true,
    session: false,
    expirationDate: 1_900_000_000,
    sameSite: 'no_restriction',
  });
  assert.deepEqual(details, {
    url: 'https://youtube.com/',
    name: '__Secure-3PAPISID',
    value: 'secret',
    domain: '.youtube.com',
    path: '/',
    secure: true,
    httpOnly: true,
    expirationDate: 1_900_000_000,
    sameSite: 'no_restriction',
  });
});
