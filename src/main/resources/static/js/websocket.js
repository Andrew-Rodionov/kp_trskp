// Вспомогательный модуль для подключения к WebSocket через SockJS и STOMP.
// Используется на странице чата для отправки сообщений и приема уведомлений.
export function connectSocket(token, onConnect, onError) {
    const client = Stomp.over(new SockJS("/ws"));
    client.debug = () => {};
    client.connect(
        {Authorization: `Bearer ${token}`},
        () => onConnect?.(client),
        (err) => onError?.(err)
    );
    return client;
}

// Подписка на сообщения и статусные события для конкретного чата.
export function subscribeChat(client, chatId, handlers) {
    const msgSub = client.subscribe(`/topic/chat/${chatId}`, (frame) => {
        handlers.onMessage?.(JSON.parse(frame.body));
    });
    const statusSub = client.subscribe(`/topic/chat/${chatId}/status`, (frame) => {
        handlers.onStatus?.(JSON.parse(frame.body));
    });
    return () => {
        msgSub.unsubscribe();
        statusSub.unsubscribe();
    };
}

// Отправляет текст сообщения на сервер через WebSocket.
export function sendViaSocket(client, chatId, content) {
    client.send(`/app/chat/${chatId}/send`, {}, JSON.stringify({content}));
}
