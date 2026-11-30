import { TestBed } from '@angular/core/testing';
import { ActivatedRouteSnapshot, Router, RouterStateSnapshot, UrlTree, provideRouter } from '@angular/router';
import { beforeEach, describe, it, expect } from 'vitest';
import { seguridadGuard, rolGuard } from './seguridadguard';
import { Loginservice } from '../services/loginservice';

describe('guards de seguridad', () => {
  let sesion = { valida: false, token: false, roles: [] as string[] };
  const login = {
    verificar: () => sesion.valida,
    hayToken: () => sesion.token,
    tieneRol: (...r: string[]) => r.some(x => sesion.roles.includes(x)),
  };
  const estado = { url: '/' } as RouterStateSnapshot;
  const ruta = (roles: string[]) => ({ data: { roles } }) as unknown as ActivatedRouteSnapshot;
  const ejecutar = (fn: () => unknown) => TestBed.runInInjectionContext(fn) as boolean | UrlTree;

  beforeEach(() => {
    sesion = { valida: false, token: false, roles: [] };
    TestBed.configureTestingModule({ providers: [provideRouter([]), { provide: Loginservice, useValue: login }] });
  });

  it('deja pasar con sesion valida', () => {
    sesion.valida = true;
    expect(ejecutar(() => seguridadGuard(ruta([]), estado))).toBe(true);
  });

  it('sin sesion manda a la pagina publica de inicio', () => {
    const r = ejecutar(() => seguridadGuard(ruta([]), estado)) as UrlTree;
    expect(TestBed.inject(Router).serializeUrl(r)).toBe('/inicio');
  });

  it('al abrir dashboard pide login y conserva el destino', () => {
    const r = ejecutar(() => seguridadGuard(ruta([]), { url: '/dashboard' } as RouterStateSnapshot)) as UrlTree;
    expect(TestBed.inject(Router).serializeUrl(r)).toBe('/login?volver=%2Fdashboard');
  });

  it('con sesion vencida manda al login avisando que expiro', () => {
    sesion.token = true;
    const r = ejecutar(() => seguridadGuard(ruta([]), estado)) as UrlTree;
    expect(TestBed.inject(Router).serializeUrl(r)).toBe('/login?expirada=1&volver=%2F');
  });

  it('rolGuard permite el rol correcto y bloquea los demas', () => {
    sesion.valida = true; sesion.roles = ['ROLE_ADMIN'];
    expect(ejecutar(() => rolGuard(ruta(['ROLE_ADMIN']), estado))).toBe(true);
    sesion.roles = ['ROLE_TESTER'];
    const r = ejecutar(() => rolGuard(ruta(['ROLE_ADMIN']), estado)) as UrlTree;
    expect(TestBed.inject(Router).serializeUrl(r)).toBe('/');
  });
});
