import type { Mode } from './session/index.ts';

const SCALES: Record<Mode, number[]> = {
  Major: [0, 2, 4, 5, 7, 9, 11],
  Minor: [0, 2, 3, 5, 7, 8, 10],
};

/** Si [pitch] está en la escala de la tonalidad. Solo para pintar (filas resaltadas, notas fuera de escala). */
export function inScale(pitch: number, tonic: number, mode: Mode): boolean {
  return SCALES[mode].includes((((pitch - tonic) % 12) + 12) % 12);
}
