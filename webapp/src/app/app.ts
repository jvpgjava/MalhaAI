import { ChangeDetectionStrategy, Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';

import { UiNavbarComponent } from './shared/ui/ui-navbar/ui-navbar';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, UiNavbarComponent],
  template: `
    <app-ui-navbar />
    <main class="app-main">
      <router-outlet />
    </main>
  `,
  styles: `
    .app-main {
      min-height: calc(100dvh - var(--nav-height));
    }
  `,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class App {}
