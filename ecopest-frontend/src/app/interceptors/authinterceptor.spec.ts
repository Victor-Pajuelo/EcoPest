import { TestBed } from '@angular/core/testing';
import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { MatSnackBar } from '@angular/material/snack-bar';
import { beforeEach, afterEach, describe, it, expect, vi } from 'vitest';
import { authInterceptor } from './authinterceptor';
import { Loginservice } from '../services/loginservice';
import { environment } from '../../environments/environment';

describe('authInterceptor', () => {
  let http: HttpClient;
  let requests: HttpTestingController;
  const login = { getToken: () => 'test-only-token', logout: vi.fn() };

  beforeEach(() => {
    login.logout.mockReset();
    TestBed.configureTestingModule({ providers: [
      provideHttpClient(withInterceptors([authInterceptor])), provideHttpClientTesting(),
      { provide: Loginservice, useValue: login }, { provide: MatSnackBar, useValue: { open: vi.fn() } }
    ] });
    http = TestBed.inject(HttpClient);
    requests = TestBed.inject(HttpTestingController);
  });
  afterEach(() => requests.verify());

  it('sends the token to the EcoPest API', () => {
    const url = environment.base + '/api/pest-types';
    http.get(url).subscribe();
    const request = requests.expectOne(url);
    expect(request.request.headers.get('Authorization')).toBe('Bearer test-only-token');
    expect(request.request.headers.get('Accept-Language')).toMatch(/^(es-419|en-US)$/);
    request.flush([]);
  });

  it('does not send a token to external weather or map APIs', () => {
    const url = 'https://api.open-meteo.com/v1/forecast';
    http.get(url).subscribe();
    const request = requests.expectOne(url);
    expect(request.request.headers.has('Authorization')).toBe(false);
    request.flush({});
  });

  it('does not end the session when an external API returns 401', () => {
    const url = 'https://nominatim.openstreetmap.org/reverse';
    http.get(url).subscribe({ error: () => {} });
    requests.expectOne(url).flush({}, { status: 401, statusText: 'Unauthorized' });
    expect(login.logout).not.toHaveBeenCalled();
  });

  it('ends the session when the EcoPest API rejects the token', () => {
    const url = environment.base + '/api/pest-types';
    http.get(url).subscribe({ error: () => {} });
    requests.expectOne(url).flush({}, { status: 401, statusText: 'Unauthorized' });
    expect(login.logout).toHaveBeenCalledWith(true);
  });
});
