// BACKEND CONTRACT: coincide con AlbumRequest y AlbumResponse DTOs del backend
export interface AlbumRequest {
  title: string;
  artistId: number;
  releaseYear: number;
  genreId: number;
}

export interface AlbumResponse {
  id: number;
  title: string;
  artistId: number | null;
  releaseYear: number;
  genreId: number | null;
}
