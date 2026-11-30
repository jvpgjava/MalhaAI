import { TestBed } from '@angular/core/testing';

import { A11yStore } from './a11y.store';

describe('A11yStore', () => {
  beforeEach(() => {
    localStorage.clear();
    document.documentElement.removeAttribute('data-a11y-contrast');
    document.documentElement.removeAttribute('data-a11y-colorblind');
    document.documentElement.removeAttribute('data-a11y-dyslexic');
    document.documentElement.removeAttribute('data-a11y-reduce-motion');
    document.documentElement.style.fontSize = '';
  });

  it('deve alternar modos de acessibilidade e aplicar atributos no documentElement', () => {
    const store = TestBed.inject(A11yStore);

    store.toggleHighContrast();
    store.toggleColorBlind();
    store.toggleDyslexicFont();
    store.toggleReduceMotion();
    store.setFontScale(130);
    TestBed.tick();

    expect(store.highContrast()).toBe(true);
    expect(store.colorBlind()).toBe(true);
    expect(store.dyslexicFont()).toBe(true);
    expect(store.reduceMotion()).toBe(true);
    expect(store.fontScale()).toBe(130);
    expect(store.hasActiveCustomizations()).toBe(true);
    expect(document.documentElement.getAttribute('data-a11y-contrast')).toBe('high');
    expect(document.documentElement.getAttribute('data-a11y-colorblind')).toBe('true');
    expect(document.documentElement.getAttribute('data-a11y-dyslexic')).toBe('true');
    expect(document.documentElement.getAttribute('data-a11y-reduce-motion')).toBe('true');
    expect(document.documentElement.style.fontSize).toBe('130%');

    store.resetAll();
    TestBed.tick();

    expect(store.hasActiveCustomizations()).toBe(false);
    expect(document.documentElement.getAttribute('data-a11y-contrast')).toBeNull();
    expect(document.documentElement.style.fontSize).toBe('100%');
  });
});
