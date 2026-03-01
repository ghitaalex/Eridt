import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { Router } from '@angular/router';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';

export const authInterceptor: HttpInterceptorFn = (req, next) => {

  const router = inject(Router);
  return next(req).pipe(
    catchError((error: HttpErrorResponse) => {
      if (error.status == 401 || error.status == 403) {
        alert('Your session has expired or you are not authorized. Please log in');

        localStorage.removeItem('auth_token');

        router.navigate(['/login']);
      }

      return throwError(() => error);
    }
    ));
};
