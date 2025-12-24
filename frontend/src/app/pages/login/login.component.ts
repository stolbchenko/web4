import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { ApiService } from '../../core/api.service';
import { AuthService } from '../../core/auth.service';
import { NgIf } from '@angular/common';

const PASSWORD_PATTERN = /^[a-zA-Z0-9!@#$%^&*()_+\-=\[\]{}|;':",./<>?`~\\№]+$/;

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [FormsModule, NgIf],
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.scss']
})
export class LoginComponent {
  username = '';
  password = '';
  confirmPassword = '';
  error = '';
  info = '';

  constructor(private api: ApiService, private auth: AuthService, private router: Router) {}

  private validatePassword(password: string): string | null {
    if (!password || password.length < 6) {
      return 'Пароль должен быть минимум 6 символов';
    }
    if (!PASSWORD_PATTERN.test(password)) {
      return 'Пароль может содержать только цифры, английские буквы и символы (!@#$%^&* и др.)';
    }
    return null;
  }

  private validateUsername(username: string): string | null {
    if (!username || username.length < 3) {
      return 'Логин должен быть минимум 3 символа';
    }
    if (username.length > 50) {
      return 'Логин слишком длинный (максимум 50 символов)';
    }
    return null;
  }

  onSubmit() {
    this.error = '';
    this.info = '';
    
    const usernameError = this.validateUsername(this.username);
    if (usernameError) {
      this.error = usernameError;
      return;
    }
    
    const passwordError = this.validatePassword(this.password);
    if (passwordError) {
      this.error = passwordError;
      return;
    }
    
    this.api.login(this.username, this.password).subscribe({
      next: res => {
        this.auth.setToken(res.token);
        this.auth.setUsername(res.username);
        this.router.navigate(['/app']);
      },
      error: err => this.error = err.error?.message || 'Ошибка входа'
    });
  }

  onRegister() {
    this.error = '';
    this.info = '';
    
    const usernameError = this.validateUsername(this.username);
    if (usernameError) {
      this.error = usernameError;
      return;
    }
    
    const passwordError = this.validatePassword(this.password);
    if (passwordError) {
      this.error = passwordError;
      return;
    }
    
    if (this.confirmPassword !== this.password) {
      this.error = 'Пароли не совпадают. Повторите попытку';
      return;
    }
    
    this.api.register(this.username, this.password, this.confirmPassword).subscribe({
      next: _ => {
        this.info = 'Регистрация успешна. Теперь войдите.';
        this.password = '';
        this.confirmPassword = '';
      },
      error: err => this.error = err.error?.message || 'Ошибка регистрации'
    });
  }
}

