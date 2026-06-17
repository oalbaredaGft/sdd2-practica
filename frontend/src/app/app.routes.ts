import { Routes } from '@angular/router';
import { LoginComponent } from './auth/login.component';
import { HealthComponent } from './health/health.component';

export const routes: Routes = [
  { path: '', redirectTo: 'artists', pathMatch: 'full' },
  { path: 'login', component: LoginComponent },
  { path: 'health', component: HealthComponent },
  { path: 'artists', loadComponent: () => import('./artists/artist-list.component').then(m => m.ArtistListComponent) },
  { path: 'genres', loadComponent: () => import('./genres/genre-list.component').then(m => m.GenreListComponent) },
  { path: 'albums', loadComponent: () => import('./albums/album-list.component').then(m => m.AlbumListComponent) },
  { path: 'songs', loadComponent: () => import('./songs/song-list.component').then(m => m.SongListComponent) },
  { path: '**', redirectTo: 'artists' }
];
