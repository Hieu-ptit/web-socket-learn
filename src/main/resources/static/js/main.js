let stompClient = null;
let username = null;
let currentRoom = 'general';
let typingTimeout = null;

// Connect to WebSocket
function connect() {
    username = document.getElementById('usernameInput').value.trim();
    
    if (!username) {
        alert('Vui lòng nhập tên của bạn!');
        return;
    }

    const socket = new SockJS('/ws');
    stompClient = Stomp.over(socket);
    
    stompClient.connect({}, onConnected, onError);
}

// On successful connection
function onConnected() {
    console.log('Connected to WebSocket');
    
    // Subscribe to the current room
    subscribeToRoom(currentRoom);
    
    // Send join message
    sendJoinMessage(currentRoom);
    
    // Show chat container
    document.getElementById('usernameForm').classList.add('hidden');
    document.getElementById('chatContainer').classList.remove('hidden');
    
    // Load chat history
    loadChatHistory(currentRoom);
}

// Subscribe to a room
function subscribeToRoom(roomId) {
    // Subscribe to room messages
    stompClient.subscribe(`/topic/room/${roomId}`, onMessageReceived);
    
    // Subscribe to typing notifications
    stompClient.subscribe(`/topic/room/${roomId}/typing`, onTypingReceived);
    
    // Subscribe to online users updates
    stompClient.subscribe(`/topic/room/${roomId}/users`, onUsersUpdated);
}

// Send join message
function sendJoinMessage(roomId) {
    const chatMessage = {
        sender: username,
        type: 'JOIN',
        roomId: roomId
    };
    
    stompClient.send(`/app/chat.addUser/${roomId}`, {}, JSON.stringify(chatMessage));
}

// Send chat message
function sendMessage() {
    const messageInput = document.getElementById('messageInput');
    const messageContent = messageInput.value.trim();
    
    if (messageContent && stompClient) {
        const chatMessage = {
            sender: username,
            content: messageContent,
            type: 'CHAT',
            roomId: currentRoom
        };
        
        stompClient.send(`/app/chat.sendMessage/${currentRoom}`, {}, JSON.stringify(chatMessage));
        messageInput.value = '';
        
        // Stop typing indicator
        stopTyping();
    }
}

// On message received
function onMessageReceived(payload) {
    const message = JSON.parse(payload.body);
    
    const messageList = document.getElementById('messageList');
    const messageElement = document.createElement('div');
    messageElement.classList.add('message');
    
    if (message.type === 'JOIN') {
        messageElement.classList.add('event');
        messageElement.innerHTML = `
            <div class="message-content">
                🎉 <strong>${message.sender}</strong> đã tham gia phòng chat
            </div>
        `;
    } else if (message.type === 'LEAVE') {
        messageElement.classList.add('event');
        messageElement.innerHTML = `
            <div class="message-content">
                👋 <strong>${message.sender}</strong> đã rời khỏi phòng chat
            </div>
        `;
    } else {
        const time = new Date(message.timestamp).toLocaleTimeString('vi-VN', {
            hour: '2-digit',
            minute: '2-digit'
        });
        
        messageElement.innerHTML = `
            <div class="message-header">
                <span class="message-sender">${message.sender}</span>
                <span class="message-time">${time}</span>
            </div>
            <div class="message-content">${escapeHtml(message.content)}</div>
        `;
    }
    
    messageList.appendChild(messageElement);
    messageList.scrollTop = messageList.scrollHeight;
}

// On typing received
function onTypingReceived(payload) {
    const message = JSON.parse(payload.body);
    const typingIndicator = document.getElementById('typingIndicator');
    const typingText = document.getElementById('typingText');
    
    if (message.sender !== username) {
        if (message.type === 'TYPING') {
            typingText.textContent = `${message.sender} đang nhập...`;
            typingIndicator.classList.add('show');
        } else {
            typingIndicator.classList.remove('show');
        }
    }
}

// On users updated
function onUsersUpdated(payload) {
    const users = JSON.parse(payload.body);
    const onlineUsersList = document.getElementById('onlineUsersList');
    const userCount = document.getElementById('userCount');
    
    userCount.textContent = users.length;
    onlineUsersList.innerHTML = '';
    
    users.forEach(user => {
        const userElement = document.createElement('div');
        userElement.classList.add('user-item');
        
        const statusClass = user.status === 'TYPING' ? 'typing' : '';
        
        userElement.innerHTML = `
            <div class="user-status ${statusClass}"></div>
            <span>${user.username}</span>
        `;
        
        onlineUsersList.appendChild(userElement);
    });
}

// Handle typing
function handleTyping() {
    if (stompClient && stompClient.connected) {
        const chatMessage = {
            sender: username,
            type: 'TYPING',
            roomId: currentRoom
        };
        
        stompClient.send(`/app/chat.typing/${currentRoom}`, {}, JSON.stringify(chatMessage));
        
        // Clear previous timeout
        if (typingTimeout) {
            clearTimeout(typingTimeout);
        }
        
        // Set timeout to stop typing
        typingTimeout = setTimeout(stopTyping, 2000);
    }
}

// Stop typing
function stopTyping() {
    if (stompClient && stompClient.connected) {
        const chatMessage = {
            sender: username,
            type: 'STOP_TYPING',
            roomId: currentRoom
        };
        
        stompClient.send(`/app/chat.stopTyping/${currentRoom}`, {}, JSON.stringify(chatMessage));
    }
}

// Load chat history
function loadChatHistory(roomId) {
    fetch(`/api/rooms/${roomId}/history`)
        .then(response => response.json())
        .then(history => {
            const messageList = document.getElementById('messageList');
            messageList.innerHTML = '';
            
            history.forEach(msg => {
                const messageElement = document.createElement('div');
                messageElement.classList.add('message');
                
                if (msg.messageType === 'JOIN' || msg.messageType === 'LEAVE') {
                    messageElement.classList.add('event');
                    const action = msg.messageType === 'JOIN' ? 'tham gia' : 'rời khỏi';
                    const icon = msg.messageType === 'JOIN' ? '🎉' : '👋';
                    messageElement.innerHTML = `
                        <div class="message-content">
                            ${icon} <strong>${msg.sender}</strong> đã ${action} phòng chat
                        </div>
                    `;
                } else if (msg.messageType === 'CHAT') {
                    const time = new Date(msg.sentAt).toLocaleTimeString('vi-VN', {
                        hour: '2-digit',
                        minute: '2-digit'
                    });
                    
                    messageElement.innerHTML = `
                        <div class="message-header">
                            <span class="message-sender">${msg.sender}</span>
                            <span class="message-time">${time}</span>
                        </div>
                        <div class="message-content">${escapeHtml(msg.content)}</div>
                    `;
                }
                
                messageList.appendChild(messageElement);
            });
            
            messageList.scrollTop = messageList.scrollHeight;
        })
        .catch(error => console.error('Error loading history:', error));
}

// Switch room
function switchRoom(roomId, roomName) {
    if (roomId === currentRoom) return;
    
    // Unsubscribe from current room
    if (stompClient && stompClient.connected) {
        // Send leave message to old room
        const leaveMessage = {
            sender: username,
            type: 'LEAVE',
            roomId: currentRoom
        };
        stompClient.send(`/app/chat.sendMessage/${currentRoom}`, {}, JSON.stringify(leaveMessage));
    }
    
    // Update current room
    currentRoom = roomId;
    document.getElementById('roomName').textContent = roomName;
    
    // Subscribe to new room
    subscribeToRoom(roomId);
    
    // Send join message to new room
    sendJoinMessage(roomId);
    
    // Load chat history
    loadChatHistory(roomId);
    
    // Update active room in sidebar
    document.querySelectorAll('.room-item').forEach(item => {
        item.classList.remove('active');
        if (item.dataset.room === roomId) {
            item.classList.add('active');
        }
    });
}

// On error
function onError(error) {
    console.error('Could not connect to WebSocket:', error);
    alert('Không thể kết nối đến server. Vui lòng thử lại!');
}

// Escape HTML
function escapeHtml(text) {
    const map = {
        '&': '&amp;',
        '<': '&lt;',
        '>': '&gt;',
        '"': '&quot;',
        "'": '&#039;'
    };
    return text.replace(/[&<>"']/g, m => map[m]);
}

// Event listeners
document.addEventListener('DOMContentLoaded', () => {
    // Enter key to send message
    document.getElementById('messageInput')?.addEventListener('keypress', (e) => {
        if (e.key === 'Enter') {
            sendMessage();
        } else {
            handleTyping();
        }
    });
    
    // Enter key to connect
    document.getElementById('usernameInput')?.addEventListener('keypress', (e) => {
        if (e.key === 'Enter') {
            connect();
        }
    });
    
    // Room switching
    document.querySelectorAll('.room-item').forEach(item => {
        item.addEventListener('click', () => {
            const roomId = item.dataset.room;
            const roomName = item.querySelector('strong').textContent;
            switchRoom(roomId, roomName);
        });
    });
    
    // Disconnect on page unload
    window.addEventListener('beforeunload', () => {
        if (stompClient && stompClient.connected) {
            stompClient.disconnect();
        }
    });
});
