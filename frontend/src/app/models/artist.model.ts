// BACKEND CONTRACT: coincide con ArtistRequest y ArtistResponse DTOs del backend
export interface ArtistRequest {
  name: string;
  country: string;
  birthYear: number;
}

export interface ArtistResponse {
  id: number;
  name: string;
  country: string;
  birthYear: number;
}
