/**
 * Frontera entre la UI y el dominio `music`. La UI solo habla con una `SongSession`: le manda órdenes y pinta el
 * `SongView` que devuelve, igual que Cenital con `GameSession`.
 *
 * Hoy la implementa `FakeSongSession` (TS provisional). Al conectar el módulo, `sharedLogic` exportará con
 * `@JsExport` una fachada con esta misma forma sobre `Song` y `SongHistory`, y solo cambiará `createSongSession`.
 */

/** Ticks por negra, como `Ticks.PER_QUARTER` en Kotlin. */
export const TICKS_PER_QUARTER = 480;

export type Mode = 'Major' | 'Minor';

export interface NoteView {
  id: number;
  /** Número MIDI, 0..127. */
  pitch: number;
  start: number;
  duration: number;
}

/** Una nota tal como la devuelve Basic Pitch: `RawNote` en el dominio. */
export interface RawNoteInput {
  pitch: number;
  startSeconds: number;
  durationSeconds: number;
  amplitude: number;
}

export interface TakeInput {
  /** Clave del audio en IndexedDB. */
  audioId: string;
  transcription: RawNoteInput[];
  latencySeconds: number;
}

export interface TakeView {
  audioId: string;
  latencySeconds: number;
  rawNotes: number;
}

export interface TrackView {
  id: number;
  name: string;
  /** Programa General MIDI, 0..127. */
  program: number;
  take: TakeView | null;
  notes: NoteView[];
}

export interface SongView {
  tempo: number;
  beats: number;
  beatUnit: number;
  /** Tónica, 0 = Do … 11 = Si. */
  tonic: number;
  mode: Mode;
  /** Rejilla de `Quantize` en ticks, o null si no se cuantiza. */
  grid: number | null;
  snapToKey: boolean;
  tracks: TrackView[];
  canUndo: boolean;
  canRedo: boolean;
}

/** La partitura de una pista ya calculada (decisión 16: la calcula el dominio; la UI solo la pinta con VexFlow). */
export interface ScoreView {
  clef: 'treble' | 'bass';
  /** Armadura en formato VexFlow: 'C', 'Bb', 'F#m'… */
  keySignature: string;
  timeSignature: string;
  measures: MeasureView[];
}

export interface MeasureView {
  elements: ScoreElementView[];
}

export interface ScoreElementView {
  /** Notas en formato VexFlow ('c#/4'). Vacío si es silencio. */
  keys: string[];
  /** Alteración a dibujar por cada key ('#', 'b', 'n' o null). */
  accidentals: (string | null)[];
  /** Figura VexFlow: 'w', 'h', 'q', '8', '16', '32'. */
  duration: string;
  dots: number;
  rest: boolean;
  /** Ligadura con el elemento siguiente (aunque esté en el compás siguiente). */
  tieToNext: boolean;
}

export interface SongSession {
  view(): SongView;
  score(trackId: number): ScoreView;

  undo(): SongView;
  redo(): SongView;

  setTempo(bpm: number): SongView;
  setTimeSignature(beats: number, beatUnit: number): SongView;
  setKey(tonic: number, mode: Mode): SongView;
  setCleanup(grid: number | null, snapToKey: boolean): SongView;

  addTrack(name: string, program: number): SongView;
  removeTrack(trackId: number): SongView;
  renameTrack(trackId: number, name: string): SongView;
  changeInstrument(trackId: number, program: number): SongView;

  record(trackId: number, take: TakeInput): SongView;
  requantize(trackId: number): SongView;

  addNote(trackId: number, pitch: number, start: number, duration: number): SongView;
  moveNote(trackId: number, noteId: number, start: number, pitch: number): SongView;
  resizeNote(trackId: number, noteId: number, duration: number): SongView;
  removeNote(trackId: number, noteId: number): SongView;

  /** Canción serializada para guardarla en IndexedDB. El formato lo decide la implementación. */
  save(): string;
}
