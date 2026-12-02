/** Animation is decoration: people who asked their system for less motion get none (WCAG 2.3.3). */
export function prefersReducedMotion(): boolean {
  return (
    typeof window.matchMedia === 'function' && window.matchMedia('(prefers-reduced-motion: reduce)').matches
  );
}
