import { TestBed } from '@angular/core/testing';
import { ActivatedRoute, Router, convertToParamMap, provideRouter } from '@angular/router';
import { of, Subject } from 'rxjs';
import { describe, it, expect, vi } from 'vitest';
import { Logincomponent } from './logincomponent';
import { Loginservice } from '../../services/loginservice';

describe('Regreso despues del login', () => {
  function preparar(volver: string) {
    TestBed.configureTestingModule({
      imports: [Logincomponent],
      providers: [provideRouter([]),
        { provide: ActivatedRoute, useValue: { snapshot: { queryParamMap: convertToParamMap({ volver }) } } },
        { provide: Loginservice, useValue: { verificar: () => false, login: () => of({ token: 'prueba', username: 'demo' }) } },
      ],
    });
    return TestBed.createComponent(Logincomponent).componentInstance;
  }

  it('abre el dashboard solicitado despues de autenticar', () => {
    const c = preparar('/dashboard');
    const navegar = vi.spyOn(TestBed.inject(Router), 'navigateByUrl').mockResolvedValue(true);
    c.form.setValue({ username: 'demo@example.com', password: 'Prueba123' });
    c.ingresar();
    expect(navegar).toHaveBeenCalledWith('/dashboard');
  });

  it('ignora destinos externos', () => {
    const c = preparar('//example.com');
    expect(c.destino()).toBe('/');
  });

  it('evita volver al mismo login', () => {
    const c = preparar('/login');
    expect(c.destino()).toBe('/');
  });

  it('ignora un segundo envío mientras espera la autenticación', () => {
    const c = preparar('/dashboard');
    const pending = new Subject<{token: string; username: string}>();
    const login = vi.spyOn(TestBed.inject(Loginservice), 'login').mockReturnValue(pending);
    c.form.setValue({ username: 'demo@example.com', password: 'test' });
    c.ingresar();
    c.ingresar();
    expect(login).toHaveBeenCalledTimes(1);
    expect(c.cargando()).toBe(true);
  });

  it('marca los controles y evita enviar un formulario inválido', () => {
    const c = preparar('/');
    const login = vi.spyOn(TestBed.inject(Loginservice), 'login');
    c.ingresar();
    expect(c.form.get('username')?.touched).toBe(true);
    expect(login).not.toHaveBeenCalled();
  });
});
