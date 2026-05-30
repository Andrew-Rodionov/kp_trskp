// Скрипт для страниц входа и регистрации.
// Выполняет POST-запросы на /api/auth/login и /api/auth/register.
const loginForm = document.getElementById("loginForm");
const registerForm = document.getElementById("registerForm");

// Отправляет данные формы на указанный эндпоинт и обрабатывает ошибки.
async function send(endpoint, payload) {
    const res = await fetch(endpoint, {
        method: "POST",
        headers: {"Content-Type": "application/json"},
        body: JSON.stringify(payload)
    });
    if (!res.ok) {
        const text = await res.text();
        try {
            const err = JSON.parse(text);
            alert("Ошибка: " + (err.error || text));
        } catch {
            alert("Ошибка: " + text);
        }
        return null;
    }
    return res.json();
}

// Обработка отправки формы входа.
if (loginForm) {
    loginForm.addEventListener("submit", async (e) => {
        e.preventDefault();
        const response = await send("/api/auth/login", {
            username: document.getElementById("username").value,
            password: document.getElementById("password").value
        });
        if (!response) return;
        localStorage.setItem("token", response.token);
        location.href = "/index.html";
    });
}

// Обработка отправки формы регистрации.
if (registerForm) {
    registerForm.addEventListener("submit", async (e) => {
        e.preventDefault();
        const response = await send("/api/auth/register", {
            username: document.getElementById("username").value,
            displayName: document.getElementById("displayName").value,
            password: document.getElementById("password").value
        });
        if (!response) return;
        localStorage.setItem("token", response.token);
        location.href = "/index.html";
    });
}
