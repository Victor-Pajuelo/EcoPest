import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { afterEach, beforeEach, describe, it, expect } from 'vitest';
import { Reportservice } from './reportservice';
import { environment } from '../../environments/environment';

describe('Reportservice', () => {
  let servicio: Reportservice;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    servicio = TestBed.inject(Reportservice);
    http = TestBed.inject(HttpTestingController);
  });
  afterEach(() => http.verify());

  it('consulta los incidentes agrupados por plaga', () => {
    let resultado: unknown;
    servicio.incidentsByPest().subscribe(r => resultado = r);
    const req = http.expectOne(environment.base + '/api/incidents/counts');
    expect(req.request.method).toBe('GET');
    req.flush([{ name: 'Cucaracha', quantity: 3 }]);
    expect(resultado).toEqual([{ name: 'Cucaracha', quantity: 3 }]);
  });

});
