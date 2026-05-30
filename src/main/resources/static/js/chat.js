import {API} from "./api.js";
import {connectSocket, sendViaSocket, subscribeChat} from "./websocket.js";

// Проверка наличия токена и установка его в API-утилиту.
const token = localStorage.getItem("token");
if (!token) location.href = "/login.html";
API.token = token;

// Текущее состояние приложения.
let currentUser = null;
let currentChatId = null;
let currentChatType = null;
let stompClient = null;
let unsubscribeChat = null;

// Список эмодзи для быстрого выбора в поле ввода.
const EMOJIS = ["😀","😁","😂","🤣","😊","😍","😎","👍","🙏","🔥","❤️","🎉","😢","😡","👋","💬"];

// Быстрый доступ к DOM-элементам страницы.
const els = {
    chatList: document.getElementById("chatList"),
    messages: document.getElementById("messages"),
    chatTitle: document.getElementById("chatTitle"),
    chatMeta: document.getElementById("chatMeta"),
    messageForm: document.getElementById("messageForm"),
    messageInput: document.getElementById("messageInput"),
    userSearch: document.getElementById("userSearch"),
    userResults: document.getElementById("userResults"),
    myAvatar: document.getElementById("myAvatar"),
    myName: document.getElementById("myName"),
    myTag: document.getElementById("myTag"),
    avatarInput: document.getElementById("avatarInput"),
    msgSearch: document.getElementById("msgSearch"),
    dateFrom: document.getElementById("dateFrom"),
    dateTo: document.getElementById("dateTo"),
    filterBtn: document.getElementById("filterBtn"),
    exportBtn: document.getElementById("exportBtn"),
    attachmentBtn: document.getElementById("attachmentBtn"),
    fileInput: document.getElementById("fileInput"),
    clientInfoBtn: document.getElementById("clientInfoBtn"),
    clientInfoModal: document.getElementById("clientInfoModal"),
    clientInfoList: document.getElementById("clientInfoList"),
    clientInfoClose: document.getElementById("clientInfoClose"),
    logoutBtn: document.getElementById("logoutBtn"),
    createGroupBtn: document.getElementById("createGroupBtn"),
    groupModal: document.getElementById("groupModal"),
    groupTitle: document.getElementById("groupTitle"),
    groupMembers: document.getElementById("groupMembers"),
    groupCancel: document.getElementById("groupCancel"),
    groupCreate: document.getElementById("groupCreate"),
    emojiBtn: document.getElementById("emojiBtn"),
    emojiPicker: document.getElementById("emojiPicker")
};

// Преобразование статуса сообщения в читаемую строку.
function statusLabel(status) {
    return {SENT: "отправлено", DELIVERED: "доставлено", READ: "прочитано"}[status] || status;
}

// Форматирование времени в локальном формате ru-RU.
function formatTime(iso) {
    if (!iso) return "";
    return new Date(iso).toLocaleString("ru-RU");
}

// Рисует или обновляет сообщение в UI.
function renderMessage(m) {
    if (!m || m.id == null) return;

    let node = document.querySelector(`[data-id="${m.id}"]`);
    if (!node) {
        node = document.createElement("div");
        node.dataset.id = m.id;
        els.messages.appendChild(node);
    }

    const own = currentUser && m.senderUsername === currentUser.username;
    const isDeleted = m.deleted === true;
    const avatarSrc = m.senderAvatarUrl || "/assets/default-avatar.svg";
    const content = isDeleted ? "Сообщение удалено" : escapeHtml(m.content || "");
    const attachmentHtml = !isDeleted && m.attachmentUrl ?
        `<div class="msg-attachment"><a href="${m.attachmentUrl}" target="_blank" rel="noreferrer">${escapeHtml(m.attachmentName || 'Файл')}</a></div>` : "";

    node.className = `msg-row ${own ? "msg-own" : "msg-other"}`;
    node.innerHTML = `
        <img class="msg-avatar" src="${avatarSrc}" alt="">
        <div class="msg-bubble ${isDeleted ? "msg-deleted" : ""}">
            <div class="msg-sender">${escapeHtml(m.senderUsername || "")}</div>
            <div class="msg-text">${content}</div>
            ${attachmentHtml}
            <div class="msg-meta">
                <span>${formatTime(m.sentAt)}</span>
                ${own ? `<span class="msg-status">${statusLabel(m.status)}</span>` : ""}
                ${m.editedAt && !isDeleted ? `<span class="msg-edited">изм.</span>` : ""}
            </div>
            ${own && !isDeleted ? `<div class="msg-actions">
                <button data-edit="${m.id}">Изменить</button>
                <button data-del="${m.id}">Удалить</button>
            </div>` : ""}
        </div>
    `;

    if (own && !isDeleted) {
        node.querySelector("[data-edit]").onclick = () => editMessage(m.id, m.content);
        node.querySelector("[data-del]").onclick = () => deleteMessage(m.id);
    }

    if (!own && m.status === "SENT") {
        API.patch(`/api/messages/${m.id}/status?status=DELIVERED`).catch(() => {});
    }

    els.messages.scrollTop = els.messages.scrollHeight;
}

// Экранирует HTML для безопасного вывода текста.
function escapeHtml(text) {
    return text.replace(/[&<>"']/g, (c) => ({
        "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;"
    }[c]));
}

// Загружает профиль текущего пользователя и отображает его в шапке.
async function loadProfile() {
    currentUser = await API.get("/api/users/me");
    els.myName.textContent = currentUser.displayName || currentUser.username;
    els.myTag.textContent = currentUser.tag;
    els.myAvatar.src = currentUser.avatarUrl || "/assets/default-avatar.svg";
}

// Загружает список чатов и отображает их в панели.
async function loadChats() {
    const chats = await API.get("/api/chats");
    els.chatList.innerHTML = "";
    chats.forEach((c) => {
        const li = document.createElement("li");
        const title = c.type === "PRIVATE"
            ? (c.counterpartUsername || c.title || `Пользователь #${c.id}`)
            : (c.title || `Группа #${c.id}`);
        li.textContent = title;
        li.onclick = () => openChat(c);
        if (c.id === currentChatId) li.classList.add("active");
        els.chatList.appendChild(li);
    });

    if (!currentChatId && chats.length > 0) {
        await openChat(chats[0]);
    }
}

// Открывает чат, загружает историю и подписывается на WebSocket.
async function openChat(chat) {
    currentChatId = chat.id;
    currentChatType = chat.type;
    els.chatTitle.textContent = chat.title || `Чат #${chat.id}`;
    els.chatMeta.textContent = chat.type === "GROUP" ? "Групповой чат" : "Приватный чат";
    els.messages.innerHTML = "";

    if (unsubscribeChat) unsubscribeChat();
    if (stompClient?.connected) {
        unsubscribeChat = subscribeChat(stompClient, chat.id, {
            onMessage: renderMessage,
            onStatus: (ev) => {
                const node = document.querySelector(`[data-id="${ev.messageId}"] .msg-status`);
                if (node) node.textContent = statusLabel(ev.status);
            }
        });
    }

    const history = await API.get(`/api/messages/chat/${chat.id}`);
    history.forEach(renderMessage);
    await API.post(`/api/messages/chat/${chat.id}/read`, null).catch(() => {});
    loadChats();
}

// Поиск пользователей для создания приватного чата.
async function searchUsers() {
    const q = els.userSearch.value.trim();
    if (q.length < 2) {
        els.userResults.innerHTML = "";
        return;
    }
    const users = await API.get(`/api/users/search?q=${encodeURIComponent(q)}`);
    els.userResults.innerHTML = "";
    users.filter((u) => u.username !== currentUser.username).forEach((u) => {
        const li = document.createElement("li");
        li.innerHTML = `<strong>${u.displayName || u.username}</strong> <span class="muted">${u.tag}</span>`;
        li.onclick = () => createPrivateChat(u.id);
        els.userResults.appendChild(li);
    });
}

// Создает или открывает приватный чат с выбранным пользователем.
async function createPrivateChat(userId) {
    const chat = await API.post("/api/chats", {type: "PRIVATE", participantIds: [userId]});
    els.userSearch.value = "";
    els.userResults.innerHTML = "";
    await loadChats();
    if (chat) {
        await openChat(chat);
    }
}

// Создает новый групповой чат по названию и тегам участников.
async function createGroupChat() {
    try {
        const title = els.groupTitle.value.trim();
        const tagsInput = els.groupMembers.value.trim();
        if (!title) return alert("Укажите название группы");
        if (!tagsInput) return alert("Укажите теги или логины участников через запятую");
        const participantIds = await resolveParticipantIds(tagsInput);
        const chat = await API.post("/api/chats", {type: "GROUP", title, participantIds});
        els.groupModal.classList.add("hidden");
        els.groupTitle.value = "";
        els.groupMembers.value = "";
        await loadChats();
        if (chat) {
            await openChat(chat);
        }
    } catch (error) {
        alert(error?.message || "Не удалось создать групповой чат");
    }
}

// Разрешает введённые теги пользователей в массив ID.
async function resolveParticipantIds(tagsInput) {
    const entries = tagsInput.split(",")
        .map((item) => item.trim())
        .filter(Boolean);
    if (!entries.length) return [];

    const uniqueUserIds = new Set();
    for (const entry of entries) {
        const normalized = entry.startsWith("@") ? entry.slice(1).toLowerCase() : entry.toLowerCase();
        const users = await API.get(`/api/users/search?q=${encodeURIComponent(normalized)}`);
        const match = users.find((u) => {
            const tag = u.tag?.toLowerCase().replace(/^@/, "");
            return tag === normalized || u.username?.toLowerCase() === normalized;
        });
        if (!match) {
            throw new Error(`Пользователь ${entry} не найден`);
        }
        uniqueUserIds.add(match.id);
    }
    return Array.from(uniqueUserIds);
}

// Редактирует содержимое собственного сообщения.
async function editMessage(id, oldContent) {
    const content = prompt("Новый текст сообщения:", oldContent);
    if (!content) return;
    const updated = await API.put(`/api/messages/${id}`, {content});
    renderMessage(updated);
}

// Удаляет сообщение текущего пользователя.
async function deleteMessage(id) {
    if (!confirm("Удалить сообщение?")) return;
    await API.del(`/api/messages/${id}`);
}

// Отправка нового сообщения через WebSocket или REST, если WebSocket не подключён.
els.messageForm.addEventListener("submit", async (e) => {
    e.preventDefault();
    if (!currentChatId) return;
    const content = els.messageInput.value.trim();
    if (!content) return;
    try {
        if (stompClient?.connected) {
            sendViaSocket(stompClient, currentChatId, content);
        } else {
            const message = await API.post(`/api/messages/chat/${currentChatId}`, {content});
            renderMessage(message);
        }
    } catch (error) {
        console.error("Send failed", error);
        alert("Не удалось отправить сообщение");
    } finally {
        els.messageInput.value = "";
    }
});

// Отслеживает изменения поиска пользователей и выполняет дебаунс.
els.userSearch.addEventListener("input", debounce(searchUsers, 300));

// Загрузка нового аватара пользователя.
els.avatarInput.addEventListener("change", async () => {
    if (!els.avatarInput.files?.length) return;
    const fd = new FormData();
    fd.append("file", els.avatarInput.files[0]);
    const user = await API.upload("/api/users/me/avatar", fd);
    els.myAvatar.src = user.avatarUrl;
});

// Кнопка выбора файла для вложения.
els.attachmentBtn.addEventListener("click", () => {
    els.fileInput.click();
});

// Открывает модальное окно с информацией о клиентах.
els.clientInfoBtn.addEventListener("click", async () => {
    if (!currentChatId) return;
    try {
        const members = await API.get(`/api/chats/${currentChatId}/members`);
        renderClientInfo(members);
        els.clientInfoModal.classList.remove("hidden");
    } catch (error) {
        console.error("Failed to load client info", error);
        alert("Не удалось получить информацию о клиентах");
    }
});

els.clientInfoClose.addEventListener("click", () => {
    els.clientInfoModal.classList.add("hidden");
});

// Рисует список участников чата в модальном окне.
function renderClientInfo(members) {
    els.clientInfoList.innerHTML = "";
    if (!members || !members.length) {
        els.clientInfoList.textContent = "Нет доступной информации";
        return;
    }
    members.forEach((member) => {
        const item = document.createElement("div");
        item.className = "client-info-row";
        const isSelf = member.username === currentUser.username;
        item.innerHTML = `
            <strong>${escapeHtml(member.displayName || member.username || "-")}</strong>
            <div class="muted">${escapeHtml(member.tag || "")}${isSelf ? " (Вы)" : ""}</div>
            <div>IP: ${escapeHtml(member.lastKnownIp || "неизвестно")}</div>
        `;
        els.clientInfoList.appendChild(item);
    });
}

// Загрузка вложения и создание сообщения с файлом.
els.fileInput.addEventListener("change", async () => {
    if (!currentChatId) return alert("Выберите чат перед загрузкой файла");
    if (!els.fileInput.files?.length) return;
    const file = els.fileInput.files[0];
    const fd = new FormData();
    fd.append("file", file);
    const content = els.messageInput.value.trim();
    if (content) fd.append("content", content);
    try {
        const message = await API.upload(`/api/messages/chat/${currentChatId}/attachment`, fd);
        renderMessage(message);
        els.messageInput.value = "";
    } catch (error) {
        console.error("Upload failed", error);
        alert(`Не удалось загрузить файл: ${error?.message || "Ошибка"}`);
    } finally {
        els.fileInput.value = "";
    }
});

// Фильтрация сообщений по ключевому слову или диапазону дат.
els.filterBtn.addEventListener("click", async () => {
    if (!currentChatId) return;
    const keyword = els.msgSearch.value.trim();
    if (keyword) {
        const list = await API.get(`/api/messages/chat/${currentChatId}/search?keyword=${encodeURIComponent(keyword)}`);
        els.messages.innerHTML = "";
        list.forEach(renderMessage);
        return;
    }
    if (els.dateFrom.value && els.dateTo.value) {
        const from = new Date(els.dateFrom.value).toISOString().slice(0, 19);
        const to = new Date(els.dateTo.value).toISOString().slice(0, 19);
        const list = await API.get(`/api/messages/chat/${currentChatId}/filter?from=${from}&to=${to}`);
        els.messages.innerHTML = "";
        list.forEach(renderMessage);
    }
});

// Экспорт истории чата в текстовый файл.
els.exportBtn.addEventListener("click", async () => {
    if (!currentChatId) return;
    try {
        const res = await fetch(`/api/messages/chat/${currentChatId}/export`, {headers: API.authHeaders()});
        if (!res.ok) {
            const errorText = await res.text();
            throw new Error(errorText || "Ошибка экспорта");
        }
        const blob = await res.blob();
        const url = URL.createObjectURL(blob);
        const a = document.createElement("a");
        a.href = url;
        a.download = `chat-${currentChatId}.txt`;
        a.click();
        URL.revokeObjectURL(url);
    } catch (error) {
        console.error("Export failed", error);
        alert(`Ошибка экспорта: ${error?.message || "Не удалось выгрузить файл"}`);
    }
});

// Выход из аккаунта и возврат на страницу входа.
els.logoutBtn.onclick = () => {
    localStorage.removeItem("token");
    location.href = "/login.html";
};

// Открытие и закрытие формы создания группового чата.
els.createGroupBtn.onclick = () => els.groupModal.classList.remove("hidden");
els.groupCancel.onclick = () => els.groupModal.classList.add("hidden");
els.groupCreate.onclick = createGroupChat;

// Инициализация списка эмодзи для вставки в сообщение.
EMOJIS.forEach((emoji) => {
    const btn = document.createElement("button");
    btn.type = "button";
    btn.textContent = emoji;
    btn.onclick = () => {
        els.messageInput.value += emoji;
        els.emojiPicker.classList.add("hidden");
    };
    els.emojiPicker.appendChild(btn);
});

// Переключение видимости панели эмодзи.
els.emojiBtn.onclick = () => els.emojiPicker.classList.toggle("hidden");

// Дебаунс для поиска по пользователям.
function debounce(fn, ms) {
    let t;
    return (...args) => {
        clearTimeout(t);
        t = setTimeout(() => fn(...args), ms);
    };
}

// Подключение к WebSocket и подписка на обновления чата.
connectSocket(token, (client) => {
    stompClient = client;
    if (currentChatId) {
        unsubscribeChat = subscribeChat(client, currentChatId, {
            onMessage: renderMessage,
            onStatus: (ev) => {
                const node = document.querySelector(`[data-id="${ev.messageId}"] .msg-status`);
                if (node) node.textContent = statusLabel(ev.status);
            }
        });
    }
}, () => console.warn("WebSocket disconnected"));

// Инициализация данных при загрузке страницы.
loadProfile()
    .then(loadChats)
    .catch((error) => {
        if (error?.message === "UNAUTHORIZED") {
            localStorage.removeItem("token");
            location.href = "/login.html";
            return;
        }
        console.error("Failed to initialize chat page:", error);
        alert(`Не удалось загрузить данные чатов. ${error?.message || "Проверьте сервер и попробуйте обновить страницу."}`);
    });
