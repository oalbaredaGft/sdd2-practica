import { Component, OnInit, inject, signal, ChangeDetectionStrategy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Dialog } from '@angular/cdk/dialog';
import { AlbumService } from '../services/album.service';
import { AuthService } from '../auth/auth.service';
import { AlbumResponse } from '../models/album.model';
import { AlbumDialogComponent } from './album-dialog.component';

@Component({
  selector: 'app-album-list',
  standalone: true,
  imports: [CommonModule],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './album-list.component.html'
})
export class AlbumListComponent implements OnInit {
  private readonly albumService = inject(AlbumService);
  private readonly authService = inject(AuthService);
  private readonly dialog = inject(Dialog);

  readonly albums = signal<AlbumResponse[]>([]);
  readonly loading = signal(false);
  readonly error = signal<string | null>(null);

  get isAuthenticated(): boolean { return this.authService.getToken() !== null; }

  ngOnInit(): void { this.loadAlbums(); }

  loadAlbums(): void {
    this.loading.set(true); this.error.set(null);
    this.albumService.getAll().subscribe({
      next: (data) => { this.albums.set(data); this.loading.set(false); },
      error: () => { this.error.set('Failed to load albums'); this.loading.set(false); }
    });
  }

  openAdd(): void {
    const ref = this.dialog.open<AlbumResponse | undefined>(AlbumDialogComponent, { data: null });
    ref.closed.subscribe(result => { if (result) this.loadAlbums(); });
  }

  openEdit(album: AlbumResponse): void {
    const ref = this.dialog.open<AlbumResponse | undefined>(AlbumDialogComponent, { data: album });
    ref.closed.subscribe(result => { if (result) this.loadAlbums(); });
  }

  deleteAlbum(id: number): void {
    if (!confirm('Delete this album?')) return;
    this.albumService.delete(id).subscribe({
      next: () => this.loadAlbums(),
      error: () => alert('Failed to delete album')
    });
  }
}
