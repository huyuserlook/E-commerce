// ============================================================
//  app.js — E-Commerce Demo
// ============================================================

document.addEventListener("DOMContentLoaded", () => {

    // ── 1. Auto-dismiss flash alerts ──────────────────────────
    document.querySelectorAll(".alert").forEach((alert) => {
        setTimeout(() => alert.classList.add("fade"), 2500);
    });

    // ── 2. Cart UI ────────────────────────────────────────────
    CartUI.init();
});


// ============================================================
//  CartUI — quản lý badge, popup, toast
// ============================================================
const CartUI = (() => {

    // Các element
    const badge      = () => document.getElementById("cartBadge");
    const popup      = () => document.getElementById("cartPopup");
    const popupItems = () => document.getElementById("popupItems");
    const popupEmpty = () => document.getElementById("popupEmpty");
    const popupFooter= () => document.getElementById("popupFooter");
    const popupCount = () => document.getElementById("popupItemCount");
    const popupTotal = () => document.getElementById("popupTotal");
    const wrap       = () => document.getElementById("cartIconWrap");
    const toast      = () => document.getElementById("cartToast");
    const toastImg   = () => document.getElementById("cartToastImg");
    const toastName  = () => document.getElementById("cartToastName");
    const toastPrice = () => document.getElementById("cartToastPrice");

    let _toastTimer = null;
    let _pollTimer  = null;
    let _lastCount  = null;  // theo dõi thay đổi số lượng

    // ── Format tiền VND ──────────────────────────────────────
    function fmt(num) {
        return Number(num).toLocaleString("vi-VN") + "đ";
    }

    // ── Fetch giỏ hàng từ API ─────────────────────────────────
    async function fetchCart() {
        try {
            const res = await fetch("/api/cart/summary", { credentials: "same-origin" });
            if (!res.ok) return null;
            return await res.json();
        } catch (e) {
            return null;
        }
    }

    // ── Cập nhật badge số lượng ───────────────────────────────
    function updateBadge(count) {
        const el = badge();
        if (!el) return;

        if (count > 0) {
            const changed = _lastCount !== null && count !== _lastCount;
            el.textContent = count > 99 ? "99+" : count;
            el.style.display = "flex";
            if (changed) {
                el.classList.remove("cart-badge--bump");
                void el.offsetWidth; // reflow để restart animation
                el.classList.add("cart-badge--bump");
            }
        } else {
            el.style.display = "none";
        }
        _lastCount = count;
    }

    // ── Render nội dung popup ─────────────────────────────────
    function renderPopup(cart) {
        const itemsEl  = popupItems();
        const emptyEl  = popupEmpty();
        const footerEl = popupFooter();
        const countEl  = popupCount();
        const totalEl  = popupTotal();
        if (!itemsEl) return;

        const items = cart.items || [];

        if (items.length === 0) {
            itemsEl.innerHTML = "";
            emptyEl && (emptyEl.style.display = "block");
            footerEl && (footerEl.style.display = "none");
            if (countEl) countEl.textContent = "Trống";
        } else {
            emptyEl && (emptyEl.style.display = "none");
            footerEl && (footerEl.style.display = "block");
            if (countEl) countEl.textContent = items.length + " sản phẩm";
            if (totalEl) totalEl.textContent = fmt(cart.totalPrice || 0);

            // Chỉ render tối đa 5 item trong popup
            const visible = items.slice(0, 5);
            itemsEl.innerHTML = visible.map(item => `
                <div class="popup-item">
                    <img class="popup-item__img"
                         src="${item.productImage || '/img/placeholder-product.svg'}"
                         alt="${item.productName || ''}"
                         onerror="this.src='/img/placeholder-product.svg'">
                    <div class="popup-item__info">
                        <div class="popup-item__name">${item.productName || 'Sản phẩm'}</div>
                        <div class="popup-item__meta">SL: ${item.quantity}</div>
                    </div>
                    <div class="popup-item__price">${fmt(item.totalPrice || 0)}</div>
                </div>
            `).join("");

            if (items.length > 5) {
                itemsEl.innerHTML += `
                    <div class="text-center py-2">
                        <small class="text-muted">+${items.length - 5} sản phẩm khác</small>
                    </div>`;
            }
        }
    }

    // ── Hiện toast khi thêm sản phẩm ─────────────────────────
    function showToast(item) {
        const t = toast();
        if (!t || !item) return;

        const img   = toastImg();
        const name  = toastName();
        const price = toastPrice();

        if (img)   img.src = item.productImage || '/img/placeholder-product.svg';
        if (name)  name.textContent = item.productName || 'Sản phẩm';
        if (price) price.textContent = fmt(item.unitPrice || 0) + " × " + item.quantity;

        t.classList.add("toast-show");
        clearTimeout(_toastTimer);
        _toastTimer = setTimeout(() => hideToast(), 3500);
    }

    function hideToast() {
        const t = toast();
        if (t) t.classList.remove("toast-show");
    }

    // ── Refresh giỏ hàng (gọi sau mọi thao tác) ──────────────
    async function refresh(showToastForItem = null) {
        const cart = await fetchCart();
        if (!cart) return;

        updateBadge(cart.totalItems || 0);
        renderPopup(cart);

        if (showToastForItem) {
            showToast(showToastForItem);
        }
    }

    // ── Toggle popup khi hover/click ──────────────────────────
    function bindPopupToggle() {
        const w = wrap();
        if (!w) return;

        // Desktop: hover
        w.addEventListener("mouseenter", () => {
            const p = popup();
            if (p) p.classList.add("is-open");
        });
        w.addEventListener("mouseleave", () => {
            const p = popup();
            if (p) p.classList.remove("is-open");
        });

        // Mobile: click icon
        const btn = document.getElementById("cartIconBtn");
        if (btn) {
            btn.addEventListener("click", (e) => {
                // Nếu màn hình nhỏ → click mở/đóng popup thay vì navigate
                if (window.innerWidth < 992) {
                    e.preventDefault();
                    const p = popup();
                    if (p) p.classList.toggle("is-open");
                }
            });
        }

        // Đóng popup khi click ngoài
        document.addEventListener("click", (e) => {
            const w2 = wrap();
            if (w2 && !w2.contains(e.target)) {
                const p = popup();
                if (p) p.classList.remove("is-open");
            }
        });
    }

    function bindAddToCartForms() {
        document.querySelectorAll('form[action*="/cart/add"]').forEach(form => {
            form.addEventListener("submit", async (e) => {
                e.preventDefault();

                const data     = new FormData(form);
                const productId = data.get("productId");
                const quantity  = parseInt(data.get("quantity") || "1");

                // Disable nút tránh double submit
                const submitBtn = form.querySelector('[type="submit"]');
                if (submitBtn) {
                    submitBtn.disabled = true;
                    submitBtn._origHtml = submitBtn.innerHTML;
                    submitBtn.innerHTML =
                        '<span class="spinner-border spinner-border-sm me-2"></span>Đang thêm...';
                }

                try {
                    // Gọi API JSON thay vì form submit redirect
                    const res = await fetch(
                        `/api/cart/add?productId=${productId}&quantity=${quantity}`,
                        { method: "POST", credentials: "same-origin" }
                    );

                    if (res.status === 401) {
                        // Chưa đăng nhập → redirect login
                        window.location.href = "/login";
                        return;
                    }

                    if (!res.ok) throw new Error("Server error");

                    const cart = await res.json();
                    updateBadge(cart.totalItems || 0);
                    renderPopup(cart);

                    // Tìm item vừa thêm để show toast
                    const addedItem = (cart.items || []).find(
                        i => String(i.productId) === String(productId)
                    );
                    if (addedItem) showToast(addedItem);

                } catch (err) {
                    console.error("Lỗi thêm giỏ hàng:", err);
                    // Fallback: submit form bình thường
                    form.removeEventListener("submit", arguments.callee);
                    form.submit();
                } finally {
                    if (submitBtn) {
                        submitBtn.disabled = false;
                        submitBtn.innerHTML = submitBtn._origHtml || submitBtn.innerHTML;
                    }
                }
            });
        });
    }

    // ── Polling định kỳ (fallback khi dùng form submit thông thường) ──
    function startPolling(intervalMs = 8000) {
        clearInterval(_pollTimer);
        _pollTimer = setInterval(async () => {
            const cart = await fetchCart();
            if (cart) {
                updateBadge(cart.totalItems || 0);
                renderPopup(cart);
            }
        }, intervalMs);
    }

    // ── Khởi tạo ─────────────────────────────────────────────
    function init() {
        // Chỉ chạy nếu có icon giỏ hàng (user đã login)
        if (!document.getElementById("cartIconWrap")) return;

        bindPopupToggle();
        bindAddToCartForms();

        // Load lần đầu
        refresh();

        // Polling để cập nhật khi form submit thông thường (add/remove/update)
        startPolling(6000);

        // Cập nhật ngay sau khi trang load xong (nhất là sau redirect)
        // — dùng performance.navigation để phát hiện redirect/back
        if (performance && performance.getEntriesByType) {
            const nav = performance.getEntriesByType("navigation")[0];
            if (nav && (nav.type === "navigate" || nav.type === "reload")) {
                refresh();
            }
        }
    }

    // ── Public API ────────────────────────────────────────────
    return { init, refresh, showToast, hideToast };

})();