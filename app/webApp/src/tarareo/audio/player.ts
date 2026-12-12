import { Soundfont } from 'smplr';
import type { SongView, TrackView } from '../session/SongSession.ts';
import { TICKS_PER_QUARTER } from '../session/SongSession.ts';
import { instrument } from './instruments.ts';

/** Volumen, mute, solo y voz de guía de una pista. No son dominio (decisión 14): viven en la UI. */
export interface Mix {
  volume: number;
  muted: boolean;
  solo: boolean;
  guide: boolean;
}

export const DEFAULT_MIX: Mix = { volume: 0.8, muted: false, solo: false, guide: false };

type Instrument = ReturnType<typeof Soundfont>;

/** El canal de una pista: su instrumento cargado y su volumen. smplr fija la salida al crear el instrumento. */
interface Channel {
  program: number;
  gain: GainNode;
  instrument: Promise<Instrument>;
}

export function ticksToSeconds(ticks: number, tempo: number): number {
  return (ticks / TICKS_PER_QUARTER) * (60 / tempo);
}

export function secondsToTicks(seconds: number, tempo: number): number {
  return (seconds * tempo / 60) * TICKS_PER_QUARTER;
}

/** Reproduce las pistas con sus soundfonts sobre el reloj del AudioContext. */
export class Player {
  private channels = new Map<number, Channel>();
  private guides: AudioBufferSourceNode[] = [];
  private scheduled = false;
  private startedAt = 0;
  private fromTicks = 0;
  private tempo = 100;

  constructor(private readonly ctx: AudioContext, private readonly loadGuide: (audioId: string) => Promise<AudioBuffer | null>) {}

  get isPlaying(): boolean { return this.scheduled; }

  /** La posición actual en ticks, para el cursor. */
  position(): number {
    return this.fromTicks + secondsToTicks(Math.max(0, this.ctx.currentTime - this.startedAt), this.tempo);
  }

  /** Crea los canales que faltan (y carga sus instrumentos) y quita los de pistas borradas. */
  sync(song: SongView) {
    const ids = new Set(song.tracks.map((t) => t.id));
    for (const [id, channel] of this.channels) {
      if (!ids.has(id)) { channel.gain.disconnect(); this.channels.delete(id); }
    }
    song.tracks.forEach((t) => this.channel(t));
  }

  /** Empieza en [startTime] (reloj del contexto) desde [fromTicks], sin la pista [except]. Devuelve cuándo acaba. */
  async play(song: SongView, mixes: Map<number, Mix>, fromTicks: number, startTime: number, except?: number): Promise<number> {
    this.stop();
    this.tempo = song.tempo;
    this.fromTicks = fromTicks;
    this.startedAt = startTime;
    this.scheduled = true;
    const anySolo = [...mixes.values()].some((m) => m.solo);
    let end = startTime;
    for (const track of song.tracks) {
      if (track.id === except) continue;
      const mix = mixes.get(track.id) ?? DEFAULT_MIX;
      if (mix.muted || (anySolo && !mix.solo)) continue;
      const channel = this.channel(track);
      channel.gain.gain.value = mix.volume;
      end = Math.max(end, await this.scheduleNotes(track, channel, song.tempo, fromTicks, startTime));
      if (mix.guide && track.take) end = Math.max(end, await this.scheduleGuide(track, channel, song.tempo, fromTicks, startTime));
    }
    return end;
  }

  stop() {
    this.scheduled = false;
    this.channels.forEach((c) => c.instrument.then((i) => i.stop()));
    this.guides.forEach((g) => { try { g.stop(); } catch { /* ya parada */ } });
    this.guides = [];
  }

  /** Suena una nota suelta, al tocar el piano roll. */
  async preview(track: TrackView, pitch: number) {
    const channel = this.channel(track);
    (await channel.instrument).start({ note: pitch, duration: 0.3, velocity: 90 });
  }

  private async scheduleNotes(track: TrackView, channel: Channel, tempo: number, fromTicks: number, startTime: number) {
    const inst = await channel.instrument;
    let end = startTime;
    for (const note of track.notes) {
      const noteEnd = note.start + note.duration;
      if (noteEnd <= fromTicks) continue;
      const begin = Math.max(note.start, fromTicks);
      const time = startTime + ticksToSeconds(begin - fromTicks, tempo);
      const duration = ticksToSeconds(noteEnd - begin, tempo);
      inst.start({ note: note.pitch, time, duration, velocity: 100 });
      end = Math.max(end, time + duration);
    }
    return end;
  }

  private async scheduleGuide(track: TrackView, channel: Channel, tempo: number, fromTicks: number, startTime: number) {
    const buffer = await this.loadGuide(track.take!.audioId);
    if (!buffer) return startTime;
    // El audio empieza en el primer pulso, pero la voz llega [latency] tarde: se adelanta para que cuadre.
    const offset = ticksToSeconds(fromTicks, tempo) + track.take!.latencySeconds;
    if (offset >= buffer.duration) return startTime;
    const source = this.ctx.createBufferSource();
    source.buffer = buffer;
    source.connect(channel.gain);
    source.start(startTime, offset);
    this.guides.push(source);
    return startTime + buffer.duration - offset;
  }

  private channel(track: TrackView): Channel {
    const existing = this.channels.get(track.id);
    if (existing && existing.program === track.program) return existing;
    const gain = existing?.gain ?? this.ctx.createGain();
    if (!existing) gain.connect(this.ctx.destination);
    const inst = Soundfont(this.ctx, { instrument: instrument(track.program).soundfont, destination: gain });
    const channel = { program: track.program, gain, instrument: inst.ready.then(() => inst) };
    this.channels.set(track.id, channel);
    return channel;
  }
}
