import { useEffect, useMemo, useRef, useState } from 'react';
import type { PointerEvent as ReactPointerEvent } from 'react';
import { inScale } from '../scale.ts';
import type { NoteView, SongView, TrackView } from '../session/index.ts';
import { TICKS_PER_QUARTER } from '../session/index.ts';
import { pitchName } from '../audio/instruments.ts';

/**
 * El editor principal (decisión 5 de la idea). Clic en un hueco añade una nota; arrastrar la mueve; arrastrar el
 * borde derecho cambia su duración; Supr o clic derecho la borra. Todo se ajusta a la rejilla de la canción.
 * Mientras se arrastra solo cambia un borrador local: a la sesión se manda una orden al soltar, así cada
 * arrastre es un único paso de deshacer.
 */

const ROW = 14;
const KEYS_WIDTH = 52;
const HANDLE = 6;
const DEFAULT_GRID = TICKS_PER_QUARTER / 4;

interface Props {
  song: SongView;
  track: TrackView;
  /** Ticks de la posición de reproducción, o null si no suena nada. Se consulta en cada frame. */
  position: () => number | null;
  onAdd: (pitch: number, start: number, duration: number) => void;
  onMove: (noteId: number, start: number, pitch: number) => void;
  onResize: (noteId: number, duration: number) => void;
  onRemove: (noteId: number) => void;
  onPreview: (pitch: number) => void;
}

type Drag =
  | { kind: 'move'; note: NoteView; fromTicks: number; fromPitch: number; draft: NoteView }
  | { kind: 'resize'; note: NoteView; fromTicks: number; draft: NoteView };

export function PianoRoll({ song, track, position, onAdd, onMove, onResize, onRemove, onPreview }: Props) {
  const [zoom, setZoom] = useState(90); // píxeles por negra
  const [selected, setSelected] = useState<number | null>(null);
  const [drag, setDrag] = useState<Drag | null>(null);
  const [lastDuration, setLastDuration] = useState<number | null>(null);
  const svgRef = useRef<SVGSVGElement>(null);
  const playheadRef = useRef<SVGLineElement>(null);
  const scrollRef = useRef<HTMLDivElement>(null);

  const grid = song.grid ?? DEFAULT_GRID;
  const pxPerTick = zoom / TICKS_PER_QUARTER;
  const measure = (TICKS_PER_QUARTER * 4 * song.beats) / song.beatUnit;
  const beat = (TICKS_PER_QUARTER * 4) / song.beatUnit;

  const [low, high] = useMemo(() => {
    const pitches = track.notes.map((n) => n.pitch);
    return [Math.max(0, Math.min(48, ...pitches.map((p) => p - 3))), Math.min(127, Math.max(84, ...pitches.map((p) => p + 3)))];
  }, [track.notes]);
  const rows = high - low + 1;
  const lastEnd = Math.max(0, ...track.notes.map((n) => n.start + n.duration));
  const measures = Math.max(8, Math.ceil(lastEnd / measure) + 2);
  const width = measures * measure * pxPerTick;
  const height = rows * ROW;
  const y = (pitch: number) => (high - pitch) * ROW;

  // Al cambiar de pista, centrar la vista en sus notas.
  useEffect(() => {
    const el = scrollRef.current;
    if (!el) return;
    const pitches = track.notes.map((n) => n.pitch);
    const middle = pitches.length ? (Math.min(...pitches) + Math.max(...pitches)) / 2 : 64;
    el.scrollTop = y(middle) - el.clientHeight / 2;
    setSelected(null);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [track.id]);

  // Cursor de reproducción, fuera de React para no repintar todo en cada frame.
  useEffect(() => {
    let frame = 0;
    const tick = () => {
      const ticks = position();
      const line = playheadRef.current;
      if (line) {
        line.style.display = ticks === null ? 'none' : '';
        if (ticks !== null) {
          const x = String(ticks * pxPerTick);
          line.setAttribute('x1', x);
          line.setAttribute('x2', x);
        }
      }
      frame = requestAnimationFrame(tick);
    };
    frame = requestAnimationFrame(tick);
    return () => cancelAnimationFrame(frame);
  }, [position, pxPerTick]);

  // Supr / Retroceso borran la nota seleccionada.
  useEffect(() => {
    const onKey = (event: KeyboardEvent) => {
      if (selected === null || isTyping(event)) return;
      if (event.key === 'Delete' || event.key === 'Backspace') {
        event.preventDefault();
        onRemove(selected);
        setSelected(null);
      }
    };
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, [selected, onRemove]);

  const point = (event: { clientX: number; clientY: number }) => {
    const rect = svgRef.current!.getBoundingClientRect();
    const ticks = Math.max(0, (event.clientX - rect.left) / pxPerTick);
    const pitch = Math.max(low, Math.min(high, high - Math.floor((event.clientY - rect.top) / ROW)));
    return { ticks, pitch };
  };
  const snap = (ticks: number) => Math.max(0, Math.round(ticks / grid) * grid);

  const onBackgroundDown = (event: ReactPointerEvent) => {
    if (event.button !== 0) return;
    const { ticks, pitch } = point(event);
    const start = Math.floor(ticks / grid) * grid;
    onAdd(pitch, start, lastDuration ?? grid);
    onPreview(pitch);
  };

  const onNoteDown = (event: ReactPointerEvent, note: NoteView) => {
    event.stopPropagation();
    if (event.button === 2) return;
    setSelected(note.id);
    const { ticks, pitch } = point(event);
    const rect = (event.currentTarget as SVGRectElement).getBoundingClientRect();
    const onHandle = event.clientX > rect.right - HANDLE;
    (event.target as Element).setPointerCapture?.(event.pointerId);
    setDrag(onHandle
      ? { kind: 'resize', note, fromTicks: ticks, draft: note }
      : { kind: 'move', note, fromTicks: ticks, fromPitch: pitch, draft: note });
    if (!onHandle) onPreview(note.pitch);
  };

  /** El borrador para la posición del puntero. Se calcula también al soltar: el último render puede ir por detrás. */
  const draftAt = (current: Drag, event: { clientX: number; clientY: number }): NoteView => {
    const { ticks, pitch } = point(event);
    const { note } = current;
    if (current.kind === 'move') {
      return { ...note, start: snap(note.start + ticks - current.fromTicks), pitch: note.pitch + pitch - current.fromPitch };
    }
    const end = Math.max(note.start + grid, snap(note.start + note.duration + ticks - current.fromTicks));
    return { ...note, duration: end - note.start };
  };

  const onPointerMove = (event: ReactPointerEvent) => {
    if (!drag) return;
    const draft = draftAt(drag, event);
    if (draft.pitch !== drag.draft.pitch) onPreview(draft.pitch);
    setDrag({ ...drag, draft });
  };

  const onPointerUp = (event: ReactPointerEvent) => {
    if (!drag) return;
    const note = drag.note;
    const draft = draftAt(drag, event);
    if (drag.kind === 'move' && (draft.start !== note.start || draft.pitch !== note.pitch)) onMove(note.id, draft.start, draft.pitch);
    if (drag.kind === 'resize' && draft.duration !== note.duration) {
      onResize(note.id, draft.duration);
      setLastDuration(draft.duration);
    }
    setDrag(null);
  };

  const notes = track.notes.map((n) => (drag && drag.note.id === n.id ? drag.draft : n));

  return (
    <div className="roll">
      <div className="roll-toolbar">
        <span>{track.notes.length} notas</span>
        <label>
          Zoom
          <input type="range" min={30} max={240} value={zoom} onChange={(e) => setZoom(Number(e.target.value))} />
        </label>
        <span className="hint">Clic: añadir · Arrastrar: mover · Borde: duración · Supr o clic derecho: borrar</span>
      </div>
      <div className="roll-scroll" ref={scrollRef}>
        <div className="roll-keys" style={{ height }}>
          {range(low, high).reverse().map((p) => (
            <div
              key={p}
              className={`roll-key ${isBlack(p) ? 'black' : 'white'} ${p % 12 === 0 ? 'c' : ''}`}
              style={{ height: ROW, width: KEYS_WIDTH }}
              onPointerDown={() => onPreview(p)}
            >
              {p % 12 === 0 ? pitchName(p) : ''}
            </div>
          ))}
        </div>
        <svg
          ref={svgRef}
          className="roll-grid"
          width={width}
          height={height}
          onPointerDown={onBackgroundDown}
          onPointerMove={onPointerMove}
          onPointerUp={onPointerUp}
          onPointerCancel={() => setDrag(null)}
          onContextMenu={(e) => e.preventDefault()}
        >
          {range(low, high).map((p) => (
            <rect
              key={p}
              x={0}
              y={y(p)}
              width={width}
              height={ROW}
              className={`roll-row ${isBlack(p) ? 'black' : ''} ${inScale(p, song.tonic, song.mode) ? 'in-scale' : ''}`}
            />
          ))}
          {range(0, Math.floor((measures * measure) / grid)).map((i) => {
            const t = i * grid;
            const kind = t % measure === 0 ? 'measure' : t % beat === 0 ? 'beat' : 'grid';
            return <line key={i} x1={t * pxPerTick} x2={t * pxPerTick} y1={0} y2={height} className={`roll-line ${kind}`} />;
          })}
          {range(0, measures - 1).map((m) => (
            <text key={m} x={m * measure * pxPerTick + 3} y={11} className="roll-measure-number">{m + 1}</text>
          ))}
          {notes.map((n) => (
            <rect
              key={n.id}
              x={n.start * pxPerTick}
              y={y(n.pitch) + 1}
              width={Math.max(3, n.duration * pxPerTick - 1)}
              height={ROW - 2}
              rx={3}
              className={`roll-note ${selected === n.id ? 'selected' : ''} ${inScale(n.pitch, song.tonic, song.mode) ? '' : 'out-of-scale'}`}
              onPointerDown={(e) => onNoteDown(e, n)}
              onContextMenu={(e) => { e.preventDefault(); e.stopPropagation(); onRemove(n.id); }}
            >
              <title>{`${pitchName(n.pitch)} · inicio ${n.start} · duración ${n.duration} ticks`}</title>
            </rect>
          ))}
          <line ref={playheadRef} y1={0} y2={height} className="roll-playhead" style={{ display: 'none' }} />
        </svg>
      </div>
    </div>
  );
}

function range(from: number, to: number): number[] {
  return Array.from({ length: Math.max(0, to - from + 1) }, (_, i) => from + i);
}

function isBlack(pitch: number): boolean {
  return [1, 3, 6, 8, 10].includes(pitch % 12);
}

export function isTyping(event: KeyboardEvent): boolean {
  const target = event.target as HTMLElement | null;
  return !!target && (target.tagName === 'INPUT' || target.tagName === 'SELECT' || target.tagName === 'TEXTAREA');
}
