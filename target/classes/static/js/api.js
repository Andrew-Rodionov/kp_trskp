// Утилитный модуль для выполнения REST-запросов к backend.
// Поддерживает аутентификацию JWT, JSON-заголовки и загрузку файлов.
export const API = {
    // Текущий JWT-токен пользователя, сохранённый в localStorage.
    token: localStorage.getItem("token"),

    // Заголовки авторизации для защищённых запросов.
    authHeaders() {
        return this.token ? {Authorization: `Bearer ${this.token}`} : {};
    },

    // Заголовки для JSON-запросов, включая авторизацию.
    jsonHeaders() {
        return {"Content-Type": "application/json", ...this.authHeaders()};
    },

    // GET-запрос к API.
    async get(url) {
        const res = await fetch(url, {headers: this.authHeaders()});
        if (res.status === 401 || res.status === 403) throw new Error("UNAUTHORIZED");
        if (!res.ok) throw new Error(await res.text());
        return res.json();
    },

    // POST-запрос с JSON-телом.
    async post(url, body) {
        const res = await fetch(url, {
            method: "POST",
            headers: this.jsonHeaders(),
            body: JSON.stringify(body)
        });
        if (res.status === 401 || res.status === 403) throw new Error("UNAUTHORIZED");
        if (!res.ok) throw new Error(await res.text());
        const text = await res.text();
        return text ? JSON.parse(text) : null;
    },

    // PUT-запрос с JSON-телом.
    async put(url, body) {
        const res = await fetch(url, {
            method: "PUT",
            headers: this.jsonHeaders(),
            body: JSON.stringify(body)
        });
        if (res.status === 401 || res.status === 403) throw new Error("UNAUTHORIZED");
        if (!res.ok) throw new Error(await res.text());
        return res.json();
    },

    // PATCH-запрос без тела для обновления состояния.
    async patch(url) {
        const res = await fetch(url, {method: "PATCH", headers: this.authHeaders()});
        if (res.status === 401 || res.status === 403) throw new Error("UNAUTHORIZED");
        if (!res.ok) throw new Error(await res.text());
    },

    // DELETE-запрос к API.
    async del(url) {
        const res = await fetch(url, {method: "DELETE", headers: this.authHeaders()});
        if (res.status === 401 || res.status === 403) throw new Error("UNAUTHORIZED");
        if (!res.ok) throw new Error(await res.text());
    },

    // Загрузка файлов через FormData.
    async upload(url, formData) {
        const res = await fetch(url, {
            method: "POST",
            headers: this.authHeaders(),
            body: formData
        });
        if (res.status === 401 || res.status === 403) throw new Error("UNAUTHORIZED");
        if (!res.ok) throw new Error(await res.text());
        return res.json();
    }
};
