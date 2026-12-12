import { useEffect, useState } from 'react';
import type { Mode, SongView } from '../session/index.ts';
import { TICKS_PER_QUARTER } from '../session/index.ts';
import { pitchClassName } from '../audio/instruments.ts';

const Q = TICKS_PER_QUARTER;
const GRIDS: { label: string; ticks: number | null }[] = [
  { label: 'Sin cuantizar', ticks: null },
  { label: 'Negra', ticks: Q },
  { label: 'Corchea', ticks: Q / 2 },
  { label: 'Tresillo de corchea', ticks: Q / 3 },
  { label: 'Semicorchea', ticks: Q / 4 },
  { label: 'Tresillo de semicorchea', ticks: Q / 6 },
];
const METERS: [number, number][] = [[2, 4], [3, 4], [4, 4], [5, 4], [6, 8], [12, 8]];

interface Props {
  song: SongView;
  busy: boolean;
  playing: boolean;
  onTempo: (bpm: number) => void;
  onMeter: (beats: number, unit: number) => void;
  onKey: (tonic: number, mode: Mode) => void;
  onCleanup: (grid: number | null, snap: boolean) => void;
  onUndo: () => void;
  onRedo: () => void;
  onPlay: () => void;
}

/** Ajustes de la canción y transporte. Los cambios de tempo se mandan al soltar el campo: un paso de deshacer. */
export function SongBar({ song, busy, playing, onTempo, onMeter, onKey, onCleanup, onUndo, onRedo, onPlay }: Props) {
  const [tempo, setTempo] = useState(String(song.tempo));
  useEffect(() => setTempo(String(song.tempo)), [song.tempo]);

  const commitTempo = () => {
    const bpm = Math.round(Number(tempo));
    if (Number.isFinite(bpm) && bpm >= 20 && bpm <= 300 && bpm !== song.tempo) onTempo(bpm);
    else setTempo(String(song.tempo));
  };

  return (
    <div className="songbar">
      <button className="play" onClick={onPlay} disabled={busy} title="Espacio">
        {playing ? '■ Parar' : '▶ Reproducir'}
      </button>
      <div className="songbar-group">
        <button onClick={onUndo} disabled={!song.canUndo || busy} title="⌘Z">↶</button>
        <button onClick={onRedo} disabled={!song.canRedo || busy} title="⇧⌘Z">↷</button>
      </div>
      <label>
        Tempo
        <input
          type="number"
          min={20}
          max={300}
          value={tempo}
          disabled={busy}
          onChange={(e) => setTempo(e.target.value)}
          onBlur={commitTempo}
          onKeyDown={(e) => e.key === 'Enter' && (e.target as HTMLInputElement).blur()}
        />
        bpm
      </label>
      <label>
        Compás
        <select
          value={`${song.beats}/${song.beatUnit}`}
          disabled={busy}
          onChange={(e) => { const [b, u] = e.target.value.split('/').map(Number); onMeter(b, u); }}
        >
          {METERS.map(([b, u]) => <option key={`${b}/${u}`}>{`${b}/${u}`}</option>)}
        </select>
      </label>
      <label>
        Tonalidad
        <select value={song.tonic} disabled={busy} onChange={(e) => onKey(Number(e.target.value), song.mode)}>
          {Array.from({ length: 12 }, (_, pc) => <option key={pc} value={pc}>{pitchClassName(pc, [1, 3, 8, 10].includes(pc))}</option>)}
        </select>
        <select value={song.mode} disabled={busy} onChange={(e) => onKey(song.tonic, e.target.value as Mode)}>
          <option value="Major">mayor</option>
          <option value="Minor">menor</option>
        </select>
      </label>
      <label>
        Rejilla
        <select
          value={song.grid ?? ''}
          disabled={busy}
          onChange={(e) => onCleanup(e.target.value === '' ? null : Number(e.target.value), song.snapToKey)}
        >
          {GRIDS.map((g) => <option key={g.label} value={g.ticks ?? ''}>{g.label}</option>)}
        </select>
      </label>
      <label title="Al transcribir, mover las notas fuera de la escala a la nota de la escala más cercana">
        <input type="checkbox" checked={song.snapToKey} disabled={busy} onChange={(e) => onCleanup(song.grid, e.target.checked)} />
        Ajustar a la tonalidad
      </label>
    </div>
  );
}
