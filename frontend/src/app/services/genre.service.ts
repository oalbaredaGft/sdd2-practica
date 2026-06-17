import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { GenreRequest, GenreResponse } from '../models/genre.model';

// Facade pattern: componentes nunca llaman HttpClient directamente
@Injectable({ providedIn: 'root' })
export class GenreService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiBaseUrl}/genres`;

  getAll(): Observable<GenreResponse[]> { return this.http.get<GenreResponse[]>(this.base); }
  getById(id: number): Observable<GenreResponse> { return this.http.get<GenreResponse>(`${this.base}/${id}`); }
  create(req: GenreRequest): Observable<GenreResponse> { return this.http.post<GenreResponse>(this.base, req); }
  update(id: number, req: GenreRequest): Observable<GenreResponse> { return this.http.put<GenreResponse>(`${this.base}/${id}`, req); }
  delete(id: number): Observable<void> { return this.http.delete<void>(`${this.base}/${id}`); }
}
