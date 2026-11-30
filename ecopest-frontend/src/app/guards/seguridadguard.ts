import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { Loginservice } from '../services/loginservice';

// 1) Solo deja entrar si hay sesion (token valido)
export const seguridadGuard: CanActivateFn = (route, state) => {
  const loginS = inject(Loginservice);
  const router = inject(Router);
  if (loginS.verificar()) {
    return true;
  }
  // Tenia token pero ya vencio: avisamos en el login
  if (loginS.hayToken()) {
    sessionStorage.removeItem('token');
    sessionStorage.removeItem('username');
    return router.createUrlTree(['/login'], { queryParams: { expirada: 1, volver: state.url } });
  }
  // La portada es publica; un enlace interno pide login y conserva el destino.
  if (state.url === '/') return router.createUrlTree(['/inicio']);
  return router.createUrlTree(['/login'], { queryParams: { volver: state.url } });
};

// 2) Solo deja entrar si el rol esta en data: { roles: [...] } de la ruta
export const rolGuard: CanActivateFn = (route) => {
  const loginS = inject(Loginservice);
  const router = inject(Router);
  const roles: string[] = route.data['roles'] ?? [];
  if (loginS.verificar() && loginS.tieneRol(...roles)) {
    return true;
  }
  return router.createUrlTree(['/']);
};
