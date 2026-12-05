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
