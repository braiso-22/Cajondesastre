package com.braiso_22.cajondesastre.landing

import kotlinx.html.*

/**
 * Página de prueba que replica https://metronoventa.com/es/ (tema Impreza de WordPress).
 * Estilos, medidas, breakpoints y animaciones se han trasladado del CSS/JS original.
 * Las imágenes se enlazan directamente desde el sitio original.
 */

private const val UPLOADS = "https://metronoventa.com/wp-content/uploads"
private const val LOGO_GREEN = "$UPLOADS/2023/12/metronoventa-logoverde_15.svg"
private const val LOGO_CREAM = "$UPLOADS/2023/12/metronoventa-logocrema_15.svg"
private const val MAPS_URL = "https://maps.app.goo.gl/J77wnkMZLDX3D2tz5"

/**
 * Gotham y Cabrito Didone son fuentes con licencia del sitio original (no se sirven a otros dominios),
 * así que se usan sustitutos libres de Google Fonts: Montserrat y Playfair Display (cursiva).
 */
private const val FONTS_URL =
    "https://fonts.googleapis.com/css2?family=Montserrat:ital,wght@0,400;0,700;1,400&family=Playfair+Display:ital@1&display=swap"

private val m90Styles = """
    :root {
        --cream: #fff1ea; --green: #005139; --red: #f03b3b; --grey: #6b748b; --border: #dce0e3;
        --header-height: 80px; --header-sticky-height: 80px;
        --ease: cubic-bezier(.78,.13,.15,.86);
        --font: Gotham, Montserrat, "Helvetica Neue", Arial, sans-serif;
        --serif: "cabrito-didone-normal", "Playfair Display", Didot, "Bodoni 72", Georgia, serif;
    }
    * { box-sizing: border-box; }
    html {
        -webkit-text-size-adjust: 100%;
        font-family: var(--font); font-weight: 400; font-size: 17px; line-height: 30px;
    }
    body {
        margin: 0; overflow-x: hidden; display: flex; flex-direction: column; min-height: 100vh;
        background: var(--cream); color: var(--green);
        -webkit-tap-highlight-color: rgba(240,59,59,.15);
    }
    img { height: auto; max-width: 100%; }
    a { color: var(--red); text-decoration: none; transition: background .3s, box-shadow .3s, border .3s, color .3s, opacity .3s, transform .3s; }
    a:hover { color: var(--grey); }
    p { margin: 0 0 1.5rem; }
    p:last-child { margin-bottom: 0; }
    h2, h3, h4 { margin: 0; padding: 0; color: var(--green); }
    .cabrito { font-family: var(--serif) !important; font-style: italic !important; font-weight: 400; }

    /* ---------- Cabecera ---------- */
    .l-header { position: fixed; top: 0; left: 0; z-index: 111; width: 100%; background: var(--cream); color: var(--green); }
    .l-header a { color: inherit; }
    .subheader {
        position: relative; top: 0; height: var(--header-height); line-height: var(--header-height);
        padding: 0 2.5rem; background: var(--cream); color: var(--green);
        transition: transform .3s var(--ease), background .3s var(--ease), box-shadow .3s var(--ease), line-height .3s var(--ease), height .3s var(--ease);
    }
    .l-header.sticky .subheader { height: var(--header-sticky-height); line-height: var(--header-sticky-height); }
    .subheader-h { display: flex; align-items: center; justify-content: space-between; position: relative; margin: 0 auto; max-width: 1800px; height: inherit; }
    .brand { display: flex; flex-direction: column; align-items: flex-start; margin: 8px 0; line-height: 1.5; }
    .brand .logo { display: block; height: 15px; flex-shrink: 0; }
    .brand .logo img { height: 15px; width: auto; display: block; }
    .brand .logo img.cream { display: none; }
    .itext { margin: 4px 0 0; line-height: 1.2; position: relative; }
    .itext-part { display: inline-block; position: relative; font-family: var(--serif); font-style: italic; text-transform: lowercase; }
    .itext-cursor { border-left: 2px solid; animation: blink 1.1s infinite; margin-left: 1px; }
    @keyframes blink { 0% { opacity: 1 } 20% { opacity: 0 } 50% { opacity: 1 } }

    .nav { line-height: normal; }
    .nav-control { display: block; line-height: 50px; height: 50px; padding: 0 .8rem; margin-right: -.8rem; color: inherit; }
    .nav-icon { display: inline-block; vertical-align: top; font-size: 30px; position: relative; height: inherit; width: 1em; }
    .nav-icon > span, .nav-icon > span::before, .nav-icon > span::after {
        content: ''; display: block; position: absolute; height: 0; width: inherit; border-bottom: 2px solid;
    }
    .nav-icon > span { top: 50%; transform: translateY(-50%); transition: transform .15s cubic-bezier(0,1,.8,1); }
    .nav-icon > span::before { top: -.3333em; transition: top .15s cubic-bezier(0,1,.8,1) .15s, opacity .15s cubic-bezier(0,1,.8,1); }
    .nav-icon > span::after { top: .3333em; transition: top .15s cubic-bezier(0,1,.8,1) .15s, transform .15s cubic-bezier(0,1,.8,1); }
    .nav-control.active .nav-icon > span { transform: translateY(-50%) rotate(45deg); transition-delay: .15s; }
    .nav-control.active .nav-icon > span::before { top: 0; opacity: 0; transition: top .15s cubic-bezier(0,1,.8,1), opacity .15s cubic-bezier(0,1,.8,1) .15s; }
    .nav-control.active .nav-icon > span::after { top: 0; transform: rotate(90deg); transition: top .15s cubic-bezier(0,1,.8,1), transform .15s cubic-bezier(0,1,.8,1) .15s; }
    .nav-list {
        list-style: none; margin: 0; padding: 0 .3rem; position: absolute; left: -1rem; right: -1rem; z-index: 3;
        background: var(--green); color: var(--cream); letter-spacing: .1em; text-transform: uppercase;
    }
    .nav-list a { display: block; line-height: 1.6em; padding: .7rem; transition: none; }
    .nav-list a:hover, .nav-list li.current > a, .nav-list .langs a.current { color: var(--red); }
    .nav-list .langs { display: flex; }
    .nav-list .langs a:first-child::after { content: "/"; margin-left: 1.4rem; color: var(--cream) !important; }

    @media (min-width: 1100px) {
        .l-header { background: var(--green); }
        .subheader { transition-property: all !important; transition-duration: .3s; }
        html.nav-open .subheader { top: var(--header-height); }
        .nav-list {
            top: unset; bottom: 84px; height: 84px; display: flex; justify-content: space-around; align-items: center;
            transition: all .3s var(--ease);
        }
        html.nav-open .nav-control { position: absolute; bottom: 96px; right: 0; z-index: 5; color: var(--cream); }
        html.nav-open .nav-control:hover { color: var(--red); }
    }
    @media (max-width: 1099px) {
        .nav-list { top: 100%; display: none; overflow: hidden; }
        .nav-list.open { display: block; }
        html.nav-open .subheader { background: var(--green); color: var(--cream); }
        html.nav-open .brand .logo img.green { display: none; }
        html.nav-open .brand .logo img.cream { display: block; }
        .l-header.sticky { border-bottom: 1px solid var(--border); }
    }
    @media (max-width: 1380px) { .subheader { padding: 0 1.5rem; } }
    @media (min-width: 601px) and (max-width: 1024px) { .itext { font-size: .8rem; } }
    @media (max-width: 600px) {
        :root { --header-height: 90px; --header-sticky-height: 60px; }
        .subheader { padding: 0 1rem; }
        .brand .logo, .brand .logo img { height: 12px; }
        .itext { font-size: .7rem; }
        .itext-part { display: block !important; min-height: 15px; }
        .nav-control { padding-left: 0; }
    }

    /* ---------- Secciones ---------- */
    main { flex-grow: 1; }
    .l-section { position: relative; margin: 0 auto; padding: 4rem 2.5rem; }
    .l-section.height_auto { padding-top: 0; padding-bottom: 0; }
    .l-section.full_height { min-height: calc(100vh - var(--header-sticky-height)); display: flex; flex-direction: column; justify-content: center; }
    .l-section-h { position: relative; margin: 0 auto; width: 100%; max-width: 1800px; }
    main > .l-section:first-of-type { min-height: 100vh; }
    main > .l-section:first-of-type > .l-section-h { padding-top: var(--header-height); }
    @media (min-width: 601px) and (max-width: 1024px) { .l-section { padding-top: 2.5rem; padding-bottom: 2.5rem; } }
    @media (max-width: 600px) { .l-section { padding: 1.5rem; } }

    /* Carrusel */
    .carousel { margin-top: -60px; position: relative; padding-bottom: calc(1rem + 20px); }
    .carousel-stage { position: relative; overflow: hidden; aspect-ratio: 16 / 9; touch-action: pan-y; }
    .slide { position: absolute; inset: 0; opacity: 0; visibility: hidden; transition: opacity .8s, visibility 0s .8s; }
    .slide.active { opacity: 1; visibility: visible; z-index: 1; transition: opacity .8s, visibility 0s; }
    .slide img { width: 100%; height: 100%; object-fit: cover; display: block; }
    .slide .overlay {
        position: absolute; left: 0; right: 0; bottom: 0; height: 100%; padding: 15% 7%;
        display: flex; flex-direction: column; justify-content: center; align-items: center; text-align: center;
        background: linear-gradient(transparent, rgba(30,30,30,0.8));
    }
    .slide .overlay p { color: var(--cream); font-size: 1.8rem; line-height: 1.2; margin: .2rem 0; }
    .dots { text-align: center; line-height: 0; padding-top: 1rem; position: absolute; left: 0; right: 0; bottom: 0; }
    .dots button { display: inline-block; padding: 0; border: 0; background: none; cursor: pointer; }
    .dots button span { display: block; border-radius: 50%; background: rgba(0,0,0,0.3); width: 8px; height: 8px; margin: 6px; color: var(--red); transition: box-shadow .3s, background .3s; }
    .dots button.active span { background: transparent; box-shadow: 0 0 0 2px; }
    @media (min-width: 1025px) and (max-width: 1380px) { .slide .overlay p { font-size: 1.4rem; } }
    @media (min-width: 601px) and (max-width: 1024px) { .slide .overlay p { font-size: 1.3rem; } }
    @media (max-width: 600px) {
        .carousel-stage { aspect-ratio: 2 / 3; }
        .slide .overlay p { font-size: 1rem; }
    }

    /* Somos */
    .somos-text { font-size: 1.7rem; line-height: 1.5; max-width: 900px; margin: 0 auto; text-align: center; }
    @media (max-width: 1024px) { .somos-text { font-size: 1rem; } }

    /* Trabajos */
    .works { display: flex; flex-wrap: wrap; margin: -1.5rem; }
    .work { width: 50%; padding: 1.5rem; flex-shrink: 0; }
    .work-h { position: relative; overflow: hidden; }
    .work-h::before { content: ''; float: left; height: 0; width: 1px; margin-left: -1px; padding-bottom: 68.75%; }
    .work .post-image, .work .hover-image { display: block; aspect-ratio: 16 / 9; transition: transform .3s, opacity .3s; transform-origin: 50% 50%; }
    .work .hover-image { position: absolute; left: 0; top: 0; right: 0; opacity: 0; }
    .work .post-image img, .work .hover-image img { width: 100%; height: 100%; object-fit: cover; display: block; }
    .work-h:hover .post-image, .work-h:hover .hover-image { transform: scale(1.01); opacity: 1; }
    .work .meta { display: flex; align-items: center; justify-content: space-between; margin-top: .5rem; position: relative; z-index: 1; }
    .work .client { display: flex; align-items: center; flex-wrap: wrap; gap: .5rem; }
    .work .client img { width: 132px; height: 10px; object-fit: contain; object-position: left; display: block; }
    .work .client span { font-size: 14px; line-height: 1; text-transform: uppercase; }
    .work h2 { font-size: 1.2rem; line-height: 1; font-weight: 400; min-width: 30%; text-align: right; }
    .work h2 a { color: inherit; }
    .work h2 a:hover { color: var(--red); }
    .sep-medium { height: 3rem; }
    .btn-wrapper { text-align: center; margin: .3rem 0; }
    .btn {
        display: inline-block; font-size: 16px; line-height: 1.2; text-transform: uppercase; padding: 1em 2em;
        background: transparent; color: var(--green); transition: color .3s;
    }
    .btn:hover { color: var(--red); }
    .btn .icon { display: inline-block; margin-left: .5em; font-weight: 300; transform: scale(1.3); }
    .sep-line { height: 4rem; overflow: hidden; display: flex; align-items: center; color: var(--border); }
    .sep-line::before { content: ''; display: block; width: 100%; border-top: 1px solid; }
    @media (max-width: 1024px) {
        .works { margin: 0; }
        .work { width: 100%; padding: 0; margin-bottom: 1.5rem; }
        .work .client span { font-size: 13px; }
    }
    @media (max-width: 600px) {
        .work .meta { display: block; margin-bottom: 1rem; }
        .work .meta > * { display: block; margin-bottom: 1.2rem; }
        .work .meta > :last-child { margin-bottom: 0; }
        .work h2 { font-size: 1rem; text-align: right; }
        .sep-medium { height: calc(1rem + 2.5vw); }
        .sep-line { height: calc(1.5rem + 2vw); }
    }

    /* Servicios (acordeón) */
    .accordion { text-align: center; }
    .acc-section { border-top: 1px solid var(--border); }
    .acc-section:last-child { border-bottom: 1px solid var(--border); }
    .acc-header {
        display: flex; align-items: center; justify-content: center; width: 100%; padding: 1em 1.5em; margin: 0;
        border: 0; background: transparent; color: inherit; font: inherit; line-height: 1.5; cursor: pointer;
        transition: background .2s, color .2s;
    }
    .acc-header:hover, .acc-header:focus { background: rgba(0,0,0,0.04); outline: none; }
    .acc-section.active > .acc-header { color: var(--red); }
    .acc-header h3 {
        font-size: inherit; line-height: inherit; font-weight: 400; text-transform: uppercase; letter-spacing: .3em;
        color: inherit; margin: 0 .3rem;
    }
    .acc-content { height: 0; overflow: hidden; transition: height .3s; }
    .acc-content-h { padding: 1.5rem; }

    /* Contacto */
    .contact { display: flex; flex-wrap: wrap; margin: 0 -1.5rem; }
    .contact > div { padding: 0 1.5rem; }
    .contact .address { width: 33.3333%; display: flex; flex-direction: column; justify-content: space-between; }
    .contact .maps-col { width: 66.6666%; }
    .contact h4 { font-size: calc(17px + .9vw); line-height: 1.2; font-weight: 700; margin-bottom: 0; }
    .contact .address a { color: var(--green); }
    .contact .follow { border-bottom: 1px solid var(--green); }
    .maps { display: flex; align-items: flex-start; }
    .maps > :not(:last-child) { margin-right: 1.2rem; }
    .maps a { display: block; flex-shrink: 1; }
    .maps img { display: block; vertical-align: top; }
    @media (max-width: 600px) {
        .contact { margin: 0; }
        .contact > div { width: 100% !important; padding: 0; margin: 0 0 1.5rem; }
        .contact > div:last-child { margin-bottom: 0; }
        .maps { display: block; }
        .maps > * { margin: 0 0 1.2rem !important; }
        .maps > :last-child { margin-bottom: 0 !important; }
    }

    /* Pie */
    .l-footer { background: var(--cream); color: var(--green); }
    .l-footer .l-section { font-size: .75rem; padding-top: 0; padding-bottom: .5rem; }
    .l-footer p { text-align: center; }

    /* Volver arriba */
    .toplink {
        position: fixed; z-index: 99; right: 0; bottom: 0; margin: 15px; width: 50px; height: 50px; line-height: 50px;
        display: grid; place-items: center; background: rgba(0,0,0,0.3); color: #fff !important;
        transform: translate3d(0,150%,0); transition: transform .3s, background .3s;
    }
    .toplink.active { transform: translate3d(0,0,0); }
    .toplink:hover { background: var(--red); }
    .toplink svg { width: 26px; height: 26px; }
    @media (max-width: 600px) { .toplink { margin: 10px; } }

    /* Cursor personalizado */
    .cursor {
        position: fixed; width: 20px; height: 20px; border-radius: 50%; background-color: #0fb6af; pointer-events: none;
        mix-blend-mode: difference; z-index: 20000000; transition: transform .2s; opacity: 0; top: -40px; left: -40px;
    }
    @media (min-width: 600px) { html, * { cursor: none; } }
    @media (max-width: 600px) { .cursor { display: none; } }
""".trimIndent()

private val m90Script = """
    (function () {
        var html = document.documentElement;
        var header = document.getElementById('page-header');
        var mq1100 = window.matchMedia('(min-width: 1100px)');

        function headerHeight() {
            return parseInt(getComputedStyle(html).getPropertyValue('--header-sticky-height'), 10) || 80;
        }

        /* Cabecera fija: estado "sticky" al hacer scroll */
        /* Con la intro delante, "arriba" es donde empieza la página, no el vídeo */
        var intro = document.getElementById('intro');
        function contentTop() { return intro ? intro.offsetHeight : 0; }
        var toplink = document.querySelector('.toplink');
        function onScroll() {
            header.classList.toggle('sticky', window.scrollY >= 1);
            toplink.classList.toggle('active', window.scrollY >= contentTop() + 100);
            spy();
        }

        /* Menú burger: en escritorio la cabecera baja y deja ver el menú arriba; en móvil se despliega debajo */
        var control = document.querySelector('.nav-control');
        var list = document.querySelector('.nav-list');
        function setMenu(open) {
            control.classList.toggle('active', open);
            html.classList.toggle('nav-open', open);
            if (mq1100.matches) { list.classList.remove('open'); list.style.height = ''; return; }
            if (open) {
                list.classList.add('open');
                var h = list.scrollHeight;
                list.style.height = '0px';
                requestAnimationFrame(function () {
                    list.style.transition = 'height .25s';
                    list.style.height = h + 'px';
                });
            } else if (list.classList.contains('open')) {
                list.style.height = list.scrollHeight + 'px';
                requestAnimationFrame(function () {
                    list.style.transition = 'height .25s';
                    list.style.height = '0px';
                });
                setTimeout(function () { list.classList.remove('open'); list.style.height = ''; list.style.transition = ''; }, 260);
            }
        }
        control.addEventListener('click', function (e) {
            e.preventDefault();
            setMenu(!control.classList.contains('active'));
        });
        mq1100.addEventListener('change', function () { setMenu(false); });

        /* Scroll suave a las anclas (1000 ms, como el tema original) */
        function easeInOut(t) { return t < .5 ? 4 * t * t * t : 1 - Math.pow(-2 * t + 2, 3) / 2; }
        function scrollToY(y) {
            var start = window.scrollY, dist = y - start, t0 = null;
            function step(ts) {
                if (t0 === null) t0 = ts;
                var p = Math.min((ts - t0) / 1000, 1);
                window.scrollTo(0, start + dist * easeInOut(p));
                if (p < 1) requestAnimationFrame(step);
            }
            requestAnimationFrame(step);
        }
        document.querySelectorAll('a[href^="#"]').forEach(function (a) {
            a.addEventListener('click', function (e) {
                if (a === control) return;
                var id = a.getAttribute('href').slice(1);
                e.preventDefault();
                if (control.classList.contains('active')) setMenu(false);
                if (!id) { scrollToY(contentTop()); return; }
                var target = document.getElementById(id);
                if (target) scrollToY(target.getBoundingClientRect().top + window.scrollY - headerHeight());
            });
        });

        /* Resalta en el menú la sección visible */
        var spyItems = Array.prototype.map.call(document.querySelectorAll('.nav-list li[data-section]'), function (li) {
            return { li: li, section: document.getElementById(li.getAttribute('data-section')) };
        });
        function spy() {
            var y = window.scrollY + headerHeight() + 1, current = null;
            spyItems.forEach(function (it) { if (it.section.offsetTop <= y) current = it; });
            if (window.innerHeight + window.scrollY >= document.body.scrollHeight - 2) current = spyItems[spyItems.length - 1];
            spyItems.forEach(function (it) { it.li.classList.toggle('current', it === current); });
        }

        /* Texto que se escribe solo en la cabecera */
        var itext = document.querySelector('.itext-text');
        var phrases = JSON.parse(itext.getAttribute('data-phrases'));
        var pi = 0;
        function typeLoop() {
            setTimeout(function () {
                var current = phrases[pi];
                pi = (pi + 1) % phrases.length;
                var next = phrases[pi];
                var n = current.length;
                (function erase() {
                    if (n > 0) { itext.textContent = current.slice(0, --n); setTimeout(erase, 50); return; }
                    var k = 0;
                    (function type() {
                        if (k < next.length) { itext.textContent = next.slice(0, ++k); setTimeout(type, 50); return; }
                        typeLoop();
                    })();
                })();
            }, 2000);
        }
        typeLoop();

        /* Carrusel con fundido, autoplay cada 6 s, pausa al pasar el ratón y swipe */
        var carousel = document.querySelector('.carousel');
        var slides = carousel.querySelectorAll('.slide');
        var dots = carousel.querySelectorAll('.dots button');
        var currentSlide = 0, timer = null;
        function show(i) {
            slides[currentSlide].classList.remove('active'); dots[currentSlide].classList.remove('active');
            currentSlide = (i + slides.length) % slides.length;
            slides[currentSlide].classList.add('active'); dots[currentSlide].classList.add('active');
        }
        function play() { stop(); timer = setInterval(function () { show(currentSlide + 1); }, 6000); }
        function stop() { if (timer) clearInterval(timer); timer = null; }
        dots.forEach(function (d, i) { d.addEventListener('click', function () { show(i); play(); }); });
        carousel.addEventListener('mouseenter', stop);
        carousel.addEventListener('mouseleave', play);
        var x0 = null;
        carousel.addEventListener('pointerdown', function (e) { x0 = e.clientX; });
        carousel.addEventListener('pointerup', function (e) {
            if (x0 === null) return;
            var dx = e.clientX - x0; x0 = null;
            if (Math.abs(dx) > 40) { show(currentSlide + (dx < 0 ? 1 : -1)); play(); }
        });
        play();

        /* Acordeón de servicios: se abre uno y se cierran los demás */
        var sections = document.querySelectorAll('.acc-section');
        function toggle(sec, open) {
            var content = sec.querySelector('.acc-content');
            sec.classList.toggle('active', open);
            sec.querySelector('.acc-header').setAttribute('aria-expanded', open);
            if (open) {
                content.style.height = content.scrollHeight + 'px';
            } else {
                content.style.height = content.scrollHeight + 'px';
                requestAnimationFrame(function () { content.style.height = '0px'; });
            }
        }
        sections.forEach(function (sec) {
            var content = sec.querySelector('.acc-content');
            content.addEventListener('transitionend', function () {
                if (sec.classList.contains('active')) content.style.height = 'auto';
            });
            sec.querySelector('.acc-header').addEventListener('click', function () {
                var willOpen = !sec.classList.contains('active');
                sections.forEach(function (other) { if (other !== sec && other.classList.contains('active')) toggle(other, false); });
                toggle(sec, willOpen);
            });
        });

        /* Cursor personalizado */
        var cursor = document.querySelector('.cursor');
        window.addEventListener('mousemove', function (e) {
            cursor.style.top = (e.clientY - 10) + 'px';
            cursor.style.left = (e.clientX - 10) + 'px';
            cursor.style.opacity = '1';
        });
        document.addEventListener('mouseleave', function () { cursor.style.opacity = '0'; });
        document.addEventListener('mouseenter', function () { cursor.style.opacity = '1'; });
        document.querySelectorAll('a[href], button, .nav-control').forEach(function (el) {
            el.addEventListener('mouseenter', function () { cursor.style.transform = 'scale(2.5)'; cursor.style.background = '#fff1ea'; });
            el.addEventListener('mouseleave', function () { cursor.style.transform = 'scale(1)'; cursor.style.background = '#0fb6af'; });
        });
        window.addEventListener('mousedown', function () { cursor.style.transform = 'scale(.2)'; });
        window.addEventListener('mouseup', function () { cursor.style.transform = 'scale(1)'; });

        window.addEventListener('scroll', onScroll, { passive: true });
        window.addEventListener('resize', spy);
        onScroll();
    })();
""".trimIndent()

private val headerPhrases = listOf(
    "Que sabe que hay mil millones de verdades.",
    "que sabe que el presente es el futuro.",
    "que cree que las historias son lo único inmortal.",
    "que confía en la música para definir lo indefinible.",
    "que avanza con preguntas.",
    "que trabaja en silencio pero piensa en alto.",
)

private data class Slide(val image: String, val text: String)

private val slides = listOf(
    Slide("$UPLOADS/2023/12/slide01.jpg", "que sabe que en los hogares habitan universos"),
    Slide("$UPLOADS/2023/12/slide02.jpg", "que prefiere las ideas a los productos"),
    Slide("$UPLOADS/2023/12/slide03.jpg", "que cuando habla de presente, está hablando de futuro"),
    Slide("$UPLOADS/2023/12/slide04.jpg", "que busca y aprecia el valor de la transformación"),
)

private data class Work(val title: String, val client: String, val url: String, val image: String, val hoverImage: String)

private val works = listOf(
    Work(
        title = "Cultura de vivir",
        client = "& Concello de A Coruña",
        url = "https://metronoventa.com/es/trabajo/cultura-de-vivir/",
        image = "$UPLOADS/2024/03/Metronoventa_CulturaDeVivir_1a.jpg",
        hoverImage = "$UPLOADS/2024/03/Metronoventa_CulturaDeVivir_3a-1024x683.jpg",
    ),
    Work(
        title = "FIGA",
        client = "& Academia Galega do Audiovisual",
        url = "https://metronoventa.com/es/trabajo/figa-foro-de-la-industria-gallega-del-audiovisual/",
        image = "$UPLOADS/2024/02/Metronoventa_FIGA_16x9.jpg",
        hoverImage = "$UPLOADS/2024/02/Metronoventa_FIGA_4a-1024x683.jpg",
    ),
)

private data class Service(val title: String, val lines: List<String>)

private val services = listOf(
    Service(
        "Cine publicitario",
        listOf(
            "Seducimos al público hablando de películas y no de anuncios. Grandes y pequeñas.",
            "Y para hacerlas nos rodeamos de una buena parte del talento audiovisual en Galicia.",
        ),
    ),
    Service(
        "Redes sociales",
        listOf("Retamos al algoritmo y al usuario. Nos volvemos veloces para producir ideas con agilidad y eficacia que calen en los teléfonos."),
    ),
    Service(
        "Animación",
        listOf("Damos vida a las ideas, porque las marcas están vivas. Dotamos de movimiento a logotipos, iconos o ilustraciones para campañas."),
    ),
    Service(
        "Gráfica y fotografía",
        listOf(
            "Editorial, campañas, material corporativo…",
            "Sesiones en estudio o al aire libre, fotografía de eventos en directo o para campañas medidas al milímetro.",
        ),
    ),
    Service(
        "Eventos",
        listOf("Galas, convenciones, presentaciones de producto, reuniones privadas, aprovechando una inmensa red de contactos de la que hemos sabido rodearnos."),
    ),
    Service(
        "Otros servicios",
        listOf("Campañas pensadas para todos los formatos, para los públicos exactos, entendiendo y haciendo nuestros los objetivos de quien nos las encarga."),
    ),
)

private val menu = listOf("somos" to "Somos", "trabajos" to "Trabajos", "servicios" to "Servicios", "contacto" to "Contacto")

/** Inserta líneas separadas por `<br>`. */
private fun FlowOrPhrasingContent.lines(lines: List<String>) {
    lines.forEachIndexed { i, line ->
        if (i > 0) br
        +line
    }
}

private fun String.jsonString() = "\"" + replace("\\", "\\\\").replace("\"", "\\\"") + "\""

internal fun HTML.m90Page() {
    lang = "es"
    head {
        meta(charset = "utf-8")
        meta(name = "viewport", content = "width=device-width, initial-scale=1")
        meta(name = "robots", content = "noindex, nofollow")
        title("Metronoventa (prueba)")
        link(rel = "preconnect", href = "https://fonts.googleapis.com")
        link(rel = "preconnect", href = "https://fonts.gstatic.com") { attributes["crossorigin"] = "" }
        link(rel = "stylesheet", href = FONTS_URL)
        style { unsafe { raw(m90Styles) } }
        style { unsafe { raw(m90IntroStyles) } }
    }
    body {
        m90Intro()
        header("l-header") {
            id = "page-header"
            div("subheader") {
                div("subheader-h") {
                    div("brand") {
                        a(href = "#", classes = "logo") {
                            attributes["aria-label"] = "Metronoventa"
                            img(src = LOGO_GREEN, alt = "Metronoventa", classes = "green")
                            img(src = LOGO_CREAM, alt = "", classes = "cream")
                        }
                        p("itext") {
                            +"Somos ese tipo de agencia "
                            span("itext-part") {
                                span("itext-text") {
                                    attributes["data-phrases"] = headerPhrases.joinToString(",", "[", "]") { it.jsonString() }
                                    +headerPhrases.first()
                                }
                                i("itext-cursor") {}
                            }
                        }
                    }
                    nav("nav") {
                        a(href = "#", classes = "nav-control") {
                            attributes["aria-label"] = "Menú"
                            span("nav-icon") { span {} }
                        }
                        ul("nav-list") {
                            menu.forEach { (anchor, label) ->
                                li {
                                    attributes["data-section"] = anchor
                                    a(href = "#$anchor") { +label }
                                }
                            }
                            li("langs") {
                                a(href = "https://metronoventa.com/") { +"GL" }
                                a(href = "#", classes = "current") { +"ES" }
                            }
                        }
                    }
                }
            }
        }
        main {
            section("l-section height_auto full_height") {
                id = "intro"
                div("l-section-h") {
                    div("carousel") {
                        div("carousel-stage") {
                            slides.forEachIndexed { i, slide ->
                                div(if (i == 0) "slide active" else "slide") {
                                    img(src = slide.image, alt = "")
                                    div("overlay") {
                                        p {
                                            +"Somos ese tipo de agencia "
                                            span("cabrito") { +slide.text }
                                        }
                                    }
                                }
                            }
                        }
                        div("dots") {
                            slides.indices.forEach { i ->
                                button(classes = if (i == 0) "active" else null) {
                                    attributes["aria-label"] = "Diapositiva ${i + 1}"
                                    span {}
                                }
                            }
                        }
                    }
                }
            }
            section("l-section full_height") {
                id = "somos"
                div("l-section-h") {
                    p("somos-text") {
                        lines(
                            listOf(
                                "Somos Metronoventa.",
                                "Un estudio creativo y una productora de contenidos.",
                                "Una agencia de publicidad eficaz y ágil.",
                                "Somos poetas. Somos soldados.",
                            ),
                        )
                    }
                }
            }
            section("l-section full_height") {
                id = "trabajos"
                div("l-section-h") {
                    div("works") {
                        works.forEach { work ->
                            article("work") {
                                div("work-h") {
                                    a(href = work.url, classes = "post-image") { img(src = work.image, alt = work.title) }
                                    a(href = work.url, classes = "hover-image") {
                                        attributes["tabindex"] = "-1"
                                        attributes["aria-hidden"] = "true"
                                        img(src = work.hoverImage, alt = "")
                                    }
                                    div("meta") {
                                        div("client") {
                                            img(src = LOGO_GREEN, alt = "Metronoventa")
                                            span { +work.client }
                                        }
                                        h2("cabrito") { a(href = work.url) { +work.title } }
                                    }
                                }
                            }
                        }
                    }
                    div("sep-medium") {}
                    div("btn-wrapper") {
                        a(href = "https://metronoventa.com/trabajos", classes = "btn") {
                            span { +"Ver más" }
                            span("icon") { +"+" }
                        }
                    }
                    div("sep-line") {}
                }
            }
            section("l-section full_height") {
                id = "servicios"
                div("l-section-h") {
                    div("accordion") {
                        services.forEach { service ->
                            div("acc-section") {
                                button(classes = "acc-header") {
                                    attributes["aria-expanded"] = "false"
                                    h3 { +service.title }
                                }
                                div("acc-content") {
                                    div("acc-content-h") { p { lines(service.lines) } }
                                }
                            }
                        }
                    }
                }
            }
            section("l-section full_height") {
                id = "contacto"
                div("l-section-h") {
                    div("contact") {
                        div("address") {
                            div {
                                h4 { +"A Coruña" }
                                p { lines(listOf("C/Enrique Mariñas Romero", "32G, 2º", "15009 Matogrande")) }
                                p {
                                    em { +"Teléfono:" }
                                    br
                                    a(href = "tel:34881028577") { strong { +"34 881 028 577" } }
                                }
                                p {
                                    em { +"Email:" }
                                    br
                                    a(href = "mailto:ola@metronoventa.com") { strong { +"ola@metronoventa.com" } }
                                }
                            }
                            div("follow") {
                                p {
                                    em { +"Síguenos en:" }
                                    br
                                    a(href = "https://www.instagram.com/somosmetronoventa/") {
                                        target = "_blank"
                                        rel = "noopener"
                                        strong { +"Instagram" }
                                    }
                                }
                            }
                        }
                        div("maps-col") {
                            div("maps") {
                                a(href = MAPS_URL) {
                                    target = "_blank"
                                    img(src = "$UPLOADS/2023/12/Mapa_2.png", alt = "Mapa de la oficina") {
                                        attributes["width"] = "467"
                                        attributes["height"] = "544"
                                    }
                                }
                                a(href = MAPS_URL) {
                                    target = "_blank"
                                    img(src = "$UPLOADS/2023/12/Mapa_1.png", alt = "Mapa de la zona") {
                                        attributes["width"] = "636"
                                        attributes["height"] = "544"
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        footer("l-footer") {
            section("l-section") {
                div("l-section-h") {
                    p {
                        a(href = "https://metronoventa.com/es/politica-de-privacidad-y-aviso-legal/") {
                            +"Política de privacidad y aviso legal"
                        }
                    }
                }
            }
        }
        a(href = "#", classes = "toplink") {
            title = "Volver arriba"
            attributes["aria-label"] = "Volver arriba"
            unsafe {
                raw("""<svg width="26" height="26" viewBox="0 0 24 24" fill="none" stroke="#fff" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><path d="M7 14.5l5-5 5 5"/></svg>""")
            }
        }
        div("cursor") {}
        script { unsafe { raw(m90IntroScript) } }
        script { unsafe { raw(m90Script) } }
    }
}
