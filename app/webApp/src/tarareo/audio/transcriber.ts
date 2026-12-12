import type { RawNoteInput } from '../session/SongSession.ts';

/**
 * Pasa una toma por Basic Pitch (decisión 6 de la idea). El modelo y TensorFlow.js se cargan la primera vez que se
 * usa, en un import dinámico para no engordar la carga de la página. El modelo lo sirve Vite en `basic-pitch/`.
 */

const SAMPLE_RATE = 22050;

let model: Promise<import('@spotify/basic-pitch').BasicPitch> | null = null;

function basicPitch() {
  model ??= import('@spotify/basic-pitch').then(
    ({ BasicPitch }) => new BasicPitch(`${import.meta.env.BASE_URL}basic-pitch/model.json`),
  );
  return model;
}

export async function transcribe(audio: AudioBuffer, onProgress: (percent: number) => void): Promise<RawNoteInput[]> {
  const [{ outputToNotesPoly, addPitchBendsToNoteEvents, noteFramesToTime }, bp] = await Promise.all([
    import('@spotify/basic-pitch'),
    basicPitch(),
  ]);
  const input = await resample(audio);
  const frames: number[][] = [];
  const onsets: number[][] = [];
  const contours: number[][] = [];
  await bp.evaluateModel(
    input,
    (f, o, c) => { frames.push(...f); onsets.push(...o); contours.push(...c); },
    onProgress,
  );
  // Umbrales de la demo de Spotify; minNoteLen en frames (~11.6 ms cada uno).
  const notes = noteFramesToTime(addPitchBendsToNoteEvents(contours, outputToNotesPoly(frames, onsets, 0.5, 0.3, 11)));
  return notes
    .filter((n) => n.durationSeconds > 0)
    .map((n) => ({
      pitch: n.pitchMidi,
      startSeconds: Math.max(0, n.startTimeSeconds),
      durationSeconds: n.durationSeconds,
      amplitude: Math.max(0, Math.min(1, n.amplitude)),
    }));
}

/** Basic Pitch espera audio mono a 22050 Hz. */
async function resample(audio: AudioBuffer): Promise<AudioBuffer> {
  const length = Math.max(1, Math.ceil(audio.duration * SAMPLE_RATE));
  const offline = new OfflineAudioContext(1, length, SAMPLE_RATE);
  const source = offline.createBufferSource();
  source.buffer = audio;
  source.connect(offline.destination);
  source.start();
  return offline.startRendering();
}
