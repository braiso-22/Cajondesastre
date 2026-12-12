/**
 * Graba el micro en PCM con un AudioWorklet. A diferencia de MediaRecorder, sabemos en qué instante del reloj del
 * AudioContext cae cada muestra, así que podemos recortar el audio justo en el primer pulso tras la cuenta atrás.
 */

const WORKLET = `
class Capture extends AudioWorkletProcessor {
  constructor() { super(); this.started = false; }
  process(inputs) {
    const channel = inputs[0] && inputs[0][0];
    if (channel) {
      if (!this.started) { this.port.postMessage({ startTime: currentTime }); this.started = true; }
      this.port.postMessage(channel.slice(0));
    }
    return true;
  }
}
registerProcessor('tarareo-capture', Capture);
`;

const loaded = new WeakSet<BaseAudioContext>();

export async function openMicrophone(): Promise<MediaStream> {
  return navigator.mediaDevices.getUserMedia({
    audio: { echoCancellation: true, noiseSuppression: false, autoGainControl: false, channelCount: 1 },
  });
}

export class Recording {
  private chunks: Float32Array[] = [];
  private firstSampleTime: number | null = null;
  private readonly node: AudioWorkletNode;
  private readonly source: MediaStreamAudioSourceNode;
  /** Para el medidor de altura en directo. */
  readonly analyser: AnalyserNode;

  private constructor(private readonly ctx: AudioContext, stream: MediaStream) {
    this.source = ctx.createMediaStreamSource(stream);
    this.node = new AudioWorkletNode(ctx, 'tarareo-capture');
    this.analyser = ctx.createAnalyser();
    this.analyser.fftSize = 2048;
    this.node.port.onmessage = (event) => {
      if (event.data instanceof Float32Array) this.chunks.push(event.data);
      else if (this.firstSampleTime === null) this.firstSampleTime = event.data.startTime;
    };
    this.source.connect(this.node);
    this.source.connect(this.analyser);
    // El worklet tiene que estar conectado para que el navegador lo procese; no se oye porque no escribe salida.
    this.node.connect(ctx.destination);
  }

  static async start(ctx: AudioContext, stream: MediaStream): Promise<Recording> {
    if (!loaded.has(ctx)) {
      const url = URL.createObjectURL(new Blob([WORKLET], { type: 'application/javascript' }));
      await ctx.audioWorklet.addModule(url);
      URL.revokeObjectURL(url);
      loaded.add(ctx);
    }
    return new Recording(ctx, stream);
  }

  /** Para y devuelve el audio desde [fromTime] (reloj del contexto) en adelante. */
  stop(fromTime: number): AudioBuffer {
    this.source.disconnect();
    this.node.disconnect();
    this.node.port.onmessage = null;
    const total = this.chunks.reduce((sum, c) => sum + c.length, 0);
    const all = new Float32Array(total);
    let offset = 0;
    for (const chunk of this.chunks) { all.set(chunk, offset); offset += chunk.length; }
    const skip = Math.max(0, Math.round(((fromTime - (this.firstSampleTime ?? fromTime)) * this.ctx.sampleRate)));
    const samples = all.subarray(Math.min(skip, all.length));
    const buffer = this.ctx.createBuffer(1, Math.max(1, samples.length), this.ctx.sampleRate);
    buffer.copyToChannel(samples, 0);
    return buffer;
  }
}
