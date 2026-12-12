import { Midi } from '@tonejs/midi';
import type { SongView } from '../session/SongSession.ts';
import { TICKS_PER_QUARTER } from '../session/SongSession.ts';
import { instrument } from '../audio/instruments.ts';

/** MIDI multipista: una pista por pista, con su programa GM. Los ticks del dominio van tal cual (480 por negra). */
export function toMidi(song: SongView): Blob {
  const midi = new Midi();
  midi.header.setTempo(song.tempo);
  midi.header.timeSignatures.push({ ticks: 0, timeSignature: [song.beats, song.beatUnit] });
  // @tonejs/midi usa 480 por negra por defecto; lo comprobamos por si cambia.
  if (midi.header.ppq !== TICKS_PER_QUARTER) throw new Error(`Unexpected PPQ ${midi.header.ppq}`);
  midi.header.update();
  song.tracks.forEach((t, channel) => {
    const track = midi.addTrack();
    track.name = t.name;
    track.channel = channel >= 9 ? channel + 1 : channel; // el canal 10 (9) es percusión en GM
    track.instrument.number = t.program;
    t.notes.forEach((n) => track.addNote({ midi: n.pitch, ticks: n.start, durationTicks: n.duration, velocity: 0.8 }));
  });
  return new Blob([new Uint8Array(midi.toArray())], { type: 'audio/midi' });
}

/** El SVG del pentagrama tal como está pintado, como imagen independiente. */
export function svgToBlob(svg: SVGSVGElement): Blob {
  const copy = svg.cloneNode(true) as SVGSVGElement;
  copy.setAttribute('xmlns', 'http://www.w3.org/2000/svg');
  copy.style.background = 'white';
  return new Blob([new XMLSerializer().serializeToString(copy)], { type: 'image/svg+xml' });
}

export function download(blob: Blob, filename: string) {
  const url = URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url;
  a.download = filename;
  a.click();
  setTimeout(() => URL.revokeObjectURL(url), 1000);
}

export function instrumentLabel(program: number): string {
  return instrument(program).label;
}
