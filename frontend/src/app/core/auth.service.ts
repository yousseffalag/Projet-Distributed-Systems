import { Injectable, signal } from '@angular/core';
import Keycloak from 'keycloak-js';
import { appConfig } from './app-config';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly client = new Keycloak(appConfig.keycloak);
  private readonly roles = signal<string[]>([]);
  private readonly authenticated = signal(false);

  async initialize(): Promise<void> {
    await this.client.init({
      onLoad: 'login-required',
      pkceMethod: 'S256',
      checkLoginIframe: false,
    });
    this.authenticated.set(this.client.authenticated ?? false);

    const token = this.client.tokenParsed;
    const roles = token?.realm_access?.roles;
    this.roles.set(roles ?? []);
  }

  get username(): string {
    return this.client.tokenParsed?.['preferred_username'] ?? this.client.tokenParsed?.['name'] ?? 'Utilisateur';
  }

  get initials(): string {
    return this.username.slice(0, 2).toLocaleUpperCase('fr-FR');
  }

  isAdvisor(): boolean {
    return this.roles().includes('ADVISOR');
  }

  hasRole(role: string): boolean {
    return this.roles().includes(role);
  }

  async accessToken(): Promise<string | null> {
    if (!this.authenticated()) {
      return null;
    }
    await this.client.updateToken(30);
    return this.client.token ?? null;
  }

  logout(): Promise<void> {
    return this.client.logout({ redirectUri: window.location.origin });
  }
}
