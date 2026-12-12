/**
 * Altura aproximada en directo, solo como guía mientras cantas (decisión 3 de la idea: la transcripción buena se
 * hace al terminar). Autocorrelación sencilla sobre la ventana del AnalyserNode.
 * Devuelve la altura MIDI con decimales (60.3 = Do4 un poco alto) o null si no hay voz clara.
 */
export function detectPitch(analyser: AnalyserNode, sampleRate: number, buffer: Float32Array<ArrayBuffer>): number | null {
  analyser.getFloatTimeDomainData(buffer);
  let rms = 0;
  for (const v of buffer) rms += v * v;
  rms = Math.sqrt(rms / buffer.length);
  if (rms < 0.01) return null;

  const minLag = Math.floor(sampleRate / 1000); // hasta 1000 Hz
  const maxLag = Math.floor(sampleRate / 70); // desde 70 Hz
  let bestLag = -1;
  let best = 0;
  for (let lag = minLag; lag <= maxLag && lag < buffer.length / 2; lag++) {
    let sum = 0;
    for (let i = 0; i < buffer.length - lag; i++) sum += buffer[i] * buffer[i + lag];
    if (sum > best) { best = sum; bestLag = lag; }
  }
  if (bestLag < 0) return null;
  let energy = 0;
  for (let i = 0; i < buffer.length - bestLag; i++) energy += buffer[i] * buffer[i];
  if (energy === 0 || best / energy < 0.6) return null;

  const frequency = sampleRate / bestLag;
  return 69 + 12 * Math.log2(frequency / 440);
}
