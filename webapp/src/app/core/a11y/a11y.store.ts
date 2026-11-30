import { Injectable, computed, effect, signal } from '@angular/core';

export type FontScale = 100 | 115 | 130;

export interface A11yPreferences {
  fontScale: FontScale;
  highContrast: boolean;
  colorBlind: boolean;
  dyslexicFont: boolean;
  reduceMotion: boolean;
}

const STORAGE_KEY = 'malhaai.a11y';

const DEFAULT_PREFS: A11yPreferences = {
  fontScale: 100,
  highContrast: false,
  colorBlind: false,
  dyslexicFont: false,
  reduceMotion: false,
};

@Injectable({ providedIn: 'root' })
export class A11yStore {
  readonly fontScale = signal<FontScale>(DEFAULT_PREFS.fontScale);
  readonly highContrast = signal(DEFAULT_PREFS.highContrast);
  readonly colorBlind = signal(DEFAULT_PREFS.colorBlind);
  readonly dyslexicFont = signal(DEFAULT_PREFS.dyslexicFont);
  readonly reduceMotion = signal(DEFAULT_PREFS.reduceMotion);
  readonly panelOpen = signal(false);
  readonly lendo = signal(false);

  readonly hasActiveCustomizations = computed(
    () =>
      this.fontScale() !== 100 ||
      this.highContrast() ||
      this.colorBlind() ||
      this.dyslexicFont() ||
      this.reduceMotion(),
  );

  readonly signature = computed(() =>
    [
      this.fontScale(),
      this.highContrast(),
      this.colorBlind(),
      this.dyslexicFont(),
      this.reduceMotion(),
    ].join('|'),
  );

  constructor() {
    this.restore();
    effect(() => {
      this.applyToDocument();
      this.persist();
    });
  }

  togglePanel(): void {
    this.panelOpen.update((v) => !v);
  }

  closePanel(): void {
    this.panelOpen.set(false);
  }

  setFontScale(scale: FontScale): void {
    this.fontScale.set(scale);
  }

  cycleFontScale(): void {
    const atual = this.fontScale();
    this.fontScale.set(atual === 100 ? 115 : atual === 115 ? 130 : 100);
  }

  toggleHighContrast(): void {
    this.highContrast.update((v) => !v);
  }

  toggleColorBlind(): void {
    this.colorBlind.update((v) => !v);
  }

  toggleDyslexicFont(): void {
    this.dyslexicFont.update((v) => !v);
  }

  toggleReduceMotion(): void {
    this.reduceMotion.update((v) => !v);
  }

  resetAll(): void {
    this.fontScale.set(DEFAULT_PREFS.fontScale);
    this.highContrast.set(DEFAULT_PREFS.highContrast);
    this.colorBlind.set(DEFAULT_PREFS.colorBlind);
    this.dyslexicFont.set(DEFAULT_PREFS.dyslexicFont);
    this.reduceMotion.set(DEFAULT_PREFS.reduceMotion);
    this.pararLeitura();
  }

  lerTexto(texto: string): void {
    if (typeof window === 'undefined' || !('speechSynthesis' in window)) {
      return;
    }
    const limpo = texto.replace(/\s+/g, ' ').trim();
    if (!limpo) {
      return;
    }
    window.speechSynthesis.cancel();
    const utterance = new SpeechSynthesisUtterance(limpo);
    utterance.lang = 'pt-BR';
    utterance.rate = 1.0;
    utterance.onstart = () => this.lendo.set(true);
    utterance.onend = () => this.lendo.set(false);
    utterance.onerror = () => this.lendo.set(false);
    this.lendo.set(true);
    window.speechSynthesis.speak(utterance);
  }

  lerConteudoPrincipal(): void {
    if (typeof document === 'undefined') {
      return;
    }
    const main = document.getElementById('conteudo-principal') ?? document.querySelector('main');
    const texto = main?.innerText ?? document.body.innerText ?? '';
    this.lerTexto(texto);
  }

  pararLeitura(): void {
    if (typeof window !== 'undefined' && 'speechSynthesis' in window) {
      window.speechSynthesis.cancel();
    }
    this.lendo.set(false);
  }

  private applyToDocument(): void {
    if (typeof document === 'undefined') {
      return;
    }
    const root = document.documentElement;
    root.style.fontSize = `${this.fontScale()}%`;
    this.toggleAttr(root, 'data-a11y-contrast', this.highContrast() ? 'high' : null);
    this.toggleAttr(root, 'data-a11y-colorblind', this.colorBlind() ? 'true' : null);
    this.toggleAttr(root, 'data-a11y-dyslexic', this.dyslexicFont() ? 'true' : null);
    this.toggleAttr(root, 'data-a11y-reduce-motion', this.reduceMotion() ? 'true' : null);
  }

  private toggleAttr(el: HTMLElement, attr: string, value: string | null): void {
    if (value === null) {
      el.removeAttribute(attr);
    } else {
      el.setAttribute(attr, value);
    }
  }

  private persist(): void {
    try {
      const prefs: A11yPreferences = {
        fontScale: this.fontScale(),
        highContrast: this.highContrast(),
        colorBlind: this.colorBlind(),
        dyslexicFont: this.dyslexicFont(),
        reduceMotion: this.reduceMotion(),
      };
      localStorage.setItem(STORAGE_KEY, JSON.stringify(prefs));
    } catch {
    }
  }

  private restore(): void {
    try {
      const raw = localStorage.getItem(STORAGE_KEY);
      if (raw) {
        const parsed = JSON.parse(raw) as Partial<A11yPreferences>;
        if (parsed.fontScale === 100 || parsed.fontScale === 115 || parsed.fontScale === 130) {
          this.fontScale.set(parsed.fontScale);
        }
        this.highContrast.set(Boolean(parsed.highContrast));
        this.colorBlind.set(Boolean(parsed.colorBlind));
        this.dyslexicFont.set(Boolean(parsed.dyslexicFont));
        this.reduceMotion.set(Boolean(parsed.reduceMotion));
        return;
      }
      if (
        typeof window !== 'undefined' &&
        typeof window.matchMedia === 'function' &&
        window.matchMedia('(prefers-reduced-motion: reduce)').matches
      ) {
        this.reduceMotion.set(true);
      }
    } catch {
    }
  }
}
