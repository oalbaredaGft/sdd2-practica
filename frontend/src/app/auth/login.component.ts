import {
  Component,
  OnDestroy,
  inject,
  ChangeDetectionStrategy,
  ChangeDetectorRef
} from '@angular/core';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { NgIf } from '@angular/common';
import { Subscription } from 'rxjs';
import { AuthService } from './auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [ReactiveFormsModule, NgIf],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './login.component.html'
})
export class LoginComponent implements OnDestroy {
  private readonly fb = inject(FormBuilder);
  private readonly authService = inject(AuthService);
  private readonly cdr = inject(ChangeDetectorRef);

  // Facade pattern: el componente nunca llama HTTP directamente para auth
  readonly loginForm = this.fb.nonNullable.group({
    username: [''],
    password: ['']
  });

  loading = false;
  /** Contenido del área token-output. Empty string = elemento visible pero vacío (spec). */
  tokenOutput = '';
  /** null = elemento Hidden (no renderizado); string = elemento visible con mensaje. */
  errorMsg: string | null = null;

  private loginSub?: Subscription;

  ngOnDestroy(): void {
    this.loginSub?.unsubscribe();
  }

  /** El botón se deshabilita si algún campo está vacío/solo-espacios o si está cargando. */
  get isButtonDisabled(): boolean {
    const { username, password } = this.loginForm.controls;
    return !username.value.trim() || !password.value.trim() || this.loading;
  }

  onSubmit(): void {
    if (this.isButtonDisabled) return;

    // Capturar valores ANTES de limpiar el formulario
    const username = this.loginForm.controls.username.value.trim();
    const password = this.loginForm.controls.password.value;

    // Transición a estado Loading
    this.loading = true;
    this.tokenOutput = '';   // Cleared (spec)
    this.errorMsg = null;    // Cleared (spec)

    // BR19 (spec): limpiar credenciales del formulario al hacer submit
    this.loginForm.reset({ username: '', password: '' });

    this.loginSub?.unsubscribe();
    this.loginSub = this.authService.login(username, password).subscribe({
      next: (response) => {
        // Estado: Success (200) — mostrar JWT, propagar a Section 2
        this.loading = false;
        this.tokenOutput = response.token;
        this.errorMsg = null;
        // Facade: propagar token a Section 2 a través del servicio
        this.authService.setToken(response.token);
        this.cdr.markForCheck();
      },
      error: (err: HttpErrorResponse) => {
        // Estado: Error — token-output = Cleared, mostrar mensaje apropiado
        this.loading = false;
        this.tokenOutput = '';

        if (err.status === 0) {
          this.errorMsg = 'Connection error: could not reach the backend.';
        } else if (err.status === 401) {
          this.errorMsg = 'Invalid credentials. Please check your username and password.';
        } else if (err.status >= 500) {
          this.errorMsg = 'An unexpected server error occurred. Please try again.';
        } else {
          this.errorMsg = `An unexpected error occurred (HTTP ${err.status}).`;
        }

        this.cdr.markForCheck();
      }
    });
  }
}
