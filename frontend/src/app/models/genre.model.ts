// BACKEND CONTRACT: coincide con GenreRequest y GenreResponse DTOs del backend
export interface GenreRequest {
  name: string;
  decade: string;
}

export interface GenreResponse {
  id: number;
  name: string;
  decade: string;
}
