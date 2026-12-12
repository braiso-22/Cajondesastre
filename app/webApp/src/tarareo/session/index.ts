import { FakeSongSession } from './FakeSongSession.ts';
import type { SongSession } from './SongSession.ts';

export * from './SongSession.ts';

/**
 * El único sitio que sabe qué implementación de `SongSession` se usa. Para conectar el módulo `music`, cambiar
 * esto por la fachada que exporte `sharedLogic` (y borrar `FakeSongSession` y `naiveScore`).
 */
export function createSongSession(saved?: string): SongSession {
  return new FakeSongSession(saved);
}
