import { ChangeDetectionStrategy, Component, input, output } from '@angular/core';

export type ButtonVariant = 'accent' | 'primary' | 'outline' | 'ghost';

@Component({
  selector: 'app-ui-button',
  template: `
    <button
      class="ui-button"
      [class.ui-button--accent]="variant() === 'accent'"
      [class.ui-button--primary]="variant() === 'primary'"
      [class.ui-button--outline]="variant() === 'outline'"
      [class.ui-button--ghost]="variant() === 'ghost'"
      [class.ui-button--full]="fullWidth()"
      [type]="type()"
      [disabled]="disabled() || loading()"
      (click)="onClick()"
    >
      @if (loading()) {
        <span class="ui-button__spinner" aria-hidden="true"></span>
      }
      <ng-content />
    </button>
  `,
  styleUrl: './ui-button.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class UiButtonComponent {
  readonly variant = input<ButtonVariant>('accent');
  readonly type = input<'button' | 'submit' | 'reset'>('button');
  readonly disabled = input(false);
  readonly loading = input(false);
  readonly fullWidth = input(false);
  readonly clicked = output<void>();

  onClick(): void {
    if (!this.disabled() && !this.loading()) {
      this.clicked.emit();
    }
  }
}
