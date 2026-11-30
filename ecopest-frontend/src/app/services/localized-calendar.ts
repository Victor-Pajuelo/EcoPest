import { effect, inject, Injectable } from '@angular/core';
import { DateAdapter, NativeDateAdapter, provideNativeDateAdapter } from '@angular/material/core';
import { MatDatepickerIntl } from '@angular/material/datepicker';
import { LanguageService } from './language';

@Injectable()
class LocalizedDateAdapter extends NativeDateAdapter {
  private readonly language = inject(LanguageService);

  constructor() {
    super();
    effect(() => this.setLocale(this.language.locale()));
  }

  override parse(value: unknown): Date | null {
    if (typeof value !== 'string' || !value.trim()) return super.parse(value);
    const parts = /^(\d{1,2})\/(\d{1,2})\/(\d{4})$/.exec(value.trim());
    if (!parts) return this.invalid();
    const first = Number(parts[1]);
    const second = Number(parts[2]);
    const year = Number(parts[3]);
    const [month, day] = this.language.locale() === 'en-US' ? [first, second] : [second, first];
    const date = new Date(0);
    date.setHours(0, 0, 0, 0);
    date.setFullYear(year, month - 1, day);
    return date.getFullYear() === year && date.getMonth() === month - 1 && date.getDate() === day
      ? date
      : this.invalid();
  }
}

@Injectable()
class LocalizedCalendarLabels extends MatDatepickerIntl {
  private readonly language = inject(LanguageService);

  constructor() {
    super();
    effect(() => {
      this.calendarLabel = this.language.translate('Calendario');
      this.openCalendarLabel = this.language.translate('Abrir calendario');
      this.closeCalendarLabel = this.language.translate('Cerrar calendario');
      this.prevMonthLabel = this.language.translate('Mes anterior');
      this.nextMonthLabel = this.language.translate('Mes siguiente');
      this.prevYearLabel = this.language.translate('Año anterior');
      this.nextYearLabel = this.language.translate('Año siguiente');
      this.switchToMonthViewLabel = this.language.translate('Elegir mes');
      this.switchToMultiYearViewLabel = this.language.translate('Elegir año');
      this.prevMultiYearLabel = this.language.translate('Período anterior');
      this.nextMultiYearLabel = this.language.translate('Período siguiente');
      this.changes.next();
    });
  }
}

export function provideLocalizedCalendar() {
  return [
    provideNativeDateAdapter(),
    { provide: DateAdapter, useClass: LocalizedDateAdapter },
    { provide: MatDatepickerIntl, useClass: LocalizedCalendarLabels },
  ];
}
