import { pitchName } from '../audio/instruments.ts';

export type RecordPhase =
  | { kind: 'idle' }
  | { kind: 'countIn'; trackName: string }
  | { kind: 'recording'; trackName: string }
  | { kind: 'transcribing'; percent: number };

interface Props {
  phase: RecordPhase;
  /** Pulsos que faltan para empezar, durante la cuenta atrás. */
  countdown: number;
  /** Altura en directo con decimales, o null. */
  pitch: number | null;
  onStop: () => void;
}

/** La capa que se ve mientras se graba: cuenta atrás, afinación en directo y progreso de la transcripción. */
export function RecordPanel({ phase, countdown, pitch, onStop }: Props) {
  if (phase.kind === 'idle') return null;
  if (phase.kind === 'transcribing') {
    return (
      <div className="record-panel">
        <p>Sacando las notas…</p>
        <progress max={1} value={phase.percent} />
      </div>
    );
  }
  const nearest = pitch === null ? null : Math.round(pitch);
  const cents = pitch === null ? 0 : Math.round((pitch - nearest!) * 100);
  return (
    <div className="record-panel">
      <p className="record-title">
        {phase.kind === 'countIn' ? `Preparado… ${countdown}` : <><span className="rec-dot" /> Grabando «{phase.trackName}»</>}
      </p>
      <div className="tuner">
        <span className="tuner-note">{nearest === null ? '—' : pitchName(nearest)}</span>
        <div className="tuner-bar">
          <div className="tuner-center" />
          {nearest !== null && <div className="tuner-needle" style={{ left: `${50 + cents}%` }} />}
        </div>
      </div>
      <button className="record stop" onClick={onStop}>■ Parar</button>
    </div>
  );
}
