import { prefersReducedMotion } from './motion';

function systemPrefers(reduce: boolean) {
  vi.stubGlobal('matchMedia', (query: string) => ({
    matches: reduce && query === '(prefers-reduced-motion: reduce)',
    media: query,
  }));
}

describe('prefersReducedMotion', () => {
  afterEach(() => {
    vi.unstubAllGlobals();
  });

  it('is true when the system asks for reduced motion', () => {
    systemPrefers(true);

    expect(prefersReducedMotion()).toBe(true);
  });

  it('is false otherwise', () => {
    systemPrefers(false);

    expect(prefersReducedMotion()).toBe(false);
  });

  it('is false where media queries are not available', () => {
    vi.stubGlobal('matchMedia', undefined);

    expect(prefersReducedMotion()).toBe(false);
  });
});
