import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { App } from './app';

describe('Selector de idioma', () => {
  beforeEach(() => {
    localStorage.removeItem('ecopest-language');
    TestBed.configureTestingModule({ providers: [provideRouter([])] });
  });

  afterEach(() => localStorage.removeItem('ecopest-language'));

  it('actualiza el documento, el contenido y la preferencia al elegir inglés', () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    const select: HTMLSelectElement = fixture.nativeElement.querySelector('select');
    expect(select.value).toBe('es-419');
    expect(document.documentElement.lang).toBe('es-419');

    select.value = 'en-US';
    select.dispatchEvent(new Event('change'));
    fixture.detectChanges();
    expect(document.documentElement.lang).toBe('en-US');
    expect(fixture.nativeElement.textContent).toContain('Skip to content');
    expect(localStorage.getItem('ecopest-language')).toBe('en-US');
  });

  it('reutiliza el idioma guardado al iniciar la aplicación', () => {
    localStorage.setItem('ecopest-language', 'en-US');
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('select').value).toBe('en-US');
    expect(fixture.nativeElement.textContent).toContain('Terms and conditions');
  });
});
