document.addEventListener("DOMContentLoaded", () => {
    document.querySelectorAll(".demo-account").forEach((btn) => {
        btn.addEventListener("click", () => {
            const userInput = document.querySelector('input[name="username"]');
            const passInput = document.querySelector('input[name="password"]');
            if (userInput) userInput.value = btn.dataset.username || "";
            if (passInput) passInput.value = btn.dataset.password || "";
        });
    });
});
