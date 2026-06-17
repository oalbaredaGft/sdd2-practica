import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { BehaviorSubject, Observable } from 'rxjs';
import { environment } from '../../environments/environment';

// BACKEND CONTRACT: coincide con TokenResponse DTO { token: string, expiresIn: number }
export interface TokenResponse {
  token: string;
  expiresIn: number;
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);

  // BR11 (spec): token almacenado ÚNICAMENTE en memoria — nunca en localStorage,
  // sessionStorage ni cookies.
  private readonly tokenSubject = new BehaviorSubject<string | null>(null);

  /** Observable del token más reciente obtenido exitosamente. */
  readonly token$ = this.tokenSubject.asObservable();

  /**
   * Propaga un nuevo token exitoso para que la Section 2 lo auto-rellene.
   * Solo debe llamarse tras un login 200 OK.
   */
  setToken(token: string): void {
    this.tokenSubject.next(token);
  }

  /**
   * Retorna el token actual (sincrónico).
   * Usado por AuthInterceptor para adjuntar el header Authorization.
   */
  getToken(): string | null {
    return this.tokenSubject.getValue();
  }

  /**
   * Limpia el token (llamado desde AuthInterceptor tras 401).
   * SECURITY: Invalida la sesión en memoria inmediatamente.
   */
  clearToken(): void {
    this.tokenSubject.next(null);
  }

  /**
   * Llama a POST /api/auth/token.
   * Las credenciales NO se almacenan en el servicio; son descartadas tras la llamada.
   */
  login(username: string, password: string): Observable<TokenResponse> {
    return this.http.post<TokenResponse>(
      `${environment.apiBaseUrl}/auth/token`,
      { username, password }
    );
  }
}
