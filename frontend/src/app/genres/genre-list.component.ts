import { Component, OnInit, inject, signal, ChangeDetectionStrategy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Dialog } from '@angular/cdk/dialog';
import { GenreService } from '../services/genre.service';
import { AuthService } from '../auth/auth.service';
import { GenreResponse } from '../models/genre.model';
import { GenreDialogComponent } from './genre-dialog.component';

@Component({
  selector: 'app-genre-list',
  standalone: true,
  imports: [CommonModule],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './genre-list.component.html'
})
export class GenreListComponent implements OnInit {
  private readonly genreService = inject(GenreService);
  private readonly authService = inject(AuthService);
  private readonly dialog = inject(Dialog);

  readonly genres = signal<GenreResponse[]>([]);
  readonly loading = signal(false);
  readonly error = signal<string | null>(null);

  get isAuthenticated(): boolean { return this.authService.getToken() !== null; }

  ngOnInit(): void { this.loadGenres(); }

  loadGenres(): void {
    this.loading.set(true); this.error.set(null);
    this.genreService.getAll().subscribe({
      next: (data) => { this.genres.set(data); this.loading.set(false); },
      error: () => { this.error.set('Failed to load genres'); this.loading.set(false); }
    });
  }

  openAdd(): void {
    const ref = this.dialog.open<GenreResponse | undefined>(GenreDialogComponent, { data: null });
    ref.closed.subscribe(result => { if (result) this.loadGenres(); });
  }

  openEdit(genre: GenreResponse): void {
    const ref = this.dialog.open<GenreResponse | undefined>(GenreDialogComponent, { data: genre });
    ref.closed.subscribe(result => { if (result) this.loadGenres(); });
  }

  deleteGenre(id: number): void {
    if (!confirm('Delete this genre?')) return;
    this.genreService.delete(id).subscribe({
      next: () => this.loadGenres(),
      error: () => alert('Failed to delete genre')
    });
  }
}
