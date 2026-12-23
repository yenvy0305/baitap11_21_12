(() => {
    const root = document.querySelector('#virtual-assistant');
    if (!root) return;
    const messages = root.querySelector('[data-assistant-messages]');
    const form = root.querySelector('[data-assistant-form]');
    const input = root.querySelector('[data-assistant-input]');
    const status = root.querySelector('[data-assistant-status]');
    const socketScheme = location.protocol === 'https:' ? 'wss:' : 'ws:';
    const socket = new WebSocket(`${socketScheme}//${location.host}/ws/assistant`);

    function addMessage(name, content, mine = false) {
        const row = document.createElement('article');
        row.className = `chat-bubble ${mine ? 'is-mine' : ''}`;
        const heading = document.createElement('div');
        heading.className = 'chat-bubble-meta';
        const sender = document.createElement('strong');
        sender.textContent = name;
        heading.append(sender);
        const body = document.createElement('p');
        body.textContent = content;
        row.append(heading, body);
        messages.append(row);
        messages.scrollTop = messages.scrollHeight;
    }
    socket.onopen = () => { status.textContent = 'Đã kết nối'; };
    socket.onmessage = event => {
        try {
            const reply = JSON.parse(event.data);
            if (reply.error) status.textContent = reply.error;
            else addMessage(reply.senderName || 'Trợ lý ảo', reply.content || '');
        } catch (_) { status.textContent = 'Không đọc được phản hồi.'; }
    };
    socket.onclose = () => { status.textContent = 'Mất kết nối. Tải lại trang để kết nối lại.'; };
    socket.onerror = () => { status.textContent = 'Không thể kết nối với trợ lý ảo.'; };
    form.addEventListener('submit', event => {
        event.preventDefault();
        const content = input.value.trim();
        if (!content) return;
        if (socket.readyState !== WebSocket.OPEN) { status.textContent = 'Đang kết nối, bạn thử gửi lại sau nhé.'; return; }
        addMessage('Bạn', content, true);
        socket.send(JSON.stringify({ content }));
        input.value = '';
        input.focus();
    });
})();
