import {
  ChangeDetectionStrategy,
  Component,
  HostListener,
  effect,
  input,
  output,
} from '@angular/core';

let nextModalId = 0;

@Component({
  selector: 'app-ui-modal',
  template: `
    @if (open()) {
      <div class="ui-modal-backdrop" role="presentation" (click)="onBackdropClick()">
        <div
          class="ui-modal-panel"
          [class.ui-modal-panel--lg]="size() === 'lg'"
          [class.ui-modal-panel--xl]="size() === 'xl'"
          role="dialog"
          aria-modal="true"
          [attr.aria-labelledby]="titleId"
          (click)="$event.stopPropagation()"
        >
          @if (showClose()) {
            <button
              type="button"
              class="ui-modal-close"
              aria-label="Fechar"
              (click)="closed.emit()"
            >
              <svg viewBox="0 0 24 24" width="18" height="18" aria-hidden="true" focusable="false">
                <path
                  fill="none"
                  stroke="currentColor"
                  stroke-width="2.4"
                  stroke-linecap="round"
                  d="M6 6l12 12M18 6L6 18"
                />
              </svg>
            </button>
          }

          <div class="ui-modal-body">
            @if (icon()) {
              <div class="ui-modal-icon" aria-hidden="true">{{ icon() }}</div>
            }
            @if (title()) {
              <h2 [id]="titleId" class="ui-modal-title">{{ title() }}</h2>
            }
            @if (message()) {
              <p class="ui-modal-message">{{ message() }}</p>
            }
            <div class="ui-modal-content">
              <ng-content />
            </div>
            <div class="ui-modal-actions">
              <ng-content select="[modal-actions]" />
            </div>
          </div>
        </div>
      </div>
    }
  `,
  styleUrl: './ui-modal.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class UiModalComponent {
  readonly titleId = `ui-modal-${++nextModalId}`;

  readonly open = input(false);
  readonly title = input('');
  readonly message = input('');
  readonly icon = input('');
  readonly size = input<'md' | 'lg' | 'xl'>('md');
  readonly showClose = input(true);
  readonly closeOnBackdrop = input(true);
  readonly closed = output<void>();

  constructor() {
    effect((onCleanup) => {
      if (typeof document === 'undefined') {
        return;
      }
      if (this.open()) {
        document.body.style.overflow = 'hidden';
        onCleanup(() => {
          document.body.style.overflow = '';
        });
      }
    });
  }

  @HostListener('document:keydown.escape')
  onEscape(): void {
    if (this.open()) {
      this.closed.emit();
    }
  }

  onBackdropClick(): void {
    if (this.closeOnBackdrop()) {
      this.closed.emit();
    }
  }
}
