import {
  Component,
  OnInit,
  OnDestroy,
  inject,
  ChangeDetectionStrategy,
  ChangeDetectorRef
} from '@angular/core';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { HttpClient, HttpErrorResponse, HttpHeaders } from '@angular/common/http';
import { NgIf } from '@angular/common';
import { filter, Subscription } from 'rxjs';
import { AuthService } from '../auth/auth.service';
import { environment } from '../../environments/environment';

// BACKEND CONTRACT: coincide con HealthResponse DTO { status: string }
interface HealthResponse {
  status: string;
}

@Component({
  selector: 'app-health',
  standalone: true,
  imports: [ReactiveFormsModule, NgIf],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './health.component.html'
})
export class HealthComponent implements OnInit, OnDestroy {
  private readonly http = inject(HttpClient);
  private readonly authService = inject(AuthService);
  private readonly cdr = inject(ChangeDetectorRef);

  // token-input: editable manualmente, auto-relleno desde Section 1 (spec)
  readonly tokenControl = new FormControl('');

  loading = false;
  /** Siempre en DOM. Empty string = vacío pero visible. JSON pretty-print en éxito. */
  responseDisplay = '';
  /** Siempre en DOM. Constantes hardcoded "200 OK" / "401 Unauthorized" (spec v5). */
  statusIndicator = '';
  /** null = Hidden (no renderizado); string = visible con mensaje de error. */
  errorMsg: string | null = null;

  private tokenSub?: Subscription;
  private healthSub?: Subscription;

  ngOnInit(): void {
    // Auto-relleno: cuando Section 1 obtiene un token exitoso, propagar al token-input.
    // filter(non-null) evita el emit inicial del BehaviorSubject (null).
    // Auto-fill on failure: NO se borra el token-input (spec) — solo se actualiza en éxito.
    this.tokenSub = this.authService.token$.pipe(
      filter((token): token is string => token !== null)
    ).subscribe(token => {
      this.tokenControl.setValue(token);
      this.cdr.markForCheck();
    });
  }

  ngOnDestroy(): void {
    this.tokenSub?.unsubscribe();
    this.healthSub?.unsubscribe();
  }

  /** Deshabilitado si token está vacío, solo espacios o durante la petición (spec BR12). */
  get isButtonDisabled(): boolean {
    return !this.tokenControl.value?.trim() || this.loading;
  }

  onCheckHealth(): void {
    if (this.isButtonDisabled) return;

    // BR12 (spec): trimear el token antes de incluirlo en el header
    const token = this.tokenControl.value!.trim();

    // Transición a estado Loading — limpiar todos los outputs
    this.loading = true;
    this.responseDisplay = '';   // Cleared (spec)
    this.statusIndicator = '';   // Cleared (spec)
    this.errorMsg = null;         // Cleared (spec)

    const headers = new HttpHeaders({
      // BR1 (spec): esquema Bearer exacto — Authorization: Bearer <token>
      Authorization: `Bearer ${token}`
    });

    this.healthSub?.unsubscribe();
    this.healthSub = this.http.get<HealthResponse>(
      `${environment.apiBaseUrl}/health`,
      { headers }
    ).subscribe({
      next: (response) => {
        // Estado: Success (200)
        this.loading = false;
        // JSON.stringify pretty-print del cuerpo de respuesta (spec)
        this.responseDisplay = JSON.stringify(response, null, 2);
        // SPEC v5: "200 OK" es una constante hardcoded, no se deriva de statusText
        this.statusIndicator = '200 OK';
        this.errorMsg = null;
        this.cdr.markForCheck();
      },
      error: (err: HttpErrorResponse) => {
        this.loading = false;
        this.responseDisplay = '';

        if (err.status === 0) {
          // Error de red / backend inalcanzable
          this.statusIndicator = '';
          this.errorMsg = 'Connection error: could not reach the backend.';
        } else if (err.status === 401) {
          // SPEC v5: "401 Unauthorized" es una constante hardcoded
          this.statusIndicator = '401 Unauthorized';
          this.errorMsg = 'Authentication failed: invalid or expired token.';
        } else if (err.status >= 500) {
          this.statusIndicator = this.buildStatusLabel(err);
          this.errorMsg = 'An unexpected server error occurred. Please try again.';
        } else {
          // Otro 4xx inesperado
          this.statusIndicator = this.buildStatusLabel(err);
          this.errorMsg = `An unexpected error occurred (HTTP ${err.status}).`;
        }

        this.cdr.markForCheck();
      }
    });
  }

  /**
   * Construye el label de status para errores no-hardcoded (5xx / otros 4xx).
   * Si statusText está vacío (HTTP/2 o CORS error), solo muestra el código numérico (spec).
   */
  private buildStatusLabel(err: HttpErrorResponse): string {
    const trimmed = err.statusText?.trim() ?? '';
    return trimmed ? `${err.status} ${trimmed}` : `${err.status}`;
  }
}
