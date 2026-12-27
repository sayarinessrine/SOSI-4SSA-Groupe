import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { environment } from '../environments/environment';
import { AuthService } from './auth.service';

/** Ajoute "Authorization: Bearer <token>" a chaque appel vers la Gateway. */
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);
  const token = auth.token();
  const toGateway = req.url.startsWith(environment.gatewayUrl);
  const request = token && toGateway ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } }) : req;

  return next(request).pipe(
    catchError((err) => {
      if (err.status === 401 && toGateway) auth.logout(); // token expire : retour a la connexion
      return throwError(() => err);
    }),
  );
};
