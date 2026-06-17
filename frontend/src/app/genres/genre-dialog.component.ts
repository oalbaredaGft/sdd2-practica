import { Component, inject, ChangeDetectionStrategy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, Validators, AbstractControl, ValidationErrors } from '@angular/forms';
import { DIALOG_DATA, DialogRef } from '@angular/cdk/dialog';
import { GenreService } from '../services/genre.service';
import { GenreResponse, GenreRequest } from '../models/genre.model';

function decadeValidator(control: AbstractControl): ValidationErrors | null {
  const value: string = control.value ?? '';
  const match = /^(\d{4})s$/.exec(value);
  if (!match) return { decade: true };
  const year = parseInt(match[1], 10);
  const currentYear = new Date().getFullYear();
  if (year < 1000 || year > currentYear || year % 10 !== 0) return { decade: true };
  return null;
}

@Component({
  selector: 'app-genre-dialog',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <h3>{{ data ? 'Edit Genre' : 'Add Genre' }}</h3>
    <form [formGroup]="form" (ngSubmit)="submit()">
      <div>
        <label>Name</label>
        <input formControlName="name" maxlength="100">
        <span *ngIf="form.get('name')?.invalid && form.get('name')?.touched">Name is required (max 100)</span>
      </div>
      <div>
        <label>Decade (e.g. 1970s)</label>
        <input formControlName="decade" placeholder="e.g. 1970s">
        <span *ngIf="form.get('decade')?.invalid && form.get('decade')?.touched">Decade must be format YYYYs (year 1000–current, multiple of 10)</span>
      </div>
      <div *ngIf="submitError" style="color:red">{{ submitError }}</div>
      <button type="submit" [disabled]="form.invalid || submitting">{{ submitting ? 'Saving...' : 'Save' }}</button>
      <button type="button" (click)="dialogRef.close()">Cancel</button>
    </form>
  `
})
export class GenreDialogComponent {
  readonly data: GenreResponse | null = inject(DIALOG_DATA);
  readonly dialogRef = inject(DialogRef<GenreResponse | undefined>);
  private readonly genreService = inject(GenreService);
  private readonly fb = inject(FormBuilder);

  submitting = false;
  submitError: string | null = null;

  readonly form = this.fb.group({
    name: [this.data?.name ?? '', [Validators.required, Validators.maxLength(100)]],
    decade: [this.data?.decade ?? '', [Validators.required, decadeValidator]]
  });

  submit(): void {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    this.submitting = true;
    this.submitError = null;
    const req: GenreRequest = { name: this.form.value.name!, decade: this.form.value.decade! };
    const op = this.data ? this.genreService.update(this.data.id, req) : this.genreService.create(req);
    op.subscribe({
      next: (result) => { this.submitting = false; this.dialogRef.close(result); },
      error: (err) => { this.submitting = false; this.submitError = err.error?.message ?? 'Failed to save genre'; }
    });
  }
}
