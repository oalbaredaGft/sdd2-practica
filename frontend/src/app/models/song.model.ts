// BACKEND CONTRACT: coincide con SongRequest y SongResponse DTOs del backend
export interface SongRequest {
  title: string;
  artistId: number;
  albumId: number | null;
  releaseYear: number;
  genreId: number;
}

export interface SongResponse {
  id: number;
  title: string;
  artistId: number | null;
  albumId: number | null;
  releaseYear: number;
  genreId: number | null;
}
