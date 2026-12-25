import { useEffect, useState } from 'react';
import { LogoMark } from '@/components/icons/LogoMark';
import { isDesktop } from '@/desktop/desktop';

const WELCOME_KEY = 'zura:v4-welcome-dismissed';

function shouldShowWelcome(): boolean {
  if (!isDesktop) return false;
  try {
    return localStorage.getItem(WELCOME_KEY) !== '1';
  } catch {
    return false;
  }
}

/**
 * Single dismissible ZURA V4 Liquid Glass welcome overlay shown once on first launch,
 * matching Android V4's non-blocking entry directly over Home.
 */
export function WelcomeOverlay() {
  const [open, setOpen] = useState(shouldShowWelcome);

  const dismiss = () => {
    setOpen(false);
    try {
      localStorage.setItem(WELCOME_KEY, '1');
    } catch {
      /* session only */
    }
  };

  useEffect(() => {
    if (!open) return;
    const onKey = (event: KeyboardEvent) => {
      if (event.key === 'Escape') dismiss();
    };
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, [open]);

  if (!open) return null;

  return (
    <div
      className="ot-welcome-scrim"
      role="dialog"
      aria-modal="true"
      aria-labelledby="zura-welcome-title"
      onClick={(e) => e.stopPropagation()}
    >
      <div className="ot-welcome-card">
        <div className="ot-welcome-mark">
          <LogoMark size={40} />
        </div>
        <h2 id="zura-welcome-title">Welcome to ZURA 4.0</h2>
        <p className="ot-welcome-copy">
          Adaptive album-driven optical glass, ZURA Flow discovery, Liquid Lyrics, Podcasts, and native desktop media controls by Ngoprek Digital.
        </p>
        <div className="ot-welcome-actions">
          <button
            type="button"
            className="ot-welcome-primary"
            onClick={(e) => {
              e.stopPropagation();
              dismiss();
            }}
            autoFocus
          >
            Start listening
          </button>
        </div>
        <p className="ot-welcome-legal">Free and open-source software under GPL-3.0.</p>
      </div>
    </div>
  );
}
