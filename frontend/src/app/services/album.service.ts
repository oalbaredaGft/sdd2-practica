import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { AlbumRequest, AlbumResponse } from '../models/album.model';

// Facade pattern: componentes nunca llaman HttpClient directamente
@Injectable({ providedIn: 'root' })
export class AlbumService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiBaseUrl}/albums`;

  getAll(): Observable<AlbumResponse[]> { return this.http.get<AlbumResponse[]>(this.base); }
  getById(id: number): Observable<AlbumResponse> { return this.http.get<AlbumResponse>(`${this.base}/${id}`); }
  create(req: AlbumRequest): Observable<AlbumResponse> { return this.http.post<AlbumResponse>(this.base, req); }
  update(id: number, req: AlbumRequest): Observable<AlbumResponse> { return this.http.put<AlbumResponse>(`${this.base}/${id}`, req); }
  delete(id: number): Observable<void> { return this.http.delete<void>(`${this.base}/${id}`); }
}
