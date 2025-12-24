import { Injectable } from '@angular/core';
import { Router } from '@angular/router';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private key = 'jwt';
  private usernameKey = 'username';

  constructor(private router: Router) {
    
  }

  setToken(token: string) {
    sessionStorage.setItem(this.key, token);
  }

  getToken(): string | null {
    return sessionStorage.getItem(this.key);
  }

  setUsername(username: string) {
    sessionStorage.setItem(this.usernameKey, username);
  }

  getUsername(): string | null {
    return sessionStorage.getItem(this.usernameKey);
  }

  clear() {
    sessionStorage.removeItem(this.key);
    sessionStorage.removeItem(this.usernameKey);
  }

  isAuthenticated(): boolean {
    return !!this.getToken();
  }
}

