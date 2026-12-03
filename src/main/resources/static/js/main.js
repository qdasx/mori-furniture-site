/* MORI 家具 · 前台脚本 */
(function () {
    "use strict";

    /* 移动端导航开合 */
    window.toggleNav = function () {
        document.getElementById("siteNav").classList.toggle("is-open");
    };

    /* 弹窗开关（咨询表单） */
    window.openModal = function (id) {
        var el = document.getElementById(id);
        if (el) el.hidden = false;
    };

    window.closeModal = function (id) {
        var el = document.getElementById(id);
        if (el) el.hidden = true;
    };

    /* 点击遮罩关闭 */
    document.addEventListener("click", function (e) {
        if (e.target.classList && e.target.classList.contains("modal-mask")) {
            e.target.hidden = true;
        }
    });

    /* Esc 关闭 */
    document.addEventListener("keydown", function (e) {
        if (e.key === "Escape") {
            document.querySelectorAll(".modal-mask").forEach(function (m) {
                m.hidden = true;
            });
            var consultPanel = document.getElementById("floatConsultPanel");
            if (consultPanel) {
                consultPanel.classList.remove("is-open");
            }
        }
    });

    /* 全站悬浮咨询按钮 */
    function setupFloatConsult() {
        var consultBtn = document.getElementById("floatConsultBtn");
        var consultPanel = document.getElementById("floatConsultPanel");
        var consultClose = document.getElementById("floatConsultClose");
        if (consultBtn && consultPanel) {
            // 防止重复绑定
            if (consultBtn.dataset.floatBound) {
                return;
            }
            consultBtn.dataset.floatBound = "1";
            consultBtn.addEventListener("click", function (e) {
                e.stopPropagation();
                consultPanel.classList.toggle("is-open");
            });
        }
        if (consultClose && consultPanel) {
            if (consultClose.dataset.floatBound) {
                return;
            }
            consultClose.dataset.floatBound = "1";
            consultClose.addEventListener("click", function (e) {
                e.stopPropagation();
                consultPanel.classList.remove("is-open");
            });
        }
        // 点击面板外关闭
        document.addEventListener("click", function (e) {
            var cp = document.getElementById("floatConsultPanel");
            if (!cp || !cp.classList.contains("is-open")) {
                return;
            }
            var cw = document.getElementById("floatConsult");
            var target = e.target;
            if (cw && !cw.contains(target)) {
                cp.classList.remove("is-open");
            }
        }, { once: false });
    }

    if (document.readyState === "loading") {
        document.addEventListener("DOMContentLoaded", setupFloatConsult);
    } else {
        setupFloatConsult();
    }
})();