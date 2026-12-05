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
    var G = 0;                               /* progreso global: 0 = todas pegadas, SPECS.length = todas fuera */
    var finished = false;                    /* cayó la última: ya no se puede volver atrás */
    var parts = [];
    var order = SPECS.map(function (_, i) { return i; }).sort(function () { return Math.random() - .5; });
    var locked = false, unlockTimer = 0;

    video.muted = true;
    var p = video.play();
    if (p && p.catch) p.catch(function () {});

    function setG(v) {
        G = Math.max(0, Math.min(SPECS.length, v));
        order.forEach(function (i, n) { target[i] = Math.max(0, Math.min(1, G - n)); });
        if (G >= SPECS.length) finished = true;
        kick();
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
                if (!locked || finished) return;
                setG(Math.floor(G) + 1); /* el clic termina de arrancar la cinta en curso */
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
            var out = shown[i] >= 1;
            if (parts[i]) parts[i].el.classList.toggle('fall', out);
            if (!out) all = false;
            sum += shown[i];
        }
        veil.style.setProperty('--veil', (1 - sum / SPECS.length).toFixed(3));
        if (moving) kick();
        else if (finished && all && locked && !unlockTimer) unlockTimer = setTimeout(unlock, reduce ? 300 : 600);
    }

    /* El scroll mueve el progreso global: media pantalla de scroll = una cinta. Es reversible
       del todo (hasta volver a tenerlas todas) mientras quede alguna cinta */
    function push(d) {
        if (!locked || finished || !d) return;
        setG(G + d / Math.max(240, intro.clientHeight * .5));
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
