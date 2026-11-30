import { TestBed } from '@angular/core/testing';
import { Businessservice } from '../../services/businessservice';
import { Inspectionservice } from '../../services/inspectionservice';
import { Incidentservice } from '../../services/incidentservice';
import { Recommendationservice } from '../../services/recommendationservice';
import { Reportservice } from '../../services/reportservice';
import { Weatherservice } from '../../services/weatherservice';
import { of, throwError } from 'rxjs';
import { describe, expect, it } from 'vitest';
import { Dashboardcomponent } from './dashboardcomponent';

describe('Dashboardcomponent', () => {
  function createDashboard() {
    const report = {
      incidentsByPest: () => of([]),
      inspectionsByCompany: () => of([]),
    };
    TestBed.configureTestingModule({
      imports: [Dashboardcomponent],
      providers: [
        { provide: Reportservice, useValue: report },
        { provide: Weatherservice, useValue: { getAverages: () => of([]) } },
        { provide: Businessservice, useValue: { getBusinesses: () => of([]) } },
        { provide: Incidentservice, useValue: { getIncidents: () => throwError(() => new Error('sin conexión')) } },
        { provide: Inspectionservice, useValue: { getInspections: () => of([]) } },
        { provide: Recommendationservice, useValue: { getRecommendations: () => of([]) } },
      ],
    }).overrideComponent(Dashboardcomponent, { set: { template: '', imports: [] } });
    const dashboard = TestBed.createComponent(Dashboardcomponent).componentInstance;
    return { dashboard };
  }

  it('distingue un total vacío de una consulta fallida', () => {
    const { dashboard } = createDashboard();
    dashboard.ngOnInit();
    expect(dashboard.totalEmpresas).toBe(0);
    expect(dashboard.totalIncidentes).toBeNull();
    expect(dashboard.errorIndicadores).toBe(true);
  });
});
