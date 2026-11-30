import { inject, Pipe } from '@angular/core';
import { ChartData, ChartType } from 'chart.js';
import { LanguageService } from './language';

@Pipe({ name: 'localizedChart' })
export class LocalizedChartPipe {
  private readonly language = inject(LanguageService);

  transform<T extends ChartType>(data: ChartData<T, number[], string>, locale: string, translateLabels = false): ChartData<T, number[], string> {
    return {
      ...data,
      labels: translateLabels ? data.labels?.map(label => this.language.translate(label)) : data.labels,
      datasets: data.datasets.map(dataset => ({
        ...dataset,
        label: this.language.translate(dataset.label),
      })),
    };
  }
}
