(() => {
    const root = document.querySelector('#support-chat');
    if (!root) return;
    const messages = root.querySelector('[data-chat-messages]');
    const form = root.querySelector('[data-chat-form]');
    const input = root.querySelector('[data-chat-input]');
    const status = root.querySelector('[data-chat-status]');
    const selfId = Number(root.dataset.selfId);
    let socket;
    let activeRoom = root.dataset.roomId || null;

    const prettyTime = value => new Date(value).toLocaleString('vi-VN', { hour: '2-digit', minute: '2-digit', day: '2-digit', month: '2-digit' });
    function renderMessage(message) {
        if (message.error) { status.textContent = message.error; return; }
        if (messages.querySelector('.chat-empty')) messages.replaceChildren();
        const row = document.createElement('article');
        row.className = `chat-bubble ${Number(message.senderId) === selfId ? 'is-mine' : ''}`;
        const heading = document.createElement('div');
        heading.className = 'chat-bubble-meta';
        const sender = document.createElement('strong');
        sender.textContent = message.senderName;
        const time = document.createElement('time');
        time.textContent = prettyTime(message.sentAt);
        heading.append(sender, time);
        const content = document.createElement('p');
        content.textContent = message.content;
        row.append(heading, content);
        messages.append(row);
        messages.scrollTop = messages.scrollHeight;
    }
    async function selectRoom(customerId, customerName) {
        activeRoom = String(customerId);
        if (socket) socket.close();
        messages.replaceChildren(Object.assign(document.createElement('p'), { className: 'chat-empty', textContent: 'Đang tải cuộc trò chuyện…' }));
        const historyUrl = `/api/support/rooms/${encodeURIComponent(activeRoom)}/messages`;
        root.dataset.historyUrl = historyUrl;
        const title = root.querySelector('[data-active-customer]');
        if (title) title.textContent = customerName;
        input.disabled = false;
        form.querySelector('button').disabled = false;
        try {
            const response = await fetch(historyUrl);
            if (!response.ok) throw new Error('Không tải được lịch sử chat.');
            const history = await response.json();
            messages.replaceChildren();
            history.forEach(renderMessage);
            if (!history.length) messages.innerHTML = '<p class="chat-empty">Hãy gửi lời chào đầu tiên.</p>';
            connect();
        } catch (error) { status.textContent = error.message; }
    }
    function connect() {
        if (!activeRoom) return;
        const scheme = location.protocol === 'https:' ? 'wss:' : 'ws:';
        socket = new WebSocket(`${scheme}//${location.host}/ws/support/${encodeURIComponent(activeRoom)}`);
        socket.onopen = () => { status.textContent = 'Đã kết nối'; };
        socket.onmessage = event => { try { renderMessage(JSON.parse(event.data)); } catch (_) { status.textContent = 'Tin nhắn không hợp lệ.'; } };
        socket.onclose = () => { if (activeRoom) status.textContent = 'Mất kết nối. Tải lại trang để kết nối lại.'; };
        socket.onerror = () => { status.textContent = 'Không thể kết nối chat.'; };
    }
    form.addEventListener('submit', event => {
        event.preventDefault();
        const content = input.value.trim();
        if (!content || !socket || socket.readyState !== WebSocket.OPEN) return;
        socket.send(JSON.stringify({ content }));
        input.value = '';
        input.focus();
    });

    if (activeRoom) {
        fetch(root.dataset.historyUrl).then(response => response.json()).then(history => {
            messages.replaceChildren();
            history.forEach(renderMessage);
            if (!history.length) messages.innerHTML = '<p class="chat-empty">Hãy gửi lời chào đầu tiên.</p>';
            connect();
        }).catch(() => { status.textContent = 'Không tải được lịch sử chat.'; });
    } else {
        fetch('/api/support/rooms').then(response => response.json()).then(rooms => {
            const list = document.querySelector('[data-room-list]');
            document.querySelector('[data-room-count]').textContent = `${rooms.length} cuộc trò chuyện`;
            if (!rooms.length) { list.innerHTML = '<p class="chat-empty">Chưa có khách hàng nhắn tin.</p>'; return; }
            rooms.forEach(room => {
                const button = document.createElement('button');
                button.type = 'button';
                button.className = 'chat-room';
                const name = document.createElement('strong'); name.textContent = room.customerName;
                const latest = document.createElement('span'); latest.textContent = room.latestMessage;
                const time = document.createElement('small'); time.textContent = prettyTime(room.latestAt);
                button.append(name, latest, time);
                button.addEventListener('click', () => {
                    list.querySelectorAll('.chat-room').forEach(item => item.classList.remove('is-active'));
                    button.classList.add('is-active');
                    selectRoom(room.customerId, room.customerName);
                });
                list.append(button);
            });
        }).catch(() => { document.querySelector('[data-room-list]').textContent = 'Không tải được danh sách.'; });
    }
})();
