import { TestBed } from '@angular/core/testing';
import { describe, it, expect, vi } from 'vitest';
import { of } from 'rxjs';
import { Graficoscomponent } from './graficoscomponent';

describe('Graficos segun permisos', () => {
  function preparar(admin: boolean) {
    const r = { incidentsByPest: () => of([]), incidentsByRisk: () => of([]), inspectionsByCompany: () => of([]), usersByRole: vi.fn(() => of([])) };
    const u = { getUsers: vi.fn(() => of([])) };
    const c = TestBed.runInInjectionContext(() => new Graficoscomponent({ tieneRol: () => admin } as any, r as any,
      { getAverages: () => of([]) } as any, { getBusinesses: () => of([]) } as any, u as any,
      { getInspections: () => of([]) } as any, { getIncidents: () => of([]) } as any,
      { getRecommendations: () => of([]) } as any, { detectChanges: () => {} } as any));
    c.ngOnInit();
    return { r, u };
  }
  it('una cuenta de lectura no solicita usuarios ni roles administrativos', () => {
    const {r,u} = preparar(false);
    expect(u.getUsers).not.toHaveBeenCalled();
    expect(r.usersByRole).not.toHaveBeenCalled();
  });
  it('el administrador conserva los indicadores de usuarios', () => {
    const {r,u} = preparar(true);
    expect(u.getUsers).toHaveBeenCalledOnce();
    expect(r.usersByRole).toHaveBeenCalledOnce();
  });
});

