/** Claqueta: programa clics en el reloj del AudioContext. El primero de cada compás suena más agudo. */
export class Metronome {
  private nodes: AudioScheduledSourceNode[] = [];
  private timer: number | null = null;

  constructor(private readonly ctx: AudioContext, private readonly destination: AudioNode = ctx.destination) {}

  /** Empieza a sonar en [startTime] y sigue hasta `stop()`. Programa por adelantado en ventanas cortas. */
  start(startTime: number, bpm: number, beatsPerMeasure: number) {
    const beat = 60 / bpm;
    let index = 0;
    const scheduleAhead = () => {
      const horizon = this.ctx.currentTime + 0.5;
      while (startTime + index * beat < horizon) {
        this.click(startTime + index * beat, index % beatsPerMeasure === 0);
        index++;
      }
    };
    scheduleAhead();
    this.timer = window.setInterval(scheduleAhead, 100);
  }

  stop() {
    if (this.timer !== null) window.clearInterval(this.timer);
    this.timer = null;
    this.nodes.forEach((n) => { try { n.stop(); } catch { /* ya parado */ } });
    this.nodes = [];
  }

  private click(time: number, accent: boolean) {
    const osc = this.ctx.createOscillator();
    const gain = this.ctx.createGain();
    osc.frequency.value = accent ? 1600 : 1000;
    gain.gain.setValueAtTime(0.0001, time);
    gain.gain.exponentialRampToValueAtTime(0.5, time + 0.002);
    gain.gain.exponentialRampToValueAtTime(0.0001, time + 0.06);
    osc.connect(gain).connect(this.destination);
    osc.start(time);
    osc.stop(time + 0.07);
    osc.onended = () => { this.nodes = this.nodes.filter((n) => n !== osc); };
    this.nodes.push(osc);
  }
}
