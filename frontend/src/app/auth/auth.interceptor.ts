import { HttpInterceptorFn, HttpRequest, HttpHandlerFn, HttpErrorResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { AuthService } from './auth.service';

export const authInterceptor: HttpInterceptorFn = (
  req: HttpRequest<unknown>,
  next: HttpHandlerFn
) => {
  const authService = inject(AuthService);
  const writeMethods = ['POST', 'PUT', 'DELETE'];

  let modifiedReq = req;
  if (writeMethods.includes(req.method)) {
    const token = authService.getToken();
    if (token) {
      modifiedReq = req.clone({
        setHeaders: { Authorization: `Bearer ${token}` }
      });
    }
    // SECURITY: Si token es null, omitir header — el backend retornará 401
  }

  return next(modifiedReq).pipe(
    catchError((error) => {
      if (error instanceof HttpErrorResponse && error.status === 401) {
        authService.clearToken();
        // SECURITY: No almacenar credenciales — simplemente notificar al usuario
        alert('Session expired, please log in again');
      }
      return throwError(() => error);
    })
  );
};
