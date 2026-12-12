import type { MeasureView, Mode, NoteView, ScoreElementView, ScoreView } from './SongSession.ts';
import { TICKS_PER_QUARTER } from './SongSession.ts';

/**
 * Partitura PROVISIONAL para `FakeSongSession`. La de verdad es `music.notation` en Kotlin (decisión 16).
 * Simplificaciones: una sola voz (las notas que empiezan juntas forman un acorde y una nota que se solapa con la
 * siguiente se corta), figuras de forma voraz sin alinear a los pulsos y nada más corto que una fusa.
 */

const NAMES_SHARP = ['c', 'c#', 'd', 'd#', 'e', 'f', 'f#', 'g', 'g#', 'a', 'a#', 'b'];
const NAMES_FLAT = ['c', 'db', 'd', 'eb', 'e', 'f', 'gb', 'g', 'ab', 'a', 'bb', 'b'];
const TONIC_SHARP = ['C', 'C#', 'D', 'D#', 'E', 'F', 'F#', 'G', 'G#', 'A', 'A#', 'B'];
const TONIC_FLAT = ['C', 'Db', 'D', 'Eb', 'E', 'F', 'Gb', 'G', 'Ab', 'A', 'Bb', 'B'];

/** Tónicas (de la tonalidad mayor relativa) que se escriben con bemoles. */
const FLAT_MAJORS = new Set([5, 10, 3, 8, 1, 6]);

const Q = TICKS_PER_QUARTER;
const FIGURES: { ticks: number; duration: string; dots: number }[] = [
  { ticks: Q * 4, duration: 'w', dots: 0 },
  { ticks: Q * 3, duration: 'h', dots: 1 },
  { ticks: Q * 2, duration: 'h', dots: 0 },
  { ticks: (Q * 3) / 2, duration: 'q', dots: 1 },
  { ticks: Q, duration: 'q', dots: 0 },
  { ticks: (Q * 3) / 4, duration: '8', dots: 1 },
  { ticks: Q / 2, duration: '8', dots: 0 },
  { ticks: (Q * 3) / 8, duration: '16', dots: 1 },
  { ticks: Q / 4, duration: '16', dots: 0 },
  { ticks: Q / 8, duration: '32', dots: 0 },
];
const SMALLEST = Q / 8;

interface Span {
  start: number;
  end: number;
  pitches: number[];
}

export function naiveScore(notes: NoteView[], beats: number, beatUnit: number, tonic: number, mode: Mode): ScoreView {
  const majorTonic = mode === 'Major' ? tonic : (tonic + 3) % 12;
  const flats = FLAT_MAJORS.has(majorTonic);
  const names = flats ? NAMES_FLAT : NAMES_SHARP;
  const scale = new Set(keyScale(tonic, mode));
  const measureTicks = (Q * 4 * beats) / beatUnit;

  const spans = toSpans(notes);
  const lastEnd = spans.length ? spans[spans.length - 1].end : 0;
  const measureCount = Math.max(1, Math.ceil(lastEnd / measureTicks));

  const measures: MeasureView[] = [];
  for (let m = 0; m < measureCount; m++) {
    const from = m * measureTicks;
    const to = from + measureTicks;
    const elements: ScoreElementView[] = [];
    let cursor = from;
    for (const span of spans) {
      if (span.end <= from || span.start >= to) continue;
      const start = Math.max(span.start, from);
      if (start > cursor) elements.push(...figures(start - cursor, [], names, scale, false));
      const end = Math.min(span.end, to);
      elements.push(...figures(end - start, span.pitches, names, scale, span.end > to));
      cursor = end;
    }
    if (cursor < to) elements.push(...figures(to - cursor, [], names, scale, false));
    measures.push({ elements });
  }

  const average = notes.length ? notes.reduce((sum, n) => sum + n.pitch, 0) / notes.length : 60;
  const keyName = (flats ? TONIC_FLAT : TONIC_SHARP)[tonic] + (mode === 'Minor' ? 'm' : '');
  return { clef: average < 57 ? 'bass' : 'treble', keySignature: keyName, timeSignature: `${beats}/${beatUnit}`, measures };
}

/** Agrupa en acordes y quita los solapes, redondeando a la figura más pequeña. */
function toSpans(notes: NoteView[]): Span[] {
  const round = (t: number) => Math.round(t / SMALLEST) * SMALLEST;
  const byStart = new Map<number, Span>();
  for (const n of notes) {
    const start = round(n.start);
    const end = Math.max(start + SMALLEST, round(n.start + n.duration));
    const span = byStart.get(start);
    if (span) {
      span.end = Math.min(span.end, end);
      if (!span.pitches.includes(n.pitch)) span.pitches.push(n.pitch);
    } else {
      byStart.set(start, { start, end, pitches: [n.pitch] });
    }
  }
  const spans = [...byStart.values()].sort((a, b) => a.start - b.start);
  spans.forEach((span, i) => {
    const next = spans[i + 1];
    if (next && span.end > next.start) span.end = next.start;
    span.pitches.sort((a, b) => a - b);
  });
  return spans;
}

/** Parte [ticks] en figuras, ligadas entre sí si son notas. */
function figures(ticks: number, pitches: number[], names: string[], scale: Set<number>, tieAtEnd: boolean): ScoreElementView[] {
  const result: ScoreElementView[] = [];
  let left = ticks;
  while (left >= SMALLEST) {
    const figure = FIGURES.find((f) => f.ticks <= left)!;
    left -= figure.ticks;
    const rest = pitches.length === 0;
    result.push({
      keys: rest ? [] : pitches.map((p) => `${names[p % 12]}/${Math.floor(p / 12) - 1}`),
      accidentals: rest ? [] : pitches.map((p) => accidental(p, names, scale)),
      duration: figure.duration,
      dots: figure.dots,
      rest,
      tieToNext: !rest && (left >= SMALLEST || tieAtEnd),
    });
  }
  return result;
}

/** Sin alteración si la nota está en la escala; si no, la que lleva su nombre. Simplificado: no recuerda alteraciones dentro del compás. */
function accidental(pitch: number, names: string[], scale: Set<number>): string | null {
  const pc = pitch % 12;
  if (scale.has(pc)) return null;
  const name = names[pc];
  if (name.length === 1) return 'n';
  return name[1] === '#' ? '#' : 'b';
}

function keyScale(tonic: number, mode: Mode): number[] {
  const steps = mode === 'Major' ? [0, 2, 4, 5, 7, 9, 11] : [0, 2, 3, 5, 7, 8, 10];
  return steps.map((s) => (tonic + s) % 12);
}
