import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';

export const roleGuard = (requiredRole: 'CLIENT' | 'CONSEILLER'): CanActivateFn => {
  return () => {
    const authService = inject(AuthService);
    const router = inject(Router);
    if (authService.hasRole(requiredRole)) {
      return true;
    }
    return router.createUrlTree([authService.hasRole('CONSEILLER') ? '/credits-admin' : '/my-credits']);
  };
};
