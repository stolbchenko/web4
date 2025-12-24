import { Routes } from '@angular/router';
import { LoginComponent } from './pages/login/login.component';
import { AppPageComponent } from './pages/app/app-page.component';
import { AuthGuard } from './core/auth.guard';

export const routes: Routes = [
  { path: 'login', component: LoginComponent },
  { path: 'app', component: AppPageComponent, canActivate: [AuthGuard] },
  { path: '**', redirectTo: 'login' }
];

