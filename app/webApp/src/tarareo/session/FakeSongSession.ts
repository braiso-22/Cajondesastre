import { inScale } from '../scale.ts';
import { naiveScore } from './naiveScore.ts';
import type {
  Mode, NoteView, RawNoteInput, ScoreView, SongSession, SongView, TakeInput, TrackView,
} from './SongSession.ts';
import { TICKS_PER_QUARTER } from './SongSession.ts';

/**
 * Implementación PROVISIONAL de `SongSession` en TS, para poder construir la UI antes de conectar el módulo `music`.
 * Copia las reglas de `Song` (Kotlin) lo justo: ids que no se reutilizan, transcribir descontando el retraso,
 * Quantize y SnapToKey, y deshacer con una pila de estados. Se borra cuando `sharedLogic` exporte la fachada real.
 */

interface Take {
  audioId: string;
  transcription: RawNoteInput[];
  latencySeconds: number;
}

interface Track {
  id: number;
  name: string;
  program: number;
  take: Take | null;
  notes: NoteView[];
}

interface Song {
  tempo: number;
  beats: number;
  beatUnit: number;
  tonic: number;
  mode: Mode;
  grid: number | null;
  snapToKey: boolean;
  tracks: Track[];
  nextId: number;
}

const EMPTY_SONG: Song = {
  tempo: 100, beats: 4, beatUnit: 4, tonic: 0, mode: 'Major',
  grid: TICKS_PER_QUARTER / 4, snapToKey: false, tracks: [], nextId: 0,
};

export class FakeSongSession implements SongSession {
  private past: Song[] = [];
  private future: Song[] = [];
  private current: Song;

  constructor(saved?: string) {
    this.current = saved ? (JSON.parse(saved) as Song) : EMPTY_SONG;
  }

  view(): SongView {
    const s = this.current;
    return {
      tempo: s.tempo, beats: s.beats, beatUnit: s.beatUnit, tonic: s.tonic, mode: s.mode,
      grid: s.grid, snapToKey: s.snapToKey,
      tracks: s.tracks.map(toTrackView),
      canUndo: this.past.length > 0, canRedo: this.future.length > 0,
    };
  }

  score(trackId: number): ScoreView {
    const s = this.current;
    return naiveScore(track(s, trackId).notes, s.beats, s.beatUnit, s.tonic, s.mode);
  }

  save(): string {
    return JSON.stringify(this.current);
  }

  undo(): SongView {
    if (this.past.length === 0) throw new Error('Nothing to undo');
    this.future = [this.current, ...this.future];
    this.current = this.past[this.past.length - 1];
    this.past = this.past.slice(0, -1);
    return this.view();
  }

  redo(): SongView {
    if (this.future.length === 0) throw new Error('Nothing to redo');
    this.past = [...this.past, this.current];
    this.current = this.future[0];
    this.future = this.future.slice(1);
    return this.view();
  }

  setTempo(bpm: number) { return this.commit({ ...this.current, tempo: bpm }); }
  setTimeSignature(beats: number, beatUnit: number) { return this.commit({ ...this.current, beats, beatUnit }); }
  setKey(tonic: number, mode: Mode) { return this.commit({ ...this.current, tonic, mode }); }
  setCleanup(grid: number | null, snapToKey: boolean) { return this.commit({ ...this.current, grid, snapToKey }); }

  addTrack(name: string, program: number) {
    const s = this.current;
    const added: Track = { id: s.nextId, name, program, take: null, notes: [] };
    return this.commit({ ...s, tracks: [...s.tracks, added], nextId: s.nextId + 1 });
  }

  removeTrack(trackId: number) {
    const s = this.current;
    track(s, trackId);
    return this.commit({ ...s, tracks: s.tracks.filter((t) => t.id !== trackId) });
  }

  renameTrack(trackId: number, name: string) { return this.commit(updateTrack(this.current, trackId, (t) => ({ ...t, name }))); }
  changeInstrument(trackId: number, program: number) { return this.commit(updateTrack(this.current, trackId, (t) => ({ ...t, program }))); }

  record(trackId: number, take: TakeInput) { return this.commit(transcribe(this.current, trackId, take)); }

  requantize(trackId: number) {
    const take = track(this.current, trackId).take;
    if (!take) throw new Error(`Track ${trackId} has no take to requantize`);
    return this.commit(transcribe(this.current, trackId, take));
  }

  addNote(trackId: number, pitch: number, start: number, duration: number) {
    const s = this.current;
    const note = validNote({ id: s.nextId, pitch, start, duration });
    return this.commit(updateTrack({ ...s, nextId: s.nextId + 1 }, trackId, (t) => ({ ...t, notes: [...t.notes, note] })));
  }

  moveNote(trackId: number, noteId: number, start: number, pitch: number) {
    return this.commit(updateNote(this.current, trackId, noteId, (n) => ({ ...n, start, pitch })));
  }

  resizeNote(trackId: number, noteId: number, duration: number) {
    return this.commit(updateNote(this.current, trackId, noteId, (n) => ({ ...n, duration })));
  }

  removeNote(trackId: number, noteId: number) {
    return this.commit(updateTrack(this.current, trackId, (t) => {
      note(t, noteId);
      return { ...t, notes: t.notes.filter((n) => n.id !== noteId) };
    }));
  }

  private commit(song: Song): SongView {
    this.past = [...this.past, this.current];
    this.future = [];
    this.current = song;
    return this.view();
  }
}

function toTrackView(t: Track): TrackView {
  return {
    id: t.id, name: t.name, program: t.program, notes: t.notes,
    take: t.take && { audioId: t.take.audioId, latencySeconds: t.take.latencySeconds, rawNotes: t.take.transcription.length },
  };
}

function track(s: Song, id: number): Track {
  const found = s.tracks.find((t) => t.id === id);
  if (!found) throw new Error(`Track ${id} is not in the song`);
  return found;
}

function note(t: Track, id: number): NoteView {
  const found = t.notes.find((n) => n.id === id);
  if (!found) throw new Error(`Note ${id} is not in track ${t.id}`);
  return found;
}

function updateTrack(s: Song, id: number, change: (t: Track) => Track): Song {
  const target = track(s, id);
  return { ...s, tracks: s.tracks.map((t) => (t.id === id ? change(target) : t)) };
}

function updateNote(s: Song, trackId: number, noteId: number, change: (n: NoteView) => NoteView): Song {
  return updateTrack(s, trackId, (t) => {
    const changed = validNote(change(note(t, noteId)));
    return { ...t, notes: t.notes.map((n) => (n.id === noteId ? changed : n)) };
  });
}

function validNote(n: NoteView): NoteView {
  if (n.pitch < 0 || n.pitch > 127) throw new Error(`Pitch must be in 0..127: ${n.pitch}`);
  if (n.start < 0) throw new Error(`Ticks must not be negative: ${n.start}`);
  if (n.duration <= 0) throw new Error('A note must last at least one tick');
  return n;
}

/** `Take.toNotes` + los pasos de limpieza, como `Song.transcribe` en Kotlin. */
function transcribe(s: Song, trackId: number, take: Take): Song {
  track(s, trackId);
  const ticksIn = (seconds: number) => Math.round((seconds * s.tempo / 60) * TICKS_PER_QUARTER);
  let nextId = s.nextId;
  let notes: NoteView[] = take.transcription
    .filter((raw) => raw.startSeconds + raw.durationSeconds > take.latencySeconds)
    .map((raw) => {
      const start = ticksIn(Math.max(0, raw.startSeconds - take.latencySeconds));
      const end = ticksIn(raw.startSeconds + raw.durationSeconds - take.latencySeconds);
      return { id: nextId++, pitch: raw.pitch, start, duration: end > start ? end - start : 1 };
    });
  if (s.grid !== null) notes = quantize(notes, s.grid);
  if (s.snapToKey) notes = notes.map((n) => ({ ...n, pitch: nearestInScale(n.pitch, s.tonic, s.mode) }));
  return updateTrack({ ...s, nextId }, trackId, (t) => ({ ...t, take, notes }));
}

function quantize(notes: NoteView[], grid: number): NoteView[] {
  const round = (ticks: number) => Math.floor((ticks + Math.floor(grid / 2)) / grid) * grid;
  return notes.map((n) => {
    const start = round(n.start);
    const end = round(n.start + n.duration);
    return { ...n, start, duration: end > start ? end - start : grid };
  });
}

function nearestInScale(pitch: number, tonic: number, mode: Mode): number {
  for (const delta of [0, -1, 1, -2, 2]) {
    const candidate = pitch + delta;
    if (candidate >= 0 && candidate <= 127 && inScale(candidate, tonic, mode)) return candidate;
  }
  return pitch;
}
