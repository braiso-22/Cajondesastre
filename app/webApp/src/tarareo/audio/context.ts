let shared: AudioContext | null = null;

/** Un único AudioContext para toda la página: grabar, metrónomo y reproducción comparten reloj. */
export async function audioContext(): Promise<AudioContext> {
  if (!shared) shared = new AudioContext({ latencyHint: 'interactive' });
  if (shared.state === 'suspended') await shared.resume();
  return shared;
}

/** Retraso estimado de la grabación respecto al reloj del contexto: lo que tarda en sonar la claqueta más lo que tarda en entrar el micro. */
export function estimatedLatency(ctx: AudioContext, stream: MediaStream): number {
  const settings = stream.getAudioTracks()[0]?.getSettings() as MediaTrackSettings & { latency?: number };
  const input = typeof settings?.latency === 'number' ? settings.latency : 0.01;
  return (ctx.baseLatency || 0) + (ctx.outputLatency || 0) + input;
}
