/**
 * IndexedDB (decisión 9 de la idea): el audio de las tomas y la canción guardada, solo en este navegador.
 * Una sola canción por ahora, con la clave `current`.
 */

const DB_NAME = 'tarareo';
const AUDIO = 'audio';
const SONGS = 'songs';

let opening: Promise<IDBDatabase> | null = null;

function db(): Promise<IDBDatabase> {
  opening ??= new Promise((resolve, reject) => {
    const request = indexedDB.open(DB_NAME, 1);
    request.onupgradeneeded = () => {
      request.result.createObjectStore(AUDIO);
      request.result.createObjectStore(SONGS);
    };
    request.onsuccess = () => resolve(request.result);
    request.onerror = () => reject(request.error);
  });
  return opening;
}

async function run<T>(store: string, mode: IDBTransactionMode, action: (s: IDBObjectStore) => IDBRequest<T>): Promise<T> {
  const database = await db();
  return new Promise((resolve, reject) => {
    const request = action(database.transaction(store, mode).objectStore(store));
    request.onsuccess = () => resolve(request.result);
    request.onerror = () => reject(request.error);
  });
}

export const saveAudio = (id: string, wav: Blob) => run(AUDIO, 'readwrite', (s) => s.put(wav, id));
export const loadAudio = (id: string) => run<Blob | undefined>(AUDIO, 'readonly', (s) => s.get(id));

export const saveSong = (json: string) => run(SONGS, 'readwrite', (s) => s.put(json, 'current'));
export const loadSong = () => run<string | undefined>(SONGS, 'readonly', (s) => s.get('current'));

/** Borra la canción y el audio que ya no usa ninguna pista. */
export async function pruneAudio(used: Set<string>) {
  const keys = await run(AUDIO, 'readonly', (s) => s.getAllKeys());
  await Promise.all(keys.filter((k) => !used.has(String(k))).map((k) => run(AUDIO, 'readwrite', (s) => s.delete(k))));
}
