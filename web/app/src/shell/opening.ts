/** Fade the actual two-path logo after the shell paints. */
export function playOpening(enabled: boolean): void {
  const splash = document.getElementById('ot-splash');
  if (!splash) return;
  if (!enabled || !splash.animate) {
    splash.remove();
    return;
  }
  const exit = splash.animate(
    [{ opacity: 1 }, { opacity: 0, transform: 'scale(1.045)' }],
    { duration: 230, delay: 180, easing: 'ease-out', fill: 'forwards' },
  );
  exit.onfinish = exit.oncancel = () => splash.remove();
}
