import { effect, inject, Injectable } from '@angular/core';
import { MatPaginatorIntl } from '@angular/material/paginator';
import { LanguageService } from './language';

@Injectable()
export class Paginadorespanol extends MatPaginatorIntl {
  private readonly language = inject(LanguageService);

  constructor() {
    super();
    effect(() => {
      this.itemsPerPageLabel = this.language.translate('Registros por página');
      this.nextPageLabel = this.language.translate('Siguiente');
      this.previousPageLabel = this.language.translate('Anterior');
      this.firstPageLabel = this.language.translate('Primera página');
      this.lastPageLabel = this.language.translate('Última página');
      this.changes.next();
    });
  }

  override getRangeLabel = (page: number, pageSize: number, length: number): string => {
    const format = new Intl.NumberFormat(this.language.locale());
    const connector = this.language.translate('de');
    if (length === 0 || pageSize === 0) return `0 ${connector} ${format.format(length)}`;
    const start = page * pageSize;
    const end = Math.min(start + pageSize, length);
    return `${format.format(start + 1)} – ${format.format(end)} ${connector} ${format.format(length)}`;
  };
}
