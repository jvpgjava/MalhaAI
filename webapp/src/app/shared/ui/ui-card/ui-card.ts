import { ChangeDetectionStrategy, Component, input } from '@angular/core';

@Component({
  selector: 'app-ui-card',
  template: `
    <section class="ui-card" [class.ui-card--padded]="padded()">
      @if (title() || subtitle()) {
        <header class="ui-card__header">
          @if (title()) {
            <h2 class="ui-card__title">{{ title() }}</h2>
          }
          @if (subtitle()) {
            <p class="ui-card__subtitle">{{ subtitle() }}</p>
          }
        </header>
      }
      <div class="ui-card__body">
        <ng-content />
      </div>
    </section>
  `,
  styleUrl: './ui-card.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class UiCardComponent {
  readonly title = input('');
  readonly subtitle = input('');
  readonly padded = input(true);
}
