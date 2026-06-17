import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { SongRequest, SongResponse } from '../models/song.model';

// Facade pattern: componentes nunca llaman HttpClient directamente
@Injectable({ providedIn: 'root' })
export class SongService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiBaseUrl}/songs`;

  getAll(): Observable<SongResponse[]> { return this.http.get<SongResponse[]>(this.base); }
  getById(id: number): Observable<SongResponse> { return this.http.get<SongResponse>(`${this.base}/${id}`); }
  create(req: SongRequest): Observable<SongResponse> { return this.http.post<SongResponse>(this.base, req); }
  update(id: number, req: SongRequest): Observable<SongResponse> { return this.http.put<SongResponse>(`${this.base}/${id}`, req); }
  delete(id: number): Observable<void> { return this.http.delete<void>(`${this.base}/${id}`); }
}
