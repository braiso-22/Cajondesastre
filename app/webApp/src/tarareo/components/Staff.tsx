import { useEffect, useRef, useState } from 'react';
import { Accidental, Beam, Dot, Formatter, Renderer, Stave, StaveNote, StaveTie, Voice } from 'vexflow/bravura';
import type { ScoreView } from '../session/index.ts';

/**
 * Pinta la partitura de una pista con VexFlow. Solo se ve, no se edita (decisión 5 de la idea): los compases,
 * figuras, ligaduras y alteraciones ya vienen calculados en el `ScoreView`.
 */

const LINE_HEIGHT = 120;
const HEAD_WIDTH = 80;
const MIN_MEASURE = 140;
const PER_ELEMENT = 34;

export function Staff({ score, onSvg }: { score: ScoreView; onSvg: (svg: SVGSVGElement | null) => void }) {
  const hostRef = useRef<HTMLDivElement>(null);
  const [width, setWidth] = useState(800);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    const host = hostRef.current;
    if (!host) return;
    const observer = new ResizeObserver(([entry]) => setWidth(Math.max(320, Math.floor(entry.contentRect.width))));
    observer.observe(host);
    return () => observer.disconnect();
  }, []);

  useEffect(() => {
    const host = hostRef.current;
    if (!host) return;
    host.innerHTML = '';
    try {
      draw(host, score, width);
      setError(null);
    } catch (e) {
      setError(e instanceof Error ? e.message : String(e));
    }
    onSvg(host.querySelector('svg'));
  }, [score, width, onSvg]);

  return (
    <div className="staff">
      {error && <p className="staff-error">No se pudo pintar la partitura: {error}</p>}
      <div ref={hostRef} className="staff-host" />
    </div>
  );
}

function draw(host: HTMLDivElement, score: ScoreView, width: number) {
  // Cada compás mide según cuántas figuras tiene; las líneas se llenan hasta el ancho disponible.
  const available = width - 20;
  const layout: { line: number; x: number; width: number; first: boolean }[] = [];
  let line = 0;
  let x = 10;
  score.measures.forEach((measure) => {
    const needed = Math.max(MIN_MEASURE, 30 + measure.elements.length * PER_ELEMENT);
    const startsLine = x === 10;
    const w = needed + (startsLine ? HEAD_WIDTH : 0);
    if (!startsLine && x + needed > available) {
      line++;
      x = 10;
      layout.push({ line, x, width: needed + HEAD_WIDTH, first: true });
      x += needed + HEAD_WIDTH;
    } else {
      layout.push({ line, x, width: w, first: startsLine });
      x += w;
    }
  });
  const renderer = new Renderer(host, Renderer.Backends.SVG);
  renderer.resize(width, (line + 1) * LINE_HEIGHT + 20);
  const context = renderer.getContext();

  const [beats, beatValue] = score.timeSignature.split('/').map(Number);
  const restKey = score.clef === 'treble' ? 'b/4' : 'd/3';
  const all: StaveNote[] = [];
  const ties: { from: StaveNote; indexes: number[] }[] = [];

  score.measures.forEach((measure, index) => {
    const { line, x, width: w, first } = layout[index];
    const stave = new Stave(x, 10 + line * LINE_HEIGHT, w);
    if (first) {
      stave.addClef(score.clef).addKeySignature(score.keySignature);
      if (index === 0) stave.addTimeSignature(score.timeSignature);
    }
    stave.setContext(context).draw();

    const notes = measure.elements.map((element) => {
      const note = new StaveNote({
        keys: element.rest ? [restKey] : element.keys,
        duration: element.rest ? `${element.duration}r` : element.duration,
        dots: element.dots,
        clef: score.clef,
        autoStem: true,
      });
      element.accidentals.forEach((acc, i) => { if (acc) note.addModifier(new Accidental(acc), i); });
      if (element.dots > 0) Dot.buildAndAttach([note], { all: true });
      if (element.tieToNext) ties.push({ from: note, indexes: element.keys.map((_, i) => i) });
      return note;
    });
    if (notes.length === 0) return;

    const voice = new Voice({ numBeats: beats, beatValue }).setMode(Voice.Mode.SOFT);
    voice.addTickables(notes);
    const beams = Beam.generateBeams(notes);
    new Formatter().joinVoices([voice]).formatToStave([voice], stave);
    voice.draw(context, stave);
    beams.forEach((b) => b.setContext(context).draw());
    all.push(...notes);
  });

  // Ligaduras: con la nota siguiente, aunque esté en otro compás. Si está en otra línea, se dibuja solo la salida.
  for (const { from, indexes } of ties) {
    const next = all[all.indexOf(from) + 1];
    if (!next) continue;
    const sameLine = next.getStave()?.getY() === from.getStave()?.getY();
    new StaveTie(sameLine
      ? { firstNote: from, lastNote: next, firstIndexes: indexes, lastIndexes: indexes }
      : { firstNote: from, firstIndexes: indexes })
      .setContext(context)
      .draw();
  }
}
