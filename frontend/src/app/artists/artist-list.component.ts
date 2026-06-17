import { Component, OnInit, inject, signal, ChangeDetectionStrategy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Dialog } from '@angular/cdk/dialog';
import { ArtistService } from '../services/artist.service';
import { AuthService } from '../auth/auth.service';
import { ArtistResponse } from '../models/artist.model';
import { ArtistDialogComponent } from './artist-dialog.component';

@Component({
  selector: 'app-artist-list',
  standalone: true,
  imports: [CommonModule],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './artist-list.component.html'
})
export class ArtistListComponent implements OnInit {
  private readonly artistService = inject(ArtistService);
  private readonly authService = inject(AuthService);
  private readonly dialog = inject(Dialog);

  readonly artists = signal<ArtistResponse[]>([]);
  readonly loading = signal(false);
  readonly error = signal<string | null>(null);

  get isAuthenticated(): boolean {
    return this.authService.getToken() !== null;
  }

  ngOnInit(): void {
    this.loadArtists();
  }

  loadArtists(): void {
    this.loading.set(true);
    this.error.set(null);
    this.artistService.getAll().subscribe({
      next: (data) => { this.artists.set(data); this.loading.set(false); },
      error: () => { this.error.set('Failed to load artists'); this.loading.set(false); }
    });
  }

  openAdd(): void {
    const ref = this.dialog.open<ArtistResponse | undefined>(ArtistDialogComponent, { data: null });
    ref.closed.subscribe(result => { if (result) this.loadArtists(); });
  }

  openEdit(artist: ArtistResponse): void {
    const ref = this.dialog.open<ArtistResponse | undefined>(ArtistDialogComponent, { data: artist });
    ref.closed.subscribe(result => { if (result) this.loadArtists(); });
  }

  deleteArtist(id: number): void {
    if (!confirm('Delete this artist? All related albums and songs will lose their artist reference.')) return;
    this.artistService.delete(id).subscribe({
      next: () => this.loadArtists(),
      error: () => alert('Failed to delete artist')
    });
  }
}
