import { describe, expect, it } from 'vitest';
import { migrateLegacyWebStorage } from './storageMigration';

describe('migrateLegacyWebStorage', () => {
  it('migrates legacy opentune:* and neptune:* keys to zura:* idempotently without overwriting existing zura:* values', () => {
    localStorage.clear();
    localStorage.setItem('opentune:appearance', '{"theme":"dark"}');
    localStorage.setItem('opentune:reco:listens', '[{"id":"a"}]');
    localStorage.setItem('neptune:yt-account', '{"name":"ZURA User"}');
    localStorage.setItem('zura:player', '{"volume":0.8}');
    localStorage.setItem('opentune:player', '{"volume":0.2}');

    expect(migrateLegacyWebStorage(localStorage)).toBe(3);
    expect(localStorage.getItem('zura:appearance')).toBe('{"theme":"dark"}');
    expect(localStorage.getItem('zura:reco:listens')).toBe('[{"id":"a"}]');
    expect(localStorage.getItem('zura:yt-account')).toBe('{"name":"ZURA User"}');
    // Existing zura:player was preserved, not overwritten by legacy opentune:player
    expect(localStorage.getItem('zura:player')).toBe('{"volume":0.8}');

    // Running again is a no-op
    expect(migrateLegacyWebStorage(localStorage)).toBe(0);
  });
});
