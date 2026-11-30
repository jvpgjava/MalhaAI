import { ChangeDetectionStrategy, Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';

import { UiA11yBarComponent } from './shared/ui/ui-a11y-bar/ui-a11y-bar';
import { UiNavbarComponent } from './shared/ui/ui-navbar/ui-navbar';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, UiNavbarComponent, UiA11yBarComponent],
  template: `
    <div class="skip-links" role="region" aria-label="Atalhos de acessibilidade">
      <a class="skip-link" href="#conteudo-principal">Pular para o conteúdo principal (Alt + 1)</a>
      <a class="skip-link" href="#navegacao-principal">Ir para o menu (Alt + 2)</a>
    </div>
    <app-ui-navbar />
    <main id="conteudo-principal" class="app-main" tabindex="-1">
      <router-outlet />
    </main>
    <app-ui-a11y-bar />
  `,
  styles: `
    .app-main {
      min-height: calc(100dvh - var(--nav-height));
      outline: none;
    }
  `,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class App {}
