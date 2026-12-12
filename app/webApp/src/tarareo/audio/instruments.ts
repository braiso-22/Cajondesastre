/**
 * La lista corta de instrumentos que ofrece la UI (decisión 13: el dominio acepta cualquier programa GM).
 * `soundfont` es el nombre en los soundfonts de gleitz que carga smplr.
 */
export interface Instrument {
  program: number;
  label: string;
  soundfont: string;
}

export const INSTRUMENTS: Instrument[] = [
  { program: 0, label: 'Piano', soundfont: 'acoustic_grand_piano' },
  { program: 4, label: 'Piano eléctrico', soundfont: 'electric_piano_1' },
  { program: 24, label: 'Guitarra', soundfont: 'acoustic_guitar_nylon' },
  { program: 33, label: 'Bajo', soundfont: 'electric_bass_finger' },
  { program: 48, label: 'Cuerdas', soundfont: 'string_ensemble_1' },
  { program: 52, label: 'Coro', soundfont: 'choir_aahs' },
  { program: 56, label: 'Trompeta', soundfont: 'trumpet' },
  { program: 65, label: 'Saxo', soundfont: 'alto_sax' },
  { program: 73, label: 'Flauta', soundfont: 'flute' },
  { program: 80, label: 'Sintetizador', soundfont: 'lead_1_square' },
];

export function instrument(program: number): Instrument {
  return INSTRUMENTS.find((i) => i.program === program) ?? { program, label: `GM ${program}`, soundfont: 'acoustic_grand_piano' };
}

const NOTE_NAMES = ['Do', 'Do#', 'Re', 'Re#', 'Mi', 'Fa', 'Fa#', 'Sol', 'Sol#', 'La', 'La#', 'Si'];
const NOTE_NAMES_FLAT = ['Do', 'Reb', 'Re', 'Mib', 'Mi', 'Fa', 'Solb', 'Sol', 'Lab', 'La', 'Sib', 'Si'];

export function pitchClassName(pc: number, flats = false): string {
  return (flats ? NOTE_NAMES_FLAT : NOTE_NAMES)[((pc % 12) + 12) % 12];
}

export function pitchName(midi: number): string {
  return `${pitchClassName(midi % 12)}${Math.floor(midi / 12) - 1}`;
}
