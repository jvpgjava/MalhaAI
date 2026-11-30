import { ChangeDetectionStrategy, Component, input } from '@angular/core';

export type BadgeTone = 'primary' | 'accent' | 'success' | 'warn' | 'danger';

@Component({
  selector: 'app-ui-badge',
  template: `
    <span
      class="ui-badge"
      [class.ui-badge--accent]="tone() === 'accent'"
      [class.ui-badge--success]="tone() === 'success'"
      [class.ui-badge--warn]="tone() === 'warn'"
      [class.ui-badge--danger]="tone() === 'danger'"
    >
      <ng-content />
    </span>
  `,
  styleUrl: './ui-badge.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class UiBadgeComponent {
  readonly tone = input<BadgeTone>('primary');
}
