import { Component, OnInit, inject, signal, ChangeDetectionStrategy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { DIALOG_DATA, DialogRef } from '@angular/cdk/dialog';
import { AlbumService } from '../services/album.service';
import { ArtistService } from '../services/artist.service';
import { GenreService } from '../services/genre.service';
import { AlbumResponse, AlbumRequest } from '../models/album.model';
import { ArtistResponse } from '../models/artist.model';
import { GenreResponse } from '../models/genre.model';

@Component({
  selector: 'app-album-dialog',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <h3>{{ data ? 'Edit Album' : 'Add Album' }}</h3>
    <div *ngIf="dropdownError()" style="color:red">{{ dropdownError() }}<br>Cannot save until dropdowns load.</div>
    <form *ngIf="!dropdownError()" [formGroup]="form" (ngSubmit)="submit()">
      <div>
        <label>Title</label>
        <input formControlName="title" maxlength="200">
        <span *ngIf="form.get('title')?.invalid && form.get('title')?.touched">Title is required (max 200)</span>
      </div>
      <div>
        <label>Artist</label>
        <select formControlName="artistId">
          <option value="">— Select artist —</option>
          <option *ngFor="let a of artists()" [value]="a.id">{{ a.name }}</option>
        </select>
        <span *ngIf="form.get('artistId')?.invalid && form.get('artistId')?.touched">Artist is required</span>
      </div>
      <div>
        <label>Release Year</label>
        <input type="number" formControlName="releaseYear" min="1000" [max]="currentYear">
        <span *ngIf="form.get('releaseYear')?.invalid && form.get('releaseYear')?.touched">Release year must be between 1000 and {{ currentYear }}</span>
      </div>
      <div>
        <label>Genre</label>
        <select formControlName="genreId">
          <option value="">— Select genre —</option>
          <option *ngFor="let g of genres()" [value]="g.id">{{ g.name }}</option>
        </select>
        <span *ngIf="form.get('genreId')?.invalid && form.get('genreId')?.touched">Genre is required</span>
      </div>
      <div *ngIf="submitError" style="color:red">{{ submitError }}</div>
      <button type="submit" [disabled]="form.invalid || submitting">{{ submitting ? 'Saving...' : 'Save' }}</button>
      <button type="button" (click)="dialogRef.close()">Cancel</button>
    </form>
  `
})
export class AlbumDialogComponent implements OnInit {
  readonly data: AlbumResponse | null = inject(DIALOG_DATA);
  readonly dialogRef = inject(DialogRef<AlbumResponse | undefined>);
  private readonly albumService = inject(AlbumService);
  private readonly artistService = inject(ArtistService);
  private readonly genreService = inject(GenreService);
  private readonly fb = inject(FormBuilder);

  readonly currentYear = new Date().getFullYear();
  readonly artists = signal<ArtistResponse[]>([]);
  readonly genres = signal<GenreResponse[]>([]);
  readonly dropdownError = signal<string | null>(null);
  submitting = false;
  submitError: string | null = null;

  readonly form = this.fb.group({
    title: [this.data?.title ?? '', [Validators.required, Validators.maxLength(200)]],
    artistId: [this.data?.artistId ?? '' as number | string, [Validators.required]],
    releaseYear: [this.data?.releaseYear ?? null as number | null, [Validators.required, Validators.min(1000), Validators.max(this.currentYear)]],
    genreId: [this.data?.genreId ?? '' as number | string, [Validators.required]]
  });

  ngOnInit(): void {
    this.artistService.getAll().subscribe({
      next: (data) => this.artists.set(data),
      error: () => this.dropdownError.set('Failed to load artists or genres. Close and retry.')
    });
    this.genreService.getAll().subscribe({
      next: (data) => this.genres.set(data),
      error: () => this.dropdownError.set('Failed to load artists or genres. Close and retry.')
    });
  }

  submit(): void {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    this.submitting = true;
    this.submitError = null;
    const req: AlbumRequest = {
      title: this.form.value.title!,
      artistId: Number(this.form.value.artistId),
      releaseYear: this.form.value.releaseYear!,
      genreId: Number(this.form.value.genreId)
    };
    const op = this.data ? this.albumService.update(this.data.id, req) : this.albumService.create(req);
    op.subscribe({
      next: (result) => { this.submitting = false; this.dialogRef.close(result); },
      error: (err) => { this.submitting = false; this.submitError = err.error?.message ?? 'Failed to save album'; }
    });
  }
}
