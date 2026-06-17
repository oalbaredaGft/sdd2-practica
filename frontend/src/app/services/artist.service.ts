import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { ArtistRequest, ArtistResponse } from '../models/artist.model';

// Facade pattern: componentes nunca llaman HttpClient directamente
@Injectable({ providedIn: 'root' })
export class ArtistService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiBaseUrl}/artists`;

  getAll(): Observable<ArtistResponse[]> { return this.http.get<ArtistResponse[]>(this.base); }
  getById(id: number): Observable<ArtistResponse> { return this.http.get<ArtistResponse>(`${this.base}/${id}`); }
  create(req: ArtistRequest): Observable<ArtistResponse> { return this.http.post<ArtistResponse>(this.base, req); }
  update(id: number, req: ArtistRequest): Observable<ArtistResponse> { return this.http.put<ArtistResponse>(`${this.base}/${id}`, req); }
  delete(id: number): Observable<void> { return this.http.delete<void>(`${this.base}/${id}`); }
}
