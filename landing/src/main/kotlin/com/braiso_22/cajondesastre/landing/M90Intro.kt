package com.braiso_22.cajondesastre.landing

import kotlinx.html.*

/**
 * Intro de la página /m90: pantalla completa con un vídeo de oficinas (sin sonido) tapado por cintas
 * de precinto. Mientras quedan cintas el scroll está bloqueado y el scroll (rueda, swipe o teclado)
 * despega la cinta actual en proporción a lo recorrido; hacia arriba se vuelve a pegar. Una cinta
 * arrancada del todo ya no vuelve y lo que sobra pasa a la siguiente. Al caer la última se
 * desbloquea el scroll y se puede bajar a la página.
 *
 * Vídeo: "People Working in an Office", de Kindel Media en Pexels (licencia libre de Pexels),
 * enlazado directamente desde su CDN.
 */

private const val INTRO_VIDEO = "https://videos.pexels.com/video-files/6773475/6773475-hd_1920_1080_30fps.mp4"
private const val TAPE_TEXT = "NO PASAR · METRONOVENTA · "

internal val m90IntroStyles = """
    /* ---------- Intro: vídeo precintado ---------- */
    html.intro-lock, html.intro-lock body { overflow: hidden; overscroll-behavior: none; }
    .l-header { transition: transform .5s var(--ease); }
    html.intro-lock .l-header, .l-header.over-intro { transform: translate3d(0,-100%,0); }

    .intro { position: relative; height: 100vh; height: 100svh; overflow: hidden; background: var(--green); perspective: 1600px; touch-action: none; }
    html:not(.intro-lock) .intro { touch-action: auto; }
    .intro-video { position: absolute; inset: 0; width: 100%; height: 100%; object-fit: cover; }
    .intro-veil { position: absolute; inset: 0; background: rgba(0,20,14,.62); opacity: var(--veil, 1); transition: opacity .25s linear; pointer-events: none; }
    .intro-hint {
        position: absolute; left: 50%; bottom: 28px; z-index: 30; margin: 0; translate: -50% 0;
        padding: .35em 1em; background: rgba(0,0,0,.55); color: var(--cream);
        font-size: 13px; line-height: 1.6; letter-spacing: .25em; text-transform: uppercase; white-space: nowrap;
        transition: opacity .4s;
    }
    .intro-hint .next { display: none; }
    .intro.clear .intro-hint .now { display: none; }
    .intro.clear .intro-hint .next { display: inline; }
    .intro.clear .intro-hint { animation: intro-nudge 1.6s var(--ease) infinite; }
    @keyframes intro-nudge { 50% { translate: -50% 6px; } }
    @media (max-width: 600px) { .intro-hint { font-size: 11px; letter-spacing: .15em; } }

    .tape { position: absolute; z-index: 10; transform-style: preserve-3d; transition: opacity .35s; }
    .tape.fall { opacity: 0; pointer-events: none; }
    .tape-rot { position: absolute; transform-style: preserve-3d; }
    .tape-shadow { position: absolute; inset: 10px 0 -10px; background: rgba(0,0,0,.45); filter: blur(8px); }
    .tape-seg { position: absolute; top: 0; height: 100%; transform-style: preserve-3d; transform-origin: 0 50%; }
    .tape-seg .tape-seg { left: 100%; }
    .tape-face {
        position: absolute; inset: 0 -1px 0 0; overflow: hidden;
        background: linear-gradient(var(--green) 0 8px, transparent 8px calc(100% - 8px), var(--green) 0), var(--red);
    }
    .tape-face span {
        position: absolute; top: 0; bottom: 0; left: var(--o); width: var(--L); display: flex; align-items: center;
        white-space: nowrap; color: var(--green); font-family: var(--font); font-weight: 700; font-size: calc(var(--h) * .42);
        letter-spacing: .12em;
    }
    @media (prefers-reduced-motion: reduce) {
        .tape-seg { transform: none !important; }
        .intro.clear .intro-hint { animation: none; }
    }
""".trimIndent()

internal val m90IntroScript = """
    (function () {
        var html = document.documentElement;
        var intro = document.getElementById('intro');
        if (!intro) return;
        var header = document.getElementById('page-header');
        var video = intro.querySelector('video');
        var veil = intro.querySelector('.intro-veil');
        var layer = intro.querySelector('.intro-tapes');
        var text = layer.getAttribute('data-text');
        var reduce = window.matchMedia('(prefers-reduced-motion: reduce)').matches;

        /* y: altura relativa, a: ángulo, d: lado que se despega (1 derecha, -1 izquierda) */
        var SPECS = [
            { y: .14, a: -6, d: 1 }, { y: .32, a: 9, d: -1 }, { y: .5, a: 24, d: 1 },
            { y: .52, a: -18, d: -1 }, { y: .7, a: -4, d: 1 }, { y: .88, a: 7, d: -1 }
        ];
        var N = 16;
        /* Despegue de una cinta (0..1) en "ms" virtuales: cada segmento, desde la punta, empieza 40 más tarde y tarda 550 */
        var LAG = 40, DUR = 550, SPAN = (N - 1) * LAG + DUR;
        var ANG = [];
        for (var k = 0; k < N; k++) ANG.push(-(10 + 18 * Math.pow(k / N, 1.4)));
        function zeros(v) { return SPECS.map(function () { return v; }); }
        var target = zeros(0), shown = zeros(0); /* progreso pedido por el scroll y el que se pinta (suavizado) */
        var done = zeros(false);                 /* arrancada del todo: ya no se vuelve a pegar */
        var fallen = zeros(false);               /* ya desvanecida */
        var parts = [];
        var order = SPECS.map(function (_, i) { return i; }).sort(function () { return Math.random() - .5; });
        var locked = false, unlockTimer = 0;

        video.muted = true;
        var p = video.play();
        if (p && p.catch) p.catch(function () {});

        function current() {
            for (var n = 0; n < order.length; n++) if (!done[order[n]]) return order[n];
            return -1;
        }

        function build() {
            layer.innerHTML = '';
            parts = [];
            var W = intro.clientWidth, H = intro.clientHeight;
            var h = Math.max(140, Math.min(240, W * .17));
            var L = Math.hypot(W, H) * 1.2, w = L / N;
            var reps = Math.ceil(L / (h * 6)) + 2, label = '';
            for (var r = 0; r < reps; r++) label += text;
            SPECS.forEach(function (s, i) {
                if (fallen[i]) return;
                var t = document.createElement('div');
                t.className = 'tape';
                t.style.cssText = 'left:' + W / 2 + 'px;top:' + s.y * H + 'px;--h:' + h + 'px';
                var rot = document.createElement('div');
                rot.className = 'tape-rot';
                rot.style.cssText = 'width:' + L + 'px;height:' + h + 'px;transform:translate(-50%,-50%) rotate(' + (s.a + (s.d < 0 ? 180 : 0)) + 'deg)';
                var shadow = document.createElement('div');
                shadow.className = 'tape-shadow';
                rot.appendChild(shadow);
                var segs = [], parent = rot;
                for (var k = 0; k < N; k++) {
                    var seg = document.createElement('div');
                    seg.className = 'tape-seg';
                    seg.style.width = w + 'px';
                    var face = document.createElement('div');
                    face.className = 'tape-face';
                    var span = document.createElement('span');
                    span.style.cssText = '--o:' + (-k * w) + 'px;--L:' + L + 'px';
                    span.textContent = label;
                    face.appendChild(span);
                    seg.appendChild(face);
                    parent.appendChild(seg);
                    segs.push(seg);
                    parent = seg;
                }
                t.appendChild(rot);
                t.addEventListener('click', function () {
                    if (!locked || done[i]) return;
                    target[i] = 1; done[i] = true; kick();
                });
                layer.appendChild(t);
                parts[i] = { el: t, segs: segs, shadow: shadow };
                apply(i);
            });
        }

        /* Pinta la cinta i con su progreso: la punta se dobla antes y más; hacia el extremo pegado, menos y después */
        function apply(i) {
            var P = parts[i];
            if (!P) return;
            var v = shown[i];
            P.shadow.style.opacity = Math.max(0, 1 - v * 1.6);
            if (reduce) { P.el.style.opacity = 1 - v; return; }
            for (var k = 0; k < N; k++) {
                var q = (v * SPAN - (N - 1 - k) * LAG) / DUR;
                q = q <= 0 ? 0 : q >= 1 ? 1 : 1 - Math.pow(1 - q, 2.5);
                P.segs[k].style.transform = q ? 'rotateY(' + (q * ANG[k]).toFixed(2) + 'deg)' : '';
            }
        }

        var raf = 0;
        function kick() { if (!raf) raf = requestAnimationFrame(tick); }
        function tick() {
            raf = 0;
            var moving = false, sum = 0, all = true;
            for (var i = 0; i < SPECS.length; i++) {
                var d = target[i] - shown[i];
                if (Math.abs(d) > .002) { shown[i] += reduce ? d : d * .25; moving = true; }
                else shown[i] = target[i];
                apply(i);
                if (done[i] && shown[i] >= 1 && !fallen[i]) {
                    fallen[i] = true;
                    if (parts[i]) parts[i].el.classList.add('fall');
                }
                if (!fallen[i]) all = false;
                sum += shown[i];
            }
            veil.style.setProperty('--veil', (1 - sum / SPECS.length).toFixed(3));
            if (moving) kick();
            else if (all && locked && !unlockTimer) unlockTimer = setTimeout(unlock, reduce ? 300 : 600);
        }

        /* El scroll mueve la cinta actual: media pantalla de scroll = una cinta. Hacia arriba solo
           recula la que está a medias; lo que sobra al arrancar una pasa a la siguiente */
        function push(d) {
            if (!locked || !d) return;
            var x = d / Math.max(240, intro.clientHeight * .5);
            while (x) {
                var i = current();
                if (i < 0) break;
                if (x < 0) { target[i] = Math.max(0, target[i] + x); break; }
                var room = 1 - target[i];
                if (x < room) { target[i] += x; break; }
                target[i] = 1; done[i] = true; x -= room;
            }
            kick();
        }
        function onWheel(e) {
            if (!locked) return;
            e.preventDefault();
            push(e.deltaMode === 1 ? e.deltaY * 16 : e.deltaMode === 2 ? e.deltaY * intro.clientHeight : e.deltaY);
        }
        var ty = null;
        function onTouchStart(e) { ty = e.touches[0].clientY; }
        function onTouchMove(e) {
            if (!locked) return;
            e.preventDefault();
            var y = e.touches[0].clientY;
            if (ty !== null) push(ty - y);
            ty = y;
        }
        var KEYS = { ArrowDown: 1 / 3, ArrowUp: -1 / 3, PageDown: 1, PageUp: -1, ' ': 1, Spacebar: 1 };
        function onKey(e) {
            if (!locked || !(e.key in KEYS)) return;
            e.preventDefault();
            var dir = e.key === ' ' && e.shiftKey ? -1 : 1;
            push(dir * KEYS[e.key] * Math.max(240, intro.clientHeight * .5));
        }

        function lock() {
            locked = true;
            html.classList.add('intro-lock');
            window.addEventListener('wheel', onWheel, { passive: false });
            window.addEventListener('touchstart', onTouchStart, { passive: true });
            window.addEventListener('touchmove', onTouchMove, { passive: false });
            window.addEventListener('keydown', onKey);
        }

        function unlock() {
            locked = false;
            html.classList.remove('intro-lock');
            intro.classList.add('clear');
            window.removeEventListener('wheel', onWheel);
            window.removeEventListener('touchstart', onTouchStart);
            window.removeEventListener('touchmove', onTouchMove);
            window.removeEventListener('keydown', onKey);
        }

        /* La cabecera fija se esconde mientras se ve la intro */
        function onScroll() {
            var h = parseInt(getComputedStyle(html).getPropertyValue('--header-sticky-height'), 10) || 80;
            header.classList.toggle('over-intro', window.scrollY < intro.offsetHeight - h);
        }

        if ('scrollRestoration' in history) history.scrollRestoration = 'manual';
        window.scrollTo(0, 0);
        build();
        lock();
        onScroll();
        window.addEventListener('scroll', onScroll, { passive: true });

        var lastW = intro.clientWidth;
        window.addEventListener('resize', function () {
            if (Math.abs(intro.clientWidth - lastW) < 40 || !locked) return;
            lastW = intro.clientWidth;
            build();
        });
    })();
""".trimIndent()

/** Sección de la intro; las cintas las construye [m90IntroScript]. */
internal fun FlowContent.m90Intro() {
    section("intro") {
        id = "intro"
        attributes["aria-label"] = "Intro"
        video("intro-video") {
            attributes["autoplay"] = ""
            attributes["muted"] = ""
            attributes["loop"] = ""
            attributes["playsinline"] = ""
            attributes["preload"] = "auto"
            attributes["aria-hidden"] = "true"
            source {
                src = INTRO_VIDEO
                type = "video/mp4"
            }
        }
        div("intro-veil") {}
        div("intro-tapes") {
            attributes["aria-hidden"] = "true"
            attributes["data-text"] = TAPE_TEXT
        }
        p("intro-hint") {
            span("now") { +"Haz scroll para quitar el precinto" }
            span("next") { +"Sigue bajando ↓" }
        }
    }
}
