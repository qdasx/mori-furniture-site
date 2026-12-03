/* MORI 家具 · 后台脚本 */
(function () {
    "use strict";

    /* 删除前确认 */
    window.confirmDelete = function (msg) {
        return window.confirm(msg || "确定删除？");
    };

    /* 选择本地文件后，在 <img> 里实时预览 */
    window.previewFile = function (input, imgId) {
        var img = document.getElementById(imgId);
        if (!img || !input.files || !input.files[0]) return;
        var reader = new FileReader();
        reader.onload = function (e) {
            img.src = e.target.result;
        };
        reader.readAsDataURL(input.files[0]);
    };

    /* 输入图片 URL 后，在 <img> 里实时预览 */
    window.previewUrl = function (input, imgId) {
        var img = document.getElementById(imgId);
        if (!img || !input.value || input.value.trim() === "") return;
        img.src = input.value.trim();
    };
})();