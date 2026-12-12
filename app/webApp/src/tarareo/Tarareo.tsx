import './Tarareo.css';

import { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import { createSongSession } from './session/index.ts';
import type { SongSession, SongView } from './session/index.ts';
import { audioContext, estimatedLatency } from './audio/context.ts';
import { Metronome } from './audio/metronome.ts';
import { openMicrophone, Recording } from './audio/recorder.ts';
import { detectPitch } from './audio/livePitch.ts';
import { transcribe } from './audio/transcriber.ts';
import { toWav } from './audio/wav.ts';
import { Player } from './audio/player.ts';
import type { Mix } from './audio/player.ts';
import { INSTRUMENTS } from './audio/instruments.ts';
import { loadAudio, loadSong, pruneAudio, saveAudio, saveSong } from './storage/db.ts';
import { download, svgToBlob, toMidi } from './export/exporters.ts';
import { SongBar } from './components/SongBar.tsx';
import { TrackList } from './components/TrackList.tsx';
import { PianoRoll, isTyping } from './components/PianoRoll.tsx';
import { Staff } from './components/Staff.tsx';
import { RecordPanel } from './components/RecordPanel.tsx';
import type { RecordPhase } from './components/RecordPanel.tsx';

/** Compensación extra del retraso de grabación, en ms, que ajusta el usuario. Es del dispositivo: va a localStorage. */
const LATENCY_KEY = 'tarareo.latencyMs';

/**
 * Página de tarareo a partitura. Solo habla con la `SongSession` (órdenes → `SongView`); el audio, IndexedDB y el
 * dibujo son cosa suya. Ver `ideas/tarareo-a-partitura.md` y `music/DESIGN.md`.
 */
export function Tarareo() {
  const [session, setSession] = useState<SongSession | null>(null);

  useEffect(() => {
    // Si IndexedDB no contesta (navegación privada, navegador sin soporte), se empieza de cero en vez de esperar.
    const timeout = new Promise<never>((_, reject) => setTimeout(() => reject(new Error('IndexedDB no responde')), 3000));
    Promise.race([loadSong(), timeout])
      .then((saved) => {
        const s = createSongSession(saved);
        const used = new Set(s.view().tracks.flatMap((t) => (t.take ? [t.take.audioId] : [])));
        pruneAudio(used).catch((e) => console.error('No se pudo limpiar el audio', e));
        return s;
      })
      .catch((e) => {
        console.error('No se pudo cargar la canción guardada; empiezo una nueva sin guardar', e);
        return createSongSession();
      })
      .then(setSession);
  }, []);

  if (!session) return <div className="tarareo loading">Cargando…</div>;
  return <Studio session={session} />;
}

function Studio({ session }: { session: SongSession }) {
  const [view, setView] = useState(() => session.view());
  const [selected, setSelected] = useState<number | null>(() => session.view().tracks[0]?.id ?? null);
  const [mixes, setMixes] = useState<Map<number, Mix>>(new Map());
  const [phase, setPhase] = useState<RecordPhase>({ kind: 'idle' });
  const [playing, setPlaying] = useState(false);
  const [countdown, setCountdown] = useState(0);
  const [livePitch, setLivePitch] = useState<number | null>(null);
  const [message, setMessage] = useState<string | null>(null);
  const [latencyMs, setLatencyMs] = useState(() => Number(localStorage.getItem(LATENCY_KEY) ?? 0));
  const staffSvg = useRef<SVGSVGElement | null>(null);

  const player = useRef<Player | null>(null);
  const guides = useRef(new Map<string, AudioBuffer>());
  const stream = useRef<MediaStream | null>(null);
  const active = useRef<{ recording: Recording; metronome: Metronome; downbeat: number; trackId: number; ctx: AudioContext } | null>(null);
  const stopTimer = useRef<number | null>(null);

  const busy = phase.kind !== 'idle';
  const track = view.tracks.find((t) => t.id === selected) ?? null;

  /** Ejecuta una orden de la sesión, pinta el resultado y lo guarda. Devuelve la vista nueva, o null si falló. */
  const run = useCallback((command: (s: SongSession) => SongView): SongView | null => {
    try {
      const next = command(session);
      setView(next);
      saveSong(session.save()).catch((e) => console.error('No se pudo guardar', e));
      return next;
    } catch (e) {
      setMessage(e instanceof Error ? e.message : String(e));
      return null;
    }
  }, [session]);

  const loadGuide = useCallback(async (audioId: string) => {
    const cached = guides.current.get(audioId);
    if (cached) return cached;
    const blob = await loadAudio(audioId);
    if (!blob) return null;
    const ctx = await audioContext();
    const buffer = await ctx.decodeAudioData(await blob.arrayBuffer());
    guides.current.set(audioId, buffer);
    return buffer;
  }, []);

  const getPlayer = useCallback(async () => {
    if (!player.current) player.current = new Player(await audioContext(), loadGuide);
    return player.current;
  }, [loadGuide]);

  // Mantener los canales del reproductor al día (y precargar los instrumentos) cuando cambian las pistas.
  useEffect(() => {
    if (player.current) player.current.sync(view);
  }, [view]);

  useEffect(() => {
    if (selected === null || !view.tracks.some((t) => t.id === selected)) setSelected(view.tracks[0]?.id ?? null);
  }, [view, selected]);

  const position = useCallback(() => (player.current?.isPlaying ? player.current.position() : null), []);

  const stopPlayback = useCallback(() => {
    player.current?.stop();
    if (stopTimer.current !== null) window.clearTimeout(stopTimer.current);
    stopTimer.current = null;
    setPlaying(false);
  }, []);

  const togglePlay = useCallback(async () => {
    if (playing) { stopPlayback(); return; }
    const p = await getPlayer();
    p.sync(view);
    const ctx = await audioContext();
    const start = ctx.currentTime + 0.15;
    setPlaying(true);
    const end = await p.play(view, mixes, 0, start);
    stopTimer.current = window.setTimeout(stopPlayback, Math.max(0, end - ctx.currentTime) * 1000 + 300);
  }, [playing, stopPlayback, getPlayer, view, mixes]);

  // Grabar: cuenta atrás de un compás con claqueta, y se graba sobre las otras pistas sonando.
  const startRecording = useCallback(async (trackId: number) => {
    stopPlayback();
    setMessage(null);
    try {
      const ctx = await audioContext();
      stream.current ??= await openMicrophone();
      const recording = await Recording.start(ctx, stream.current);
      const beatSeconds = (60 / view.tempo) * (4 / view.beatUnit);
      const countInStart = ctx.currentTime + 0.2;
      const downbeat = countInStart + view.beats * beatSeconds;
      const metronome = new Metronome(ctx);
      metronome.start(countInStart, view.tempo * (view.beatUnit / 4), view.beats);
      active.current = { recording, metronome, downbeat, trackId, ctx };
      const name = view.tracks.find((t) => t.id === trackId)?.name ?? '';
      setPhase({ kind: 'countIn', trackName: name });
      const p = await getPlayer();
      p.sync(view);
      await p.play(view, mixes, 0, downbeat, trackId);
    } catch (e) {
      active.current?.metronome.stop();
      active.current = null;
      setPhase({ kind: 'idle' });
      setMessage(`No se pudo grabar: ${e instanceof Error ? e.message : e}. ¿Has dado permiso al micrófono?`);
    }
  }, [stopPlayback, view, mixes, getPlayer]);

  // Cuenta atrás y afinador en directo.
  useEffect(() => {
    if (phase.kind !== 'countIn' && phase.kind !== 'recording') return;
    const current = active.current;
    if (!current) return;
    const buffer = new Float32Array(current.recording.analyser.fftSize);
    const beatSeconds = (60 / view.tempo) * (4 / view.beatUnit);
    let frame = 0;
    const tick = () => {
      const left = current.downbeat - current.ctx.currentTime;
      if (left > 0) setCountdown(Math.ceil(left / beatSeconds));
      else if (phase.kind === 'countIn') setPhase({ kind: 'recording', trackName: phase.trackName });
      setLivePitch(detectPitch(current.recording.analyser, current.ctx.sampleRate, buffer));
      frame = requestAnimationFrame(tick);
    };
    frame = requestAnimationFrame(tick);
    return () => cancelAnimationFrame(frame);
  }, [phase, view.tempo, view.beatUnit]);

  const stopRecording = useCallback(async () => {
    const current = active.current;
    if (!current) return;
    active.current = null;
    current.metronome.stop();
    player.current?.stop();
    const audio = current.recording.stop(current.downbeat);
    setLivePitch(null);
    if (current.ctx.currentTime < current.downbeat + 0.3) {
      setPhase({ kind: 'idle' });
      setMessage('Grabación cancelada antes de empezar.');
      return;
    }
    setPhase({ kind: 'transcribing', percent: 0 });
    try {
      const transcription = await transcribe(audio, (percent) => setPhase({ kind: 'transcribing', percent }));
      const audioId = crypto.randomUUID();
      await saveAudio(audioId, toWav(audio));
      guides.current.set(audioId, audio);
      const latencySeconds = Math.max(0, estimatedLatency(current.ctx, stream.current!) + latencyMs / 1000);
      run((s) => s.record(current.trackId, { audioId, transcription, latencySeconds }));
      if (transcription.length === 0) setMessage('No se ha detectado ninguna nota. Prueba más cerca del micro o más fuerte.');
    } catch (e) {
      setMessage(`No se pudo transcribir: ${e instanceof Error ? e.message : e}`);
    } finally {
      setPhase({ kind: 'idle' });
    }
  }, [run, latencyMs]);

  // Atajos: espacio reproduce/para, ⌘Z deshace, ⇧⌘Z rehace.
  useEffect(() => {
    const onKey = (event: KeyboardEvent) => {
      if (isTyping(event)) return;
      if (event.key === ' ') {
        event.preventDefault();
        if (phase.kind === 'countIn' || phase.kind === 'recording') stopRecording();
        else if (!busy) togglePlay();
      } else if ((event.metaKey || event.ctrlKey) && event.key.toLowerCase() === 'z' && !busy) {
        event.preventDefault();
        if (event.shiftKey) { if (view.canRedo) run((s) => s.redo()); }
        else if (view.canUndo) run((s) => s.undo());
      }
    };
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, [phase, busy, togglePlay, stopRecording, run, view.canUndo, view.canRedo]);

  const score = useMemo(() => (track ? session.score(track.id) : null), [session, track]);
  const onStaffSvg = useCallback((svg: SVGSVGElement | null) => { staffSvg.current = svg; }, []);

  const addTrack = () => {
    const used = new Set(view.tracks.map((t) => t.program));
    const program = INSTRUMENTS.find((i) => !used.has(i.program))?.program ?? 0;
    const next = run((s) => s.addTrack(`Pista ${view.tracks.length + 1}`, program));
    if (next) setSelected(next.tracks[next.tracks.length - 1].id);
  };

  return (
    <div className="tarareo">
      <header className="tarareo-header">
        <div>
          <h1>Tarareo</h1>
          <p>Canta o tararea con la claqueta y te saco las notas. Cada pista, un instrumento.</p>
        </div>
        <div className="exports">
          <button disabled={busy || view.tracks.length === 0} onClick={() => download(toMidi(view), 'tarareo.mid')}>Exportar MIDI</button>
          <button
            disabled={busy || !track}
            onClick={() => staffSvg.current && download(svgToBlob(staffSvg.current), `${track?.name ?? 'pentagrama'}.svg`)}
          >
            Pentagrama (SVG)
          </button>
          <button disabled title="Pendiente: lo generará music.notation (decisión 16)">MusicXML</button>
        </div>
      </header>

      <SongBar
        song={view}
        busy={busy}
        playing={playing}
        onPlay={togglePlay}
        onUndo={() => run((s) => s.undo())}
        onRedo={() => run((s) => s.redo())}
        onTempo={(bpm) => run((s) => s.setTempo(bpm))}
        onMeter={(b, u) => run((s) => s.setTimeSignature(b, u))}
        onKey={(tonic, mode) => run((s) => s.setKey(tonic, mode))}
        onCleanup={(grid, snap) => run((s) => s.setCleanup(grid, snap))}
      />

      {message && (
        <div className="message" onClick={() => setMessage(null)}>{message} <span>✕</span></div>
      )}

      <main className="tarareo-main">
        <aside>
          <TrackList
            song={view}
            selected={selected}
            mixes={mixes}
            busy={busy}
            onSelect={setSelected}
            onAdd={addTrack}
            onRename={(id, name) => run((s) => s.renameTrack(id, name))}
            onInstrument={(id, program) => run((s) => s.changeInstrument(id, program))}
            onMix={(id, mix) => setMixes(new Map(mixes).set(id, mix))}
            onRecord={startRecording}
            onRequantize={(id) => run((s) => s.requantize(id))}
            onRemove={(id) => { run((s) => s.removeTrack(id)); setMixes((m) => { const n = new Map(m); n.delete(id); return n; }); }}
          />
          <label className="latency" title="Si las notas salen sistemáticamente tarde o pronto, ajusta esto y recuantiza">
            Compensación de retraso
            <input
              type="number"
              step={5}
              value={latencyMs}
              onChange={(e) => { const v = Number(e.target.value); setLatencyMs(v); localStorage.setItem(LATENCY_KEY, String(v)); }}
            />
            ms
          </label>
          <p className="tip">Usa auriculares: si la claqueta se cuela en el micro, salen notas de más.</p>
        </aside>

        <section className="editor">
          {track ? (
            <>
              <PianoRoll
                song={view}
                track={track}
                position={position}
                onAdd={(pitch, start, duration) => run((s) => s.addNote(track.id, pitch, start, duration))}
                onMove={(noteId, start, pitch) => run((s) => s.moveNote(track.id, noteId, start, pitch))}
                onResize={(noteId, duration) => run((s) => s.resizeNote(track.id, noteId, duration))}
                onRemove={(noteId) => run((s) => s.removeNote(track.id, noteId))}
                onPreview={(pitch) => { getPlayer().then((p) => p.preview(track, pitch)); }}
              />
              {score && <Staff score={score} onSvg={onStaffSvg} />}
            </>
          ) : (
            <div className="empty">
              <p>Todavía no hay pistas.</p>
              <button onClick={addTrack}>+ Añadir la primera pista</button>
            </div>
          )}
        </section>
      </main>

      <RecordPanel phase={phase} countdown={countdown} pitch={livePitch} onStop={stopRecording} />
    </div>
  );
}
