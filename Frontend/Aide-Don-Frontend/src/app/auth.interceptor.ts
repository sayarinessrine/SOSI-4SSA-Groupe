import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { environment } from '../environments/environment';
import { AuthService } from './auth.service';

/** Ajoute "Authorization: Bearer <token>" à chaque appel vers la Gateway. */
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);
  const session = auth.session();
  if (!session || !req.url.startsWith(environment.gatewayUrl)) return next(req);

  // En mode démo il n'y a pas de token : X-User-Id simule l'utilisateur.
  const setHeaders: Record<string, string> = session.token
    ? { Authorization: `Bearer ${session.token}` }
    : { 'X-User-Id': session.username };
  return next(req.clone({ setHeaders })).pipe(
    catchError((err) => {
      if (err.status === 401) auth.logout(); // token expiré : retour à la connexion
      return throwError(() => err);
    }),
  );
};
