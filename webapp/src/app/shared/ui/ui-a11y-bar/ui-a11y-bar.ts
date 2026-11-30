import { ChangeDetectionStrategy, Component, HostListener, inject } from '@angular/core';

import { A11yStore, FontScale } from '../../../core/a11y/a11y.store';

@Component({
  selector: 'app-ui-a11y-bar',
  templateUrl: './ui-a11y-bar.html',
  styleUrl: './ui-a11y-bar.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class UiA11yBarComponent {
  readonly a11y = inject(A11yStore);
  readonly escalas: readonly FontScale[] = [100, 115, 130];

  @HostListener('document:keydown', ['$event'])
  onKeydown(event: KeyboardEvent): void {
    if (event.altKey && event.key === '1') {
      event.preventDefault();
      this.focarElemento('conteudo-principal');
    } else if (event.altKey && event.key === '2') {
      event.preventDefault();
      this.focarElemento('navegacao-principal');
    } else if (event.altKey && event.key === '3') {
      event.preventDefault();
      this.a11y.togglePanel();
    } else if (event.key === 'Escape' && this.a11y.panelOpen()) {
      this.a11y.closePanel();
    }
  }

  private focarElemento(id: string): void {
    const el = document.getElementById(id);
    if (el) {
      el.focus();
      el.scrollIntoView({ behavior: this.a11y.reduceMotion() ? 'auto' : 'smooth' });
    }
  }
}
