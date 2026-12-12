import { useEffect, useState } from 'react';
import type { SongView, TrackView } from '../session/index.ts';
import type { Mix } from '../audio/player.ts';
import { DEFAULT_MIX } from '../audio/player.ts';
import { INSTRUMENTS, instrument } from '../audio/instruments.ts';

interface Props {
  song: SongView;
  selected: number | null;
  mixes: Map<number, Mix>;
  busy: boolean;
  onSelect: (id: number) => void;
  onAdd: () => void;
  onRename: (id: number, name: string) => void;
  onInstrument: (id: number, program: number) => void;
  onMix: (id: number, mix: Mix) => void;
  onRecord: (id: number) => void;
  onRequantize: (id: number) => void;
  onRemove: (id: number) => void;
}

export function TrackList(props: Props) {
  const { song, selected, mixes, busy, onSelect, onAdd } = props;
  return (
    <div className="tracks">
      {song.tracks.map((t) => (
        <TrackRow
          {...props}
          key={t.id}
          track={t}
          active={t.id === selected}
          mix={mixes.get(t.id) ?? DEFAULT_MIX}
          busy={busy}
          onSelect={() => onSelect(t.id)}
        />
      ))}
      <button className="add-track" onClick={onAdd} disabled={busy}>+ Añadir pista</button>
    </div>
  );
}

function TrackRow({ track, active, mix, busy, onSelect, onRename, onInstrument, onMix, onRecord, onRequantize, onRemove }: Props & {
  track: TrackView;
  active: boolean;
  mix: Mix;
  onSelect: () => void;
}) {
  const [name, setName] = useState(track.name);
  useEffect(() => setName(track.name), [track.name]);
  const commitName = () => {
    const trimmed = name.trim();
    if (trimmed && trimmed !== track.name) onRename(track.id, trimmed);
    else setName(track.name);
  };
  const known = INSTRUMENTS.some((i) => i.program === track.program);

  return (
    <div className={`track ${active ? 'active' : ''}`} onClick={onSelect}>
      <div className="track-head">
        <input
          className="track-name"
          value={name}
          disabled={busy}
          onChange={(e) => setName(e.target.value)}
          onBlur={commitName}
          onKeyDown={(e) => e.key === 'Enter' && (e.target as HTMLInputElement).blur()}
        />
        <select value={track.program} disabled={busy} onChange={(e) => onInstrument(track.id, Number(e.target.value))}>
          {!known && <option value={track.program}>{instrument(track.program).label}</option>}
          {INSTRUMENTS.map((i) => <option key={i.program} value={i.program}>{i.label}</option>)}
        </select>
      </div>
      <div className="track-controls" onClick={(e) => e.stopPropagation()}>
        <button
          className="record"
          disabled={busy}
          onClick={() => (!track.take || confirm('Grabar otra vez sustituye la toma y sus notas. ¿Seguir?')) && onRecord(track.id)}
        >
          ● Grabar
        </button>
        <button
          disabled={busy || !track.take}
          title="Volver a sacar las notas de la toma con el tempo y la rejilla actuales"
          onClick={() => confirm('Se perderán las ediciones de esta pista. ¿Volver a cuantizar?') && onRequantize(track.id)}
        >
          ↻ Recuantizar
        </button>
        <Toggle on={mix.muted} label="M" title="Silenciar" onClick={() => onMix(track.id, { ...mix, muted: !mix.muted })} />
        <Toggle on={mix.solo} label="S" title="Solo" onClick={() => onMix(track.id, { ...mix, solo: !mix.solo })} />
        <Toggle
          on={mix.guide}
          label="Voz"
          title="Oír también la toma original de guía"
          disabled={!track.take}
          onClick={() => onMix(track.id, { ...mix, guide: !mix.guide })}
        />
        <input
          type="range"
          min={0}
          max={1}
          step={0.01}
          value={mix.volume}
          title="Volumen"
          onChange={(e) => onMix(track.id, { ...mix, volume: Number(e.target.value) })}
        />
        <button
          className="danger"
          disabled={busy}
          title="Borrar pista"
          onClick={() => confirm(`¿Borrar la pista «${track.name}»?`) && onRemove(track.id)}
        >
          ✕
        </button>
      </div>
      <div className="track-info">
        {track.take ? `${track.notes.length} notas · ${track.take.rawNotes} detectadas` : `${track.notes.length} notas · sin toma`}
      </div>
    </div>
  );
}

function Toggle({ on, label, title, disabled, onClick }: { on: boolean; label: string; title: string; disabled?: boolean; onClick: () => void }) {
  return <button className={`toggle ${on ? 'on' : ''}`} title={title} disabled={disabled} onClick={onClick}>{label}</button>;
}
