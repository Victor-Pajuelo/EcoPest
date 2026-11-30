import { LanguageService } from '../services/language';
import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { MatSnackBar } from '@angular/material/snack-bar';
import { catchError, throwError } from 'rxjs';
import { Loginservice } from '../services/loginservice';
import { environment } from '../../environments/environment';

// Se ejecuta en CADA peticion HTTP: le pega el token en la cabecera Authorization
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const loginS = inject(Loginservice);
  const language = inject(LanguageService);
  const snack = inject(MatSnackBar);
  const token = loginS.getToken();
  const esBackend = req.url.startsWith(environment.base + '/');

  if (esBackend) {
    req = req.clone({ setHeaders: { 'Accept-Language': language.locale() } });
  }
  if (token && esBackend && !req.url.endsWith('/login')) {
    req = req.clone({
      setHeaders: { Authorization: `Bearer ${token}` },
    });
  }

  return next(req).pipe(
    catchError((err: HttpErrorResponse) => {
      // 401 = token vencido o invalido: cerramos sesion y vamos al login
      if (esBackend && err.status === 401 && !req.url.endsWith('/login')) {
        loginS.logout(true);
      }
      // 403 = el rol no tiene permiso para esa accion
      if (esBackend && err.status === 403) {
        snack.open(language.translate('No tienes permiso para realizar esta acción'), language.translate('Cerrar'), { duration: 4000 });
      }
      return throwError(() => err);
    })
  );
};
