import { Component, inject, ChangeDetectionStrategy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { DIALOG_DATA, DialogRef } from '@angular/cdk/dialog';
import { ArtistService } from '../services/artist.service';
import { ArtistResponse, ArtistRequest } from '../models/artist.model';

@Component({
  selector: 'app-artist-dialog',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <h3>{{ data ? 'Edit Artist' : 'Add Artist' }}</h3>
    <form [formGroup]="form" (ngSubmit)="submit()">
      <div>
        <label>Name</label>
        <input formControlName="name" maxlength="200">
        <span *ngIf="form.get('name')?.invalid && form.get('name')?.touched">Name is required (max 200)</span>
      </div>
      <div>
        <label>Country</label>
        <input formControlName="country" maxlength="100">
        <span *ngIf="form.get('country')?.invalid && form.get('country')?.touched">Country is required (max 100)</span>
      </div>
      <div>
        <label>Birth Year</label>
        <input type="number" formControlName="birthYear" min="1000" [max]="currentYear">
        <span *ngIf="form.get('birthYear')?.invalid && form.get('birthYear')?.touched">Birth year must be between 1000 and {{ currentYear }}</span>
      </div>
      <div *ngIf="submitError" style="color:red">{{ submitError }}</div>
      <button type="submit" [disabled]="form.invalid || submitting">{{ submitting ? 'Saving...' : 'Save' }}</button>
      <button type="button" (click)="dialogRef.close()">Cancel</button>
    </form>
  `
})
export class ArtistDialogComponent {
  readonly data: ArtistResponse | null = inject(DIALOG_DATA);
  readonly dialogRef = inject(DialogRef<ArtistResponse | undefined>);
  private readonly artistService = inject(ArtistService);
  private readonly fb = inject(FormBuilder);

  readonly currentYear = new Date().getFullYear();
  submitting = false;
  submitError: string | null = null;

  readonly form = this.fb.group({
    name: [this.data?.name ?? '', [Validators.required, Validators.maxLength(200)]],
    country: [this.data?.country ?? '', [Validators.required, Validators.maxLength(100)]],
    birthYear: [this.data?.birthYear ?? null as number | null, [Validators.required, Validators.min(1000), Validators.max(this.currentYear)]]
  });

  submit(): void {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    this.submitting = true;
    this.submitError = null;
    const req: ArtistRequest = {
      name: this.form.value.name!,
      country: this.form.value.country!,
      birthYear: this.form.value.birthYear!
    };
    const op = this.data
      ? this.artistService.update(this.data.id, req)
      : this.artistService.create(req);
    op.subscribe({
      next: (result) => { this.submitting = false; this.dialogRef.close(result); },
      error: (err) => {
        this.submitting = false;
        this.submitError = err.error?.message ?? 'Failed to save artist';
      }
    });
  }
}
