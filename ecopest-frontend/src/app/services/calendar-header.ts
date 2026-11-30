import { Component } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatCalendarHeader } from '@angular/material/datepicker';
import { MatIconModule } from '@angular/material/icon';

@Component({
  selector: 'app-calendar-header',
  imports: [MatButtonModule, MatIconModule],
  template: `
    <div class="mat-calendar-header">
      <div class="mat-calendar-controls">
        <button mat-button type="button"
          [attr.aria-label]="periodButtonText + ' — ' + periodButtonLabel"
          (click)="currentPeriodClicked()">
          {{ periodButtonText }} <mat-icon>arrow_drop_down</mat-icon>
        </button>
        <div class="mat-calendar-spacer"></div>
        <button mat-icon-button type="button" [disabled]="!previousEnabled()"
          [attr.aria-label]="prevButtonLabel" (click)="previousClicked()">
          <mat-icon>chevron_left</mat-icon>
        </button>
        <button mat-icon-button type="button" [disabled]="!nextEnabled()"
          [attr.aria-label]="nextButtonLabel" (click)="nextClicked()">
          <mat-icon>chevron_right</mat-icon>
        </button>
      </div>
    </div>
  `,
})
export class CalendarHeader extends MatCalendarHeader<Date> {}
