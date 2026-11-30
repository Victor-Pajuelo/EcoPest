import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { environment } from '../../environments/environment';
import { Loginservice } from './loginservice';

describe('Loginservice', () => {
  let service: Loginservice;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    service = TestBed.inject(Loginservice);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    http.verify();
    sessionStorage.removeItem('token');
    sessionStorage.removeItem('username');
  });

  it('guarda la sesión devuelta por el servidor', () => {
    const request = { username: 'demo', password: 'test' };
    service.login(request).subscribe();
    const response = http.expectOne(`${environment.base}/login`);
    expect(response.request.method).toBe('POST');
    expect(response.request.body).toEqual(request);
    response.flush({ token: 'token-de-prueba', username: 'demo' });
    expect(service.getToken()).toBe('token-de-prueba');
    expect(service.showUser()).toBe('demo');
  });

  it('rechaza sesiones expiradas y claims de tipos inválidos', () => {
    for (const claims of [{ exp: 1 }, { exp: '9999999999', roles: ['ROLE_ADMIN'] }]) {
      sessionStorage.setItem('token', `header.${btoa(JSON.stringify(claims))}.signature`);
      expect(service.verificar()).toBe(false);
      expect(service.tieneRol('ROLE_ADMIN')).toBe(false);
    }
  });

  it('reconoce roles separados por coma con espacios', () => {
    const claims = { exp: Date.now() / 1000 + 60, roles: 'ROLE_TESTER, ROLE_CLIENTE' };
    sessionStorage.setItem('token', `header.${btoa(JSON.stringify(claims))}.signature`);
    expect(service.verificar()).toBe(true);
    expect(service.tieneRol('ROLE_CLIENTE')).toBe(true);
    expect(service.tieneRol('ROLE_ADMIN')).toBe(false);
  });
  it.each([
    ['ROLE_ADMIN', true],
    ['ROLE_SUPERVISOR', true],
    ['ROLE_TESTER', true],
    ['ROLE_CLIENTE', false],
  ])('aplica los mismos permisos de gestión que la API a %s', (roles, expected) => {
    const claims = { exp: Date.now() / 1000 + 60, roles };
    sessionStorage.setItem('token', `header.${btoa(JSON.stringify(claims))}.signature`);
    expect(service.puedeGestionarDatos()).toBe(expected);
  });
});
