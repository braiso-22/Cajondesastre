package com.braiso_22.cajondesastre.landing

import kotlinx.html.*

/**
 * Intro de la página /m90: pantalla completa con un vídeo de oficinas (sin sonido) tapado por cintas
 * de precinto. Mientras quedan cintas el scroll está bloqueado y cada gesto de scroll (rueda, swipe o
 * teclado) arranca una. Al caer la última se desbloquea el scroll y se puede bajar a la página.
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
    .intro-veil { position: absolute; inset: 0; background: rgba(0,20,14,.62); opacity: var(--veil, 1); transition: opacity .9s var(--ease); pointer-events: none; }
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
    .tape-shadow { position: absolute; inset: 10px 0 -10px; background: rgba(0,0,0,.45); filter: blur(8px); transition: opacity .6s; }
    .tape.peel .tape-shadow { opacity: 0; transition-delay: .4s; }
    .tape-seg { position: absolute; top: 0; height: 100%; transform-style: preserve-3d; transform-origin: 0 50%; transition: transform .55s cubic-bezier(.3,.7,.35,1); }
    .tape-seg .tape-seg { left: 100%; }
    .tape.peel .tape-seg { transform: rotateY(var(--a)); }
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
        .tape-seg, .tape.peel .tape-seg { transition: none; transform: none; }
        .tape { transition: opacity .4s; }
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
        var gone = SPECS.map(function () { return false; });
        var order = SPECS.map(function (_, i) { return i; }).sort(function () { return Math.random() - .5; });
        var locked = false;

        video.muted = true;
        var p = video.play();
        if (p && p.catch) p.catch(function () {});

        function left() { return gone.filter(function (g) { return !g; }).length; }

        function build() {
            layer.innerHTML = '';
            var W = intro.clientWidth, H = intro.clientHeight;
            var h = Math.max(140, Math.min(240, W * .17));
            var L = Math.hypot(W, H) * 1.2, w = L / N;
            var reps = Math.ceil(L / (h * 6)) + 2, label = '';
            for (var r = 0; r < reps; r++) label += text;
            SPECS.forEach(function (s, i) {
                if (gone[i]) return;
                var t = document.createElement('div');
                t.className = 'tape';
                t.setAttribute('data-i', i);
                t.style.cssText = 'left:' + W / 2 + 'px;top:' + s.y * H + 'px;--h:' + h + 'px';
                var rot = document.createElement('div');
                rot.className = 'tape-rot';
                rot.style.cssText = 'width:' + L + 'px;height:' + h + 'px;transform:translate(-50%,-50%) rotate(' + (s.a + (s.d < 0 ? 180 : 0)) + 'deg)';
                rot.innerHTML = '<div class="tape-shadow"></div>';
                var parent = rot;
                for (var k = 0; k < N; k++) {
                    /* La punta se dobla antes y más; hacia el extremo pegado, menos y después: la cinta se enrolla y se desvanece ahí mismo */
                    var seg = document.createElement('div');
                    seg.className = 'tape-seg';
                    seg.style.cssText = 'width:' + w + 'px;--a:' + (-(10 + 18 * Math.pow(k / N, 1.4))) + 'deg;transition-delay:' + (N - 1 - k) * 40 + 'ms';
                    var face = document.createElement('div');
                    face.className = 'tape-face';
                    var span = document.createElement('span');
                    span.style.cssText = '--o:' + (-k * w) + 'px;--L:' + L + 'px';
                    span.textContent = label;
                    face.appendChild(span);
                    seg.appendChild(face);
                    parent.appendChild(seg);
                    parent = seg;
                }
                t.appendChild(rot);
                t.addEventListener('click', function () { peel(i); });
                layer.appendChild(t);
            });
        }

        function peel(i) {
            if (gone[i]) return;
            gone[i] = true;
            var t = layer.querySelector('.tape[data-i="' + i + '"]');
            if (t) {
                t.classList.add('peel');
                setTimeout(function () { t.classList.add('fall'); }, reduce ? 0 : N * 40 + 380);
            }
            veil.style.setProperty('--veil', (left() / SPECS.length).toFixed(2));
            if (!left()) setTimeout(unlock, reduce ? 400 : 1300);
        }

        function peelNext() {
            for (var n = 0; n < order.length; n++) if (!gone[order[n]]) { peel(order[n]); return; }
        }

        /* Cada gesto de scroll arranca una cinta; el cooldown evita que un trackpad las quite todas de golpe */
        var acc = 0, last = 0, STEP = 50, COOLDOWN = 380;
        function push(d) {
            if (!locked || d <= 0) return;
            acc += d;
            var now = Date.now();
            if (acc >= STEP && now - last >= COOLDOWN) { acc = 0; last = now; peelNext(); }
        }
        function onWheel(e) {
            if (!locked) return;
            e.preventDefault();
            push(e.deltaMode === 1 ? e.deltaY * 16 : e.deltaY);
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
        function onKey(e) {
            if (!locked) return;
            if (['ArrowDown', 'PageDown', 'End', ' ', 'Spacebar'].indexOf(e.key) < 0) return;
            e.preventDefault();
            push(STEP);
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
            if (Math.abs(intro.clientWidth - lastW) < 40 || !left()) return;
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
