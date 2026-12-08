import './Cenital.css';

import { useCallback, useEffect, useRef, useState } from 'react';
import { GameSession } from 'sharedLogic';
import type { AbilityView, CrawlerView, GameView, TreeNodeView } from 'sharedLogic';

/**
 * Front del juego. Solo habla con la capa de aplicación (GameSession): le manda comandos y pinta el GameView que
 * devuelve. No conoce el dominio ni decide reglas.
 */
export function Cenital() {
  const session = useRef<GameSession | null>(null);
  if (session.current === null) session.current = new GameSession();
  const [view, setView] = useState<GameView>(() => session.current!.view());

  const run = useCallback((command: (s: GameSession) => GameView) => setView(command(session.current!)), []);

  useEffect(() => {
    const keys: Record<string, string> = {
      ArrowUp: 'North', ArrowDown: 'South', ArrowLeft: 'West', ArrowRight: 'East',
      w: 'North', s: 'South', a: 'West', d: 'East',
    };
    const onKey = (event: KeyboardEvent) => {
      if (event.metaKey || event.ctrlKey || event.altKey) return;
      const direction = keys[event.key];
      if (direction) {
        event.preventDefault();
        run((s) => s.towards(direction));
      } else if (event.key === 'u' || event.key === 'Backspace') {
        event.preventDefault();
        run((s) => s.undo());
      } else if (event.key === 'r') {
        run((s) => s.restart());
      }
    };
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, [run]);

  return (
    <div className="cenital">
      <header className="cenital-header">
        <h1>Cenital</h1>
        <p>Flechas o WASD para moverte; si hay un enemigo delante, atacas. <kbd>U</kbd> deshace, <kbd>R</kbd> reinicia.</p>
      </header>

      <main className="cenital-main">
        <section className="cenital-stage">
          <Board view={view} />
          <Status view={view} onUndo={() => run((s) => s.undo())} onRestart={() => run((s) => s.restart())} />
        </section>

        <aside className="cenital-side">
          <Hero player={view.player} />
          <Abilities abilities={view.abilities} disabled={view.isOver} onPlay={(name) => run((s) => s.play(name))} />
          <Timeline tree={view.tree} onRewind={(v) => run((s) => s.rewind(v))} />
          <Log view={view} />
        </aside>
      </main>
    </div>
  );
}

const CELL = 40;

function Board({ view }: { view: GameView }) {
  return (
    <div className="board" style={{ width: view.width * CELL, height: view.height * CELL }}>
      {view.tiles.map((tile) => (
        <div
          key={`${tile.x},${tile.y}`}
          className={`tile tile-${tile.kind}`}
          style={{ left: tile.x * CELL, top: tile.y * CELL }}
          title={tile.kind === 'locked' ? 'Puerta cerrada con llave' : undefined}
        />
      ))}
      {view.crawlers.map((crawler) => (
        <Token key={crawler.id} crawler={crawler} version={view.version} />
      ))}
    </div>
  );
}

const GLYPHS: Record<string, string> = { hero: '☺', slime: '◍', cactus: '✣' };

function Token({ crawler, version }: { crawler: CrawlerView; version: number }) {
  const ratio = crawler.health / crawler.maxHealth;
  return (
    <div
      className={`token token-${crawler.kind} ${crawler.isPlayer ? 'token-player' : ''}`}
      style={{ transform: `translate(${crawler.x * CELL}px, ${crawler.y * CELL}px)` }}
      title={`${crawler.name} · ${crawler.health}/${crawler.maxHealth}`}
    >
      {/* key con la versión: el destello se repite en cada golpe */}
      <span key={crawler.wasHit ? version : 'idle'} className={`glyph ${crawler.wasHit ? 'glyph-hit' : ''}`}>
        {GLYPHS[crawler.kind] ?? '?'}
      </span>
      <span className="hp">
        <span className="hp-fill" style={{ width: `${ratio * 100}%` }} />
      </span>
    </div>
  );
}

function Status({ view, onUndo, onRestart }: { view: GameView; onUndo: () => void; onRestart: () => void }) {
  let message: string | null = null;
  let tone = 'info';
  if (view.isOver) {
    message = 'Has caído. Rebobina en la línea temporal o empieza de nuevo.';
    tone = 'bad';
  } else if (view.isWon) {
    message = 'No queda ningún monstruo en el nivel.';
    tone = 'good';
  } else if (view.error) {
    message = view.error;
    tone = 'bad';
  }
  return (
    <div className="status">
      <span className={`status-message status-${tone}`}>{message ?? `Versión ${view.version}`}</span>
      <span className="status-actions">
        <button onClick={onUndo}>Deshacer</button>
        <button onClick={onRestart}>Reiniciar</button>
      </span>
    </div>
  );
}

function Hero({ player }: { player: CrawlerView | null | undefined }) {
  if (!player) return <section className="panel"><h2>Heroína</h2><p className="muted">Sin vida.</p></section>;
  return (
    <section className="panel">
      <h2>{player.name}</h2>
      <div className="hero-hp">
        <span className="hp big hp-player"><span className="hp-fill" style={{ width: `${(player.health / player.maxHealth) * 100}%` }} /></span>
        <span>{player.health} / {player.maxHealth}</span>
      </div>
    </section>
  );
}

const TAG_NAMES: Record<string, string> = { Movement: 'Movimiento', Attack: 'Ataque' };
const PAD: Record<string, string> = { North: 'n', South: 's', East: 'e', West: 'w' };

function Abilities({ abilities, disabled, onPlay }: { abilities: AbilityView[]; disabled: boolean; onPlay: (name: string) => void }) {
  const groups = new Map<string, AbilityView[]>();
  abilities.forEach((a) => a.tags.forEach((tag) => groups.set(tag, [...(groups.get(tag) ?? []), a])));
  return (
    <section className="panel">
      <h2>Habilidades</h2>
      <div className="ability-groups">
        {[...groups.entries()].map(([tag, list]) => (
          <div key={tag} className="ability-group">
            <h3>{TAG_NAMES[tag] ?? tag}</h3>
            <div className="pad">
              {list.map((a) => (
                <button
                  key={a.name}
                  className={`pad-${a.direction ? PAD[a.direction] : 'free'}`}
                  disabled={disabled}
                  onClick={() => onPlay(a.name)}
                  title={a.name}
                >
                  {a.name.split(' ')[0]}
                  <small>{a.name.split(' ').slice(1).join(' ')}</small>
                </button>
              ))}
            </div>
          </div>
        ))}
      </div>
    </section>
  );
}

function Timeline({ tree, onRewind }: { tree: TreeNodeView[]; onRewind: (version: number) => void }) {
  return (
    <section className="panel">
      <h2>Línea temporal</h2>
      <p className="muted">Pulsa un nodo para volver a él. Las ramas abandonadas no se borran.</p>
      <ol className="timeline">
        {tree.map((node) => (
          <li key={node.version} style={{ paddingLeft: node.depth * 14 }}>
            <button
              className={`node ${node.isCurrent ? 'node-current' : ''} ${node.isActive ? 'node-active' : 'node-abandoned'}`}
              onClick={() => onRewind(node.version)}
            >
              <span className="node-version">v{node.version}</span> {node.label}
            </button>
          </li>
        ))}
      </ol>
    </section>
  );
}

function Log({ view }: { view: GameView }) {
  return (
    <section className="panel">
      <h2>Registro</h2>
      {view.log.length === 0 && <p className="muted">Aún no ha pasado nada.</p>}
      <ol className="log">
        {view.log.map((entry) => (
          <li key={entry.version}>
            <div className="log-title"><span className="node-version">v{entry.version}</span> {entry.title}</div>
            {entry.lines.map((line, i) => <div key={i} className="log-line">{line}</div>)}
          </li>
        ))}
      </ol>
    </section>
  );
}
