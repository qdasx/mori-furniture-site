/* MORI home · immersive layer
   Preloader, custom cursor, split-text, scroll reveals, parallax, tilt,
   magnetic buttons and the interactive 3D chair. */
(function () {
    "use strict";

    var doc = document;
    var root = doc.documentElement;
    var reduce = window.matchMedia("(prefers-reduced-motion: reduce)").matches;
    var finePointer = window.matchMedia("(pointer: fine)").matches;

    root.classList.add("js");

    function ready(fn) {
        if (doc.readyState !== "loading") {
            fn();
        } else {
            doc.addEventListener("DOMContentLoaded", fn);
        }
    }

    ready(function () {
        initLoader();
        initProgress();
        initCursor();
        initSplit();
        initReveal();
        initParallax();
        initTilt();
        initMagnetic();
        initNomaEnquiry();
        initHeader();
        initTransitions();
        initFeedback();
        initChair();
        window.__moriImmersive = true;
    });

    /* ------------------------------------------------------------ preloader */
    function initLoader() {
        var loader = doc.getElementById("moriLoader");
        if (!loader) {
            root.classList.add("is-ready");
            return;
        }
        var countEl = loader.querySelector("[data-count]");
        var lineEl = loader.querySelector(".mori-loader-line i");
        var finished = false;

        function finish() {
            if (finished) {
                return;
            }
            finished = true;
            if (lineEl) {
                lineEl.style.transform = "scaleX(1)";
            }
            setTimeout(function () {
                loader.classList.add("is-done");
                root.classList.add("is-ready");
                setTimeout(function () {
                    if (loader.parentNode) {
                        loader.parentNode.removeChild(loader);
                    }
                }, 1200);
            }, reduce ? 0 : 240);
        }

        if (reduce) {
            if (countEl) {
                countEl.textContent = "100";
            }
            finish();
            return;
        }

        var start = performance.now();
        var duration = 1050;

        function tick(now) {
            var p = Math.min(1, (now - start) / duration);
            var eased = 1 - Math.pow(1 - p, 3);
            if (countEl) {
                countEl.textContent = String(Math.round(eased * 100)).padStart(3, "0");
            }
            if (lineEl) {
                lineEl.style.transform = "scaleX(" + eased + ")";
            }
            if (p < 1) {
                requestAnimationFrame(tick);
            } else {
                finish();
            }
        }

        requestAnimationFrame(tick);
        setTimeout(finish, 4200);
    }

    /* ------------------------------------------------------------- progress */
    function initProgress() {
        var bar = doc.querySelector(".v2-progress i");
        if (!bar) {
            return;
        }
        var ticking = false;

        function update() {
            var h = root.scrollHeight - window.innerHeight;
            var p = h > 0 ? Math.min(1, Math.max(0, window.scrollY / h)) : 0;
            bar.style.transform = "scaleX(" + p + ")";
            ticking = false;
        }

        window.addEventListener("scroll", function () {
            if (!ticking) {
                ticking = true;
                requestAnimationFrame(update);
            }
        }, { passive: true });
        update();
    }

    /* --------------------------------------------------------------- cursor */
    function initCursor() {
        if (!finePointer || reduce) {
            return;
        }
        var dot = doc.createElement("div");
        var ring = doc.createElement("div");
        dot.className = "v2-cursor-dot";
        ring.className = "v2-cursor-ring";
        doc.body.appendChild(dot);
        doc.body.appendChild(ring);
        root.classList.add("has-cursor");

        var mx = window.innerWidth / 2;
        var my = window.innerHeight / 2;
        var dx = mx, dy = my, rx = mx, ry = my;

        window.addEventListener("mousemove", function (e) {
            mx = e.clientX;
            my = e.clientY;
        }, { passive: true });

        function loop() {
            dx += (mx - dx) * 0.35;
            dy += (my - dy) * 0.35;
            rx += (mx - rx) * 0.16;
            ry += (my - ry) * 0.16;
            dot.style.transform = "translate3d(" + dx + "px," + dy + "px,0)";
            ring.style.transform = "translate3d(" + rx + "px," + ry + "px,0)";
            requestAnimationFrame(loop);
        }
        requestAnimationFrame(loop);

        var hoverSelector = "a,button,[data-cursor]";
        doc.addEventListener("mouseover", function (e) {
            var t = e.target.closest ? e.target.closest(hoverSelector) : null;
            if (t) {
                root.classList.add("cursor-hover");
            }
        });
        doc.addEventListener("mouseout", function (e) {
            var t = e.target.closest ? e.target.closest(hoverSelector) : null;
            if (t) {
                root.classList.remove("cursor-hover");
            }
        });
        doc.addEventListener("mouseleave", function () {
            dot.style.opacity = "0";
            ring.style.opacity = "0";
        });
        doc.addEventListener("mouseenter", function () {
            dot.style.opacity = "";
            ring.style.opacity = "";
        });
    }

    /* ----------------------------------------------------------- split text */
    function initSplit() {
        doc.querySelectorAll("[data-split]").forEach(function (el) {
            var index = 0;
            el.querySelectorAll(".v2-line").forEach(function (line) {
                var text = line.textContent;
                line.textContent = "";
                for (var i = 0; i < text.length; i++) {
                    var ch = text.charAt(i);
                    var span = doc.createElement("span");
                    span.className = "v2-char";
                    span.style.setProperty("--i", index++);
                    span.textContent = ch === " " ? "\u00a0" : ch;
                    line.appendChild(span);
                }
            });
        });
    }

    /* --------------------------------------------------------------- reveal */
    function initReveal() {
        var items = doc.querySelectorAll("[data-reveal]");
        if (!items.length) {
            return;
        }
        if (!("IntersectionObserver" in window)) {
            items.forEach(function (el) {
                el.classList.add("is-in");
            });
            return;
        }
        var io = new IntersectionObserver(function (entries) {
            entries.forEach(function (entry) {
                if (entry.isIntersecting) {
                    entry.target.classList.add("is-in");
                    io.unobserve(entry.target);
                }
            });
        }, { threshold: 0.12, rootMargin: "0px 0px -8% 0px" });

        items.forEach(function (el, i) {
            if (!el.style.getPropertyValue("--d")) {
                el.style.setProperty("--d", (i % 6) * 70 + "ms");
            }
            io.observe(el);
        });
    }

    /* ------------------------------------------------------------- parallax */
    function initParallax() {
        var hosts = doc.querySelectorAll("[data-parallax]");
        if (!hosts.length) {
            return;
        }
        var items = [];
        hosts.forEach(function (host) {
            var speed = parseFloat(host.getAttribute("data-parallax")) || 0.08;
            host.querySelectorAll("img").forEach(function (img) {
                items.push({ el: img, host: host, speed: speed });
            });
        });
        if (!items.length) {
            return;
        }
        if (reduce) {
            items.forEach(function (item) {
                item.el.style.transform = "scale(1.04)";
            });
            return;
        }

        var ticking = false;

        function update() {
            var vh = window.innerHeight;
            items.forEach(function (item) {
                var r = item.host.getBoundingClientRect();
                if (r.bottom < -120 || r.top > vh + 120) {
                    return;
                }
                var mid = r.top + r.height / 2;
                var offset = (mid - vh / 2) / vh;
                var y = offset * item.speed * 180;
                item.el.style.transform = "translate3d(0," + y.toFixed(2) + "px,0) scale(1.12)";
            });
            ticking = false;
        }

        window.addEventListener("scroll", function () {
            if (!ticking) {
                ticking = true;
                requestAnimationFrame(update);
            }
        }, { passive: true });
        window.addEventListener("resize", update);
        update();
    }

    /* ----------------------------------------------------------------- tilt */
    function initTilt() {
        if (reduce || !finePointer) {
            return;
        }
        doc.querySelectorAll(".v2-cat, .v2-product").forEach(function (card) {
            var inner = card.querySelector(".v2-cat-photo, .v2-product-photo");
            if (!inner) {
                return;
            }
            var raf = null;
            var tx = 0, ty = 0, tz = 1;

            function apply() {
                inner.style.transform = "perspective(900px) rotateX(" + tx.toFixed(2) +
                    "deg) rotateY(" + ty.toFixed(2) + "deg) scale(" + tz + ")";
                raf = null;
            }

            card.addEventListener("mousemove", function (e) {
                var r = card.getBoundingClientRect();
                var px = (e.clientX - r.left) / r.width - 0.5;
                var py = (e.clientY - r.top) / r.height - 0.5;
                tx = py * -7;
                ty = px * 9;
                tz = 1.03;
                if (!raf) {
                    raf = requestAnimationFrame(apply);
                }
            });
            card.addEventListener("mouseleave", function () {
                tx = 0;
                ty = 0;
                tz = 1;
                if (!raf) {
                    raf = requestAnimationFrame(apply);
                }
            });
        });
    }

    /* ------------------------------------------------------------- magnetic */
    function initMagnetic() {
        if (reduce || !finePointer) {
            return;
        }
        doc.querySelectorAll(".v2-hero-cta, .v2-showcase .v2-btn, .v2-inspire .v2-btn").forEach(function (el) {
            var raf = null;
            var tx = 0, ty = 0, cx = 0, cy = 0;

            function apply() {
                cx += (tx - cx) * 0.22;
                cy += (ty - cy) * 0.22;
                el.style.transform = "translate3d(" + cx.toFixed(2) + "px," + cy.toFixed(2) + "px,0)";
                if (Math.abs(tx - cx) > 0.2 || Math.abs(ty - cy) > 0.2) {
                    raf = requestAnimationFrame(apply);
                } else {
                    raf = null;
                }
            }

            el.addEventListener("mousemove", function (e) {
                var r = el.getBoundingClientRect();
                tx = (e.clientX - (r.left + r.width / 2)) * 0.18;
                ty = (e.clientY - (r.top + r.height / 2)) * 0.28;
                if (!raf) {
                    raf = requestAnimationFrame(apply);
                }
            });
            el.addEventListener("mouseleave", function () {
                tx = 0;
                ty = 0;
                if (!raf) {
                    raf = requestAnimationFrame(apply);
                }
            });
        });
    }

    /* --------------------------------------------------------- Noma enquiry */
    function initNomaEnquiry() {
        var modal = doc.getElementById("nomaModal");
        var trigger = doc.getElementById("nomaEnquire");
        var configEl = doc.getElementById("nomaConfig");
        var messageEl = doc.getElementById("nomaMessage");
        if (!modal || !trigger) {
            return;
        }

        var state = {
            fabricName: "Sand fabric",
            woodName: "Oak wood",
            fabric: "#e8e0d2",
            wood: "#a9744f"
        };

        function labelOf(btn) {
            return (btn.getAttribute("aria-label") || "").replace(/\s+(fabric|wood)$/i, "");
        }

        function sync() {
            window.__nomaSelection = { fabric: state.fabric, wood: state.wood };
            var text = state.fabricName + " · " + state.woodName;
            if (configEl) {
                configEl.textContent = text;
            }
            if (messageEl) {
                messageEl.value = "Configuration: " + text;
            }
        }

        doc.querySelectorAll("[data-fabric]").forEach(function (btn) {
            btn.addEventListener("click", function () {
                state.fabricName = labelOf(btn);
                state.fabric = btn.getAttribute("data-fabric");
                sync();
            });
        });
        doc.querySelectorAll("[data-wood]").forEach(function (btn) {
            btn.addEventListener("click", function () {
                state.woodName = labelOf(btn);
                state.wood = btn.getAttribute("data-wood");
                sync();
            });
        });

        sync();

        trigger.addEventListener("click", function () {
            sync();
            modal.hidden = false;
            var first = modal.querySelector("input[name='name']");
            if (first) {
                setTimeout(function () { first.focus(); }, 60);
            }
        });
    }

    /* ------------------------------------------------------- sticky nav/top */
    function initHeader() {
        var header = doc.querySelector(".home-v2 .site-header");
        var toTop = doc.getElementById("v2ToTop");
        var lastY = window.scrollY;
        var ticking = false;

        function update() {
            var y = window.scrollY;
            if (header) {
                if (y > lastY && y > 260) {
                    header.classList.add("is-hidden");
                } else {
                    header.classList.remove("is-hidden");
                }
            }
            if (toTop) {
                if (y > 700) {
                    toTop.classList.add("is-visible");
                } else {
                    toTop.classList.remove("is-visible");
                }
            }
            lastY = y;
            ticking = false;
        }

        window.addEventListener("scroll", function () {
            if (!ticking) {
                ticking = true;
                requestAnimationFrame(update);
            }
        }, { passive: true });

        if (toTop) {
            toTop.addEventListener("click", function () {
                window.scrollTo({ top: 0, behavior: reduce ? "auto" : "smooth" });
            });
        }
        update();
    }

    /* ------------------------------------------- page transitions / prefetch */
    function initTransitions() {
        if (reduce) {
            return;
        }
        doc.addEventListener("click", function (e) {
            if (e.defaultPrevented || e.button !== 0 || e.metaKey || e.ctrlKey || e.shiftKey || e.altKey) {
                return;
            }
            var a = e.target.closest ? e.target.closest("a[href]") : null;
            if (!a) {
                return;
            }
            var href = a.getAttribute("href");
            if (!href || href.charAt(0) === "#" || a.target === "_blank" || a.hasAttribute("download")) {
                return;
            }
            if (/^(mailto:|tel:|javascript:)/i.test(href)) {
                return;
            }
            var url;
            try {
                url = new URL(a.href, location.href);
            } catch (err) {
                return;
            }
            if (url.origin !== location.origin) {
                return;
            }
            if (url.pathname === location.pathname && url.search === location.search) {
                return;
            }
            e.preventDefault();
            root.classList.add("is-leaving");
            setTimeout(function () { location.href = a.href; }, 240);
        });

        doc.addEventListener("mouseover", function (e) {
            var a = e.target.closest ? e.target.closest("a[href]") : null;
            if (!a || a.dataset.prefetched) {
                return;
            }
            var url;
            try {
                url = new URL(a.href, location.href);
            } catch (err) {
                return;
            }
            if (url.origin !== location.origin || url.pathname === location.pathname) {
                return;
            }
            a.dataset.prefetched = "1";
            var link = doc.createElement("link");
            link.rel = "prefetch";
            link.href = a.href;
            doc.head.appendChild(link);
        });
    }

    /* ---------------------------------------------------------- form success */
    function initFeedback() {
        if (!/[?&]ok=1/.test(location.search)) {
            return;
        }
        var toast = doc.getElementById("shareToast");
        if (toast) {
            toast.textContent = "Enquiry sent — we'll reply within one business day.";
            toast.classList.add("is-visible");
            setTimeout(function () { toast.classList.remove("is-visible"); }, 4200);
        }
        if (window.history && history.replaceState) {
            try {
                history.replaceState(null, "", location.pathname + location.hash);
            } catch (err) { /* ignore */ }
        }
    }

    /* ------------------------------------------------------------ 3D chair */
    function initChair() {
        var stage = doc.getElementById("chairStage");
        var canvas = doc.getElementById("chair3d");
        if (!stage || !canvas) {
            return;
        }
        if (window.THREE) {
            buildChair(stage, canvas);
            return;
        }

        var started = false;
        var src = stage.getAttribute("data-three-src") || "/js/vendor/three.min.js";

        function boot() {
            if (started) {
                return;
            }
            started = true;
            var script = doc.createElement("script");
            script.src = src;
            script.onload = function () {
                buildChair(stage, canvas);
            };
            script.onerror = function () {
                var fallback = stage.querySelector(".v2-stage-fallback");
                if (fallback) {
                    fallback.style.opacity = "1";
                }
            };
            doc.body.appendChild(script);
        }

        if ("IntersectionObserver" in window) {
            var loader = new IntersectionObserver(function (entries) {
                entries.forEach(function (entry) {
                    if (entry.isIntersecting) {
                        loader.disconnect();
                        boot();
                    }
                });
            }, { rootMargin: "600px 0px" });
            loader.observe(stage);
        } else {
            boot();
        }
    }

    function buildChair(stage, canvas) {
        var fallback = stage.querySelector(".v2-stage-fallback");
        var THREE = window.THREE;
        if (!THREE) {
            if (fallback) {
                fallback.style.opacity = "1";
            }
            return;
        }

        var renderer;
        try {
            renderer = new THREE.WebGLRenderer({
                canvas: canvas,
                antialias: true,
                alpha: true,
                powerPreference: "high-performance"
            });
        } catch (err) {
            if (fallback) {
                fallback.style.opacity = "1";
            }
            return;
        }

        var dprCap = window.innerWidth < 760 ? 1.5 : 2;
        renderer.setPixelRatio(Math.min(window.devicePixelRatio || 1, dprCap));
        renderer.setClearColor(0x000000, 0);
        renderer.shadowMap.enabled = true;
        renderer.shadowMap.type = THREE.PCFSoftShadowMap;
        renderer.toneMapping = THREE.ACESFilmicToneMapping;
        renderer.toneMappingExposure = 1.06;
        if ("outputColorSpace" in renderer && THREE.SRGBColorSpace) {
            renderer.outputColorSpace = THREE.SRGBColorSpace;
        }

        var scene = new THREE.Scene();
        var camera = new THREE.PerspectiveCamera(30, 1, 0.1, 100);

        scene.add(new THREE.HemisphereLight(0xfff3e2, 0x6a5844, 0.9));

        var key = new THREE.DirectionalLight(0xffe6c7, 2.5);
        key.position.set(4.5, 7, 5);
        key.castShadow = true;
        key.shadow.mapSize.set(1024, 1024);
        key.shadow.camera.near = 1;
        key.shadow.camera.far = 20;
        key.shadow.camera.left = -5;
        key.shadow.camera.right = 5;
        key.shadow.camera.top = 5;
        key.shadow.camera.bottom = -5;
        key.shadow.bias = -0.0005;
        scene.add(key);

        var fill = new THREE.DirectionalLight(0xcfe0ff, 0.75);
        fill.position.set(-6, 4, -3);
        scene.add(fill);

        var rim = new THREE.DirectionalLight(0xffd3a0, 1.35);
        rim.position.set(-2, 3, -7);
        scene.add(rim);

        var selection = window.__nomaSelection || {};
        var targetWood = new THREE.Color(selection.wood || 0xa9744f);
        var targetFabric = new THREE.Color(selection.fabric || 0xe8e0d2);
        var woodMat = new THREE.MeshStandardMaterial({ color: targetWood.clone(), roughness: 0.55, metalness: 0.04 });
        var fabricMat = new THREE.MeshStandardMaterial({ color: targetFabric.clone(), roughness: 0.95, metalness: 0 });

        var floor = new THREE.Mesh(new THREE.PlaneGeometry(30, 30), new THREE.ShadowMaterial({ opacity: 0.16 }));
        floor.rotation.x = -Math.PI / 2;
        floor.position.y = -0.002;
        floor.receiveShadow = true;
        scene.add(floor);

        var chair = new THREE.Group();
        scene.add(chair);

        function roundedBox(w, h, d, r) {
            r = Math.min(r, w / 2, h / 2);
            var shape = new THREE.Shape();
            var x = -w / 2;
            var y = -h / 2;
            shape.moveTo(x + r, y);
            shape.lineTo(x + w - r, y);
            shape.quadraticCurveTo(x + w, y, x + w, y + r);
            shape.lineTo(x + w, y + h - r);
            shape.quadraticCurveTo(x + w, y + h, x + w - r, y + h);
            shape.lineTo(x + r, y + h);
            shape.quadraticCurveTo(x, y + h, x, y + h - r);
            shape.lineTo(x, y + r);
            shape.quadraticCurveTo(x, y, x + r, y);
            var geo = new THREE.ExtrudeGeometry(shape, {
                depth: d,
                bevelEnabled: true,
                bevelThickness: Math.min(r, 0.08),
                bevelSize: Math.min(r, 0.08),
                bevelSegments: 4,
                steps: 1,
                curveSegments: 14
            });
            geo.center();
            return geo;
        }

        function addPart(geo, mat, x, y, z, rx, ry, rz) {
            var mesh = new THREE.Mesh(geo, mat);
            mesh.position.set(x, y, z);
            if (rx) { mesh.rotation.x = rx; }
            if (ry) { mesh.rotation.y = ry; }
            if (rz) { mesh.rotation.z = rz; }
            mesh.castShadow = true;
            mesh.receiveShadow = true;
            chair.add(mesh);
            return mesh;
        }

        var legGeo = new THREE.CylinderGeometry(0.05, 0.065, 1.02, 18);
        addPart(legGeo, woodMat, -0.8, 0.51, 0.62, 0, 0, 0.05);
        addPart(legGeo, woodMat, 0.8, 0.51, 0.62, 0, 0, -0.05);
        addPart(legGeo, woodMat, -0.8, 0.51, -0.62, 0, 0, 0.05);
        addPart(legGeo, woodMat, 0.8, 0.51, -0.62, 0, 0, -0.05);

        addPart(roundedBox(1.94, 0.16, 1.72, 0.07), woodMat, 0, 1.03, 0);
        addPart(roundedBox(1.72, 0.34, 1.55, 0.14), fabricMat, 0, 1.27, 0.02);

        addPart(roundedBox(1.9, 1.55, 0.16, 0.07), woodMat, 0, 1.95, -0.78, -0.16, 0, 0);
        addPart(roundedBox(1.66, 1.32, 0.2, 0.14), fabricMat, 0, 1.9, -0.64, -0.16, 0, 0);

        var armGeo = roundedBox(0.13, 0.13, 1.62, 0.05);
        addPart(armGeo, woodMat, -0.98, 1.68, 0.02);
        addPart(armGeo, woodMat, 0.98, 1.68, 0.02);

        var supportGeo = new THREE.CylinderGeometry(0.045, 0.05, 0.62, 14);
        addPart(supportGeo, woodMat, -0.98, 1.36, 0.66);
        addPart(supportGeo, woodMat, 0.98, 1.36, 0.66);
        addPart(supportGeo, woodMat, -0.98, 1.36, -0.62);
        addPart(supportGeo, woodMat, 0.98, 1.36, -0.62);

        addPart(roundedBox(1.86, 0.1, 0.12, 0.04), woodMat, 0, 0.98, 0.82);

        /* interaction */
        var spin = -0.42;
        var spinVel = 0;
        var tiltX = 0;
        var curSpin = spin;
        var curTilt = 0;
        var dragging = false;
        var lastX = 0;
        var lastY = 0;
        var mouseX = 0;
        var mouseY = 0;
        var inView = true;
        var resizeObserver = null;

        function pointerDown(e) {
            dragging = true;
            stage.classList.add("is-dragging");
            lastX = e.clientX;
            lastY = e.clientY;
            spinVel = 0;
            if (stage.setPointerCapture) {
                try { stage.setPointerCapture(e.pointerId); } catch (err) { /* ignore */ }
            }
        }

        function pointerMove(e) {
            if (dragging) {
                var dx = e.clientX - lastX;
                var dy = e.clientY - lastY;
                lastX = e.clientX;
                lastY = e.clientY;
                spin += dx * 0.008;
                spinVel = dx * 0.008;
                tiltX = Math.max(-0.32, Math.min(0.32, tiltX + dy * 0.003));
            } else {
                var r = stage.getBoundingClientRect();
                if (e.clientX >= r.left && e.clientX <= r.right && e.clientY >= r.top && e.clientY <= r.bottom) {
                    mouseX = (e.clientX - r.left) / r.width - 0.5;
                    mouseY = (e.clientY - r.top) / r.height - 0.5;
                } else {
                    mouseX = 0;
                    mouseY = 0;
                }
            }
        }

        function pointerUp() {
            dragging = false;
            stage.classList.remove("is-dragging");
        }

        stage.addEventListener("pointerdown", pointerDown);
        window.addEventListener("pointermove", pointerMove, { passive: true });
        window.addEventListener("pointerup", pointerUp);
        stage.addEventListener("pointerleave", function () {
            if (!dragging) {
                mouseX = 0;
                mouseY = 0;
            }
        });

        /* swatches */
        function setActive(btn) {
            var group = btn.closest(".v2-swatch-group");
            if (group) {
                group.querySelectorAll(".v2-swatch").forEach(function (b) {
                    b.classList.remove("is-active");
                });
            }
            btn.classList.add("is-active");
        }

        doc.querySelectorAll("[data-fabric]").forEach(function (btn) {
            btn.addEventListener("click", function () {
                targetFabric.set(btn.getAttribute("data-fabric"));
                setActive(btn);
            });
        });
        doc.querySelectorAll("[data-wood]").forEach(function (btn) {
            btn.addEventListener("click", function () {
                targetWood.set(btn.getAttribute("data-wood"));
                setActive(btn);
            });
        });

        /* sizing */
        function resize() {
            var w = stage.clientWidth;
            var h = stage.clientHeight;
            if (!w || !h) {
                return;
            }
            renderer.setSize(w, h, false);
            var aspect = w / h;
            camera.aspect = aspect;
            var dist = aspect < 1 ? 8.4 : 7.0;
            camera.position.set(dist * 0.54, 2.85, dist * 0.82);
            camera.lookAt(0, 1.28, 0);
            camera.updateProjectionMatrix();
        }

        if (window.ResizeObserver) {
            resizeObserver = new ResizeObserver(resize);
            resizeObserver.observe(stage);
        } else {
            window.addEventListener("resize", resize);
        }
        resize();

        if ("IntersectionObserver" in window) {
            var io = new IntersectionObserver(function (entries) {
                entries.forEach(function (entry) {
                    inView = entry.isIntersecting;
                });
            }, { threshold: 0.05 });
            io.observe(stage);
        }

        /* render loop */
        var clock = new THREE.Clock();

        function animate() {
            requestAnimationFrame(animate);
            if (!inView || doc.hidden) {
                clock.getDelta();
                return;
            }
            var dt = Math.min(clock.getDelta(), 0.05);
            var t = clock.elapsedTime;

            if (!dragging) {
                spin += spinVel;
                spinVel *= 0.94;
                spin += dt * 0.12;
            }

            var aimY = spin + (dragging ? 0 : mouseX * 0.28);
            var aimX = tiltX + (dragging ? 0 : mouseY * 0.12);

            curSpin += (aimY - curSpin) * 0.08;
            curTilt += (aimX - curTilt) * 0.08;

            chair.rotation.y = curSpin;
            chair.rotation.x = curTilt;
            chair.position.y = Math.sin(t * 0.9) * 0.025;

            woodMat.color.lerp(targetWood, 0.09);
            fabricMat.color.lerp(targetFabric, 0.09);

            renderer.render(scene, camera);

            if (fallback && fallback.style.opacity !== "0") {
                fallback.style.opacity = "0";
            }
        }

        animate();
    }
})();
