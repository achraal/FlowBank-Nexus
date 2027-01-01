import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';

type AppRole = 'CLIENT' | 'CONSEILLER';

export const roleGuard = (requiredRoles: AppRole | AppRole[]): CanActivateFn => {
  return () => {
    const authService = inject(AuthService);
    const router = inject(Router);
    const roles = Array.isArray(requiredRoles) ? requiredRoles : [requiredRoles];

    if (roles.some((role) => authService.hasRole(role))) {
      return true;
    }
    return router.createUrlTree([authService.hasRole('CONSEILLER') ? '/credits-admin' : '/my-credits']);
  };
};
