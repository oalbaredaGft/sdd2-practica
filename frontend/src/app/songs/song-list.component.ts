import { Component, OnInit, inject, signal, ChangeDetectionStrategy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Dialog } from '@angular/cdk/dialog';
import { SongService } from '../services/song.service';
import { AuthService } from '../auth/auth.service';
import { SongResponse } from '../models/song.model';
import { SongDialogComponent } from './song-dialog.component';

@Component({
  selector: 'app-song-list',
  standalone: true,
  imports: [CommonModule],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './song-list.component.html'
})
export class SongListComponent implements OnInit {
  private readonly songService = inject(SongService);
  private readonly authService = inject(AuthService);
  private readonly dialog = inject(Dialog);

  readonly songs = signal<SongResponse[]>([]);
  readonly loading = signal(false);
  readonly error = signal<string | null>(null);

  get isAuthenticated(): boolean { return this.authService.getToken() !== null; }

  ngOnInit(): void { this.loadSongs(); }

  loadSongs(): void {
    this.loading.set(true); this.error.set(null);
    this.songService.getAll().subscribe({
      next: (data) => { this.songs.set(data); this.loading.set(false); },
      error: () => { this.error.set('Failed to load songs'); this.loading.set(false); }
    });
  }

  openAdd(): void {
    const ref = this.dialog.open<SongResponse | undefined>(SongDialogComponent, { data: null });
    ref.closed.subscribe(result => { if (result) this.loadSongs(); });
  }

  openEdit(song: SongResponse): void {
    const ref = this.dialog.open<SongResponse | undefined>(SongDialogComponent, { data: song });
    ref.closed.subscribe(result => { if (result) this.loadSongs(); });
  }

  deleteSong(id: number): void {
    if (!confirm('Delete this song?')) return;
    this.songService.delete(id).subscribe({
      next: () => this.loadSongs(),
      error: () => alert('Failed to delete song')
    });
  }
}
