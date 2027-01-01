import { Injectable, signal } from '@angular/core';
import Keycloak from 'keycloak-js';
import { environment } from '../../environments/environment';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly keycloak = new Keycloak({
    url: environment.keycloak.url,
    realm: environment.keycloak.realm,
    clientId: environment.keycloak.clientId,
  });

  readonly isAuthenticated = signal(false);
  readonly username = signal('');
  readonly roles = signal<string[]>([]);

  async init(): Promise<void> {
    const authenticated = await this.keycloak.init({
      onLoad: 'login-required',
      checkLoginIframe: false,
    });
    this.isAuthenticated.set(authenticated);
    if (authenticated) {
      this.username.set(this.keycloak.tokenParsed?.['preferred_username'] ?? '');
      const realmRoles = this.keycloak.tokenParsed?.['realm_access']?.roles ?? [];
      this.roles.set(realmRoles);
    }
  }

  getToken(): string | undefined {
    return this.keycloak.token;
  }

  async refreshToken(): Promise<void> {
    if (this.keycloak.authenticated) {
      await this.keycloak.updateToken(30);
    }
  }

  hasRole(role: 'CLIENT' | 'CONSEILLER'): boolean {
    return this.roles().includes(role) || this.roles().includes(`ROLE_${role}`);
  }

  getUserId(): string {
    return this.keycloak.tokenParsed?.sub
      ?? this.keycloak.tokenParsed?.['preferred_username']
      ?? 'anonymous';
  }

  logout(): void {
    this.keycloak.logout({ redirectUri: window.location.origin });
  }
}
