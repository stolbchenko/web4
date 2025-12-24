import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { environment } from '../../environments/environment';
import { AuthService } from './auth.service';
import { Observable } from 'rxjs';

export interface HitResponse {
  id: number;
  x: string;  
  y: string;
  r: string;
  hit: boolean;
  createdAt: string;
  username: string;
}

export interface AuthResponse {
  username: string;
  token: string;
}

export interface HitRequest {
  x: string;
  y: string;
  r: string;
}

export interface HitUpdateRequest {
  x: string;
  y: string;
}

@Injectable({ providedIn: 'root' })
export class ApiService {

  constructor(private http: HttpClient, private auth: AuthService) {}

  private authHeaders(): HttpHeaders {
    const token = this.auth.getToken();
    return token ? new HttpHeaders({ Authorization: `Bearer ${token}` }) : new HttpHeaders();
  }

  login(username: string, password: string): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${environment.apiUrl}/auth/login`, { username, password });
  }

  register(username: string, password: string, confirmPassword: string): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${environment.apiUrl}/auth/register`, { username, password, confirmPassword });
  }

  logout(): Observable<any> {
    return this.http.post(`${environment.apiUrl}/auth/logout`, {}, { headers: this.authHeaders() });
  }

  listHits(): Observable<HitResponse[]> {
    return this.http.get<HitResponse[]>(`${environment.apiUrl}/points`, { headers: this.authHeaders() });
  }

  addHit(req: HitRequest): Observable<HitResponse> {
    return this.http.post<HitResponse>(`${environment.apiUrl}/points`, req, { headers: this.authHeaders() });
  }

  deleteMyHits(): Observable<any> {
    return this.http.delete(`${environment.apiUrl}/points`, { headers: this.authHeaders() });
  }

  updateHit(id: number, req: HitUpdateRequest): Observable<HitResponse> {
    return this.http.put<HitResponse>(`${environment.apiUrl}/points/${id}`, req, { headers: this.authHeaders() });
  }
}

