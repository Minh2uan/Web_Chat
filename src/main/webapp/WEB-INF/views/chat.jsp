<%@ page contentType="text/html; charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Chat App</title>
    <script src="https://cdn.jsdelivr.net/npm/sockjs-client@1.5.1/dist/sockjs.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/stompjs@2.3.3/lib/stomp.min.js"></script>
    <style>
        body { 
            font-family: Arial, sans-serif; 
            margin:0; 
            height:100vh; 
            display:flex; 
            background:#f0f2f5; 
        }

        /* Danh sách người dùng bên trái */
        #userList { 
            width:280px; 
            border-right:1px solid #ccc; 
            background:#fff; 
            display:flex; 
            flex-direction:column; 
            padding:15px 10px; 
            box-shadow: 2px 0 5px rgba(0,0,0,0.05);
        }
        #userList h3 { 
            margin:0 0 15px 0; 
            font-size:18px; 
            color:#333; 
            border-bottom:1px solid #eee; 
            padding-bottom:5px;
        }
        #usersContainer { 
            flex:1; 
            overflow-y:auto; 
        }
        .userItem { 
            padding:10px 12px; 
            border-radius:8px; 
            margin-bottom:8px; 
            cursor:pointer; 
            display:flex; 
            justify-content:space-between; 
            align-items:center; 
            background:#f9f9f9; 
            transition: background 0.2s; 
        }
        .userItem:hover { 
            background:#e4e6eb; 
        }
        .userItem.active { 
            background:#d2e3fc; 
            font-weight:bold; 
        }
        .status-dot { 
            width:12px; 
            height:12px; 
            border-radius:50%; 
            display:inline-block; 
            margin-left:5px; 
            background:#bbb; 
        }
        .status-dot.online { 
            background:#4caf50; 
        }

        /* Khung chat chính */
        #chatContainer { 
            flex:1; 
            display:flex; 
            flex-direction:column; 
            position:relative; 
            background:#f0f2f5; 
        }
        #chatHeader {
            display:flex;
            justify-content: space-between;
            align-items: center;
            padding: 10px 15px;
            background: #fff;
            border-bottom:1px solid #ccc;
        }
        #currentUser {
            font-weight:bold; 
            color:#555;
        }
        #logoutBtn {
            padding:6px 14px; 
            border:none; 
            border-radius:20px; 
            background:#ff4d4f; 
            color:#fff; 
            font-weight:bold; 
            cursor:pointer; 
            transition: background 0.2s;
        }
        #logoutBtn:hover {
            background:#d9363e;
        }
        #chatBox { 
            flex:1; 
            padding:15px; 
            overflow-y:auto; 
            display:flex; 
            flex-direction:column; 
        }
        .message { 
            padding:10px 14px; 
            margin:5px 0; 
            border-radius:20px; 
            max-width:70%; 
            word-wrap:break-word; 
            color:#000; 
            white-space:pre-wrap;
        }
        .message.you { 
            background:#dcf8c6; 
            align-self:flex-end; 
        }
        .message.other { 
            background:#fff; 
            align-self:flex-start; 
        }
        #inputBox { 
            display:flex; 
            padding:10px 15px; 
            background:#fff; 
            border-top:1px solid #ccc; 
        }
        #message { 
            flex:1; 
            padding:10px 12px; 
            border-radius:20px; 
            border:1px solid #ccc; 
            outline:none; 
            font-size:14px; 
        }
        #sendBtn { 
            margin-left:10px; 
            padding:0 20px; 
            border:none; 
            border-radius:20px; 
            background:#0084ff; 
            color:#fff; 
            font-weight:bold; 
            cursor:pointer; 
            transition: background 0.2s;
        }
        #sendBtn:hover { 
            background:#006bbd; 
        }

        /* Toast thông báo trên cao */
        #toast {
            position: fixed;
            top: 20px;
            right: 20px;
            background: rgba(50,50,50,0.95);
            color: #fff;
            padding: 12px 20px;
            border-radius: 10px;
            display: none;
            font-size: 14px;
            z-index: 1000;
            box-shadow:0 2px 6px rgba(0,0,0,0.3);
        }
    </style>
</head>
<body>

<div id="userList">
    <h3>Danh sách người chat</h3>
    <div id="usersContainer">
        <c:forEach var="user" items="${userList}">
            <c:if test="${user.userId != sessionScope.USER_LOGIN.userId}">
                <div class="userItem" data-id="${user.userId}">
                    <span>${user.username}</span>
                    <span class="status-dot"></span>
                </div>
            </c:if>
        </c:forEach>
    </div>
</div>

<div id="chatContainer">
    <div id="chatHeader">
        <div id="currentUser">
            Bạn: ${sessionScope.USER_LOGIN.username}
        </div>
        <button id="logoutBtn" onclick="logout()">Logout</button>
    </div>
    <div id="chatBox"></div>
    <div id="inputBox">
        <input type="text" id="message" placeholder="Nhập tin nhắn">
        <button id="sendBtn">Send</button>
    </div>
</div>

<!-- Toast thông báo -->
<div id="toast"></div>

<script>
const userId = Number("${sessionScope.USER_LOGIN.userId}");
let selectedRoomId = null;
let selectedUserId = null;
let onlineUsers = new Set();
let stompClient = null;
let roomLoading = false;

//Hiển thị thông báo
function showToast(msg){
    try {
        const toast = document.getElementById('toast');
        if(!toast) return; // bảo vệ

        toast.textContent = msg;
        toast.style.display = 'block';
        toast.style.opacity = '0.95';

        setTimeout(() => {
            toast.style.opacity = '0';
            setTimeout(() => toast.style.display = 'none', 300);
        }, 3000);
    } catch(e){
        console.error("showToast error:", e);
    }
}

// Chọn người chat
document.querySelectorAll('.userItem').forEach(item => {
    item.onclick = () => {
        const targetId = Number(item.dataset.id);
        if(targetId === userId) return;

        document.querySelectorAll('.userItem').forEach(u => u.classList.remove('active'));
        item.classList.add('active');

        selectedUserId = targetId;
        selectedRoomId = null; //chưa biết roomId, sẽ fetch từ server
        document.getElementById('chatBox').innerHTML = '';
        roomLoading = true;
		
        //fetch() gửi HTTP request -> Json -> fe có thể render
        fetch('/chatroom?userId=' + selectedUserId)
            .then(resp => resp.json()) //parse json
            .then(data => {
                console.log("[DEBUG] ChatRoom response:", data);

                selectedRoomId = data.id;
                roomLoading = false;

                const chatBox = document.getElementById('chatBox');
                chatBox.innerHTML = '';

                //hiển thị lịch sử tin nhắn nếu có
                if(data.messages && data.messages.length > 0){
                    data.messages.forEach(msg => {
                        showMessage(msg);
                    });
                }
            })
            .catch(err => { console.error(err); roomLoading = false; });
    };
});

// Kết nối WebSocket
function connect() {
    const socket = new SockJS('/ws');
    stompClient = Stomp.over(socket);

    stompClient.connect({}, frame => {

        // Nhận tin nhắn 1-1 qua queue
        stompClient.subscribe('/queue/messages/' + userId, msg => {
            try {
                const message = JSON.parse(msg.body);
                const senderId = Number(message.senderId);
                const senderName = (message.senderName || "Người dùng").trim() || "Người dùng";

                if(selectedUserId === senderId || senderId === userId){
                    showMessage(message); // Hiển thị chatBox
                } else {
                    console.log("[DEBUG] Not currently chatting with sender, show toast only");

                    // ⚡ Hiển thị toast
                    showToast('Tin nhắn mới từ: ' + senderName); 
                }
            } catch(e){
                console.error("Message parse error:", e, msg.body);
            }
        });

        // Nhận danh sách online qua topic
        stompClient.subscribe('/topic/status', msg => {
            try {
                const list = JSON.parse(msg.body);
                onlineUsers = new Set(list.map(x => Number(x)));
                updateUserStatus();
            } catch(e){
                console.error("Status parse error:", e, msg.body);
            }
        });

        // Gửi trạng thái online: object -> json
        stompClient.send("/app/status.online", {}, JSON.stringify({ userId }));
    });
}

connect();

//Cập nhật dot online/offline
function updateUserStatus() {
    document.querySelectorAll('.userItem').forEach(item => {
        const uid = Number(item.dataset.id);
        const dot = item.querySelector('.status-dot');
        if(onlineUsers.has(uid)) dot.classList.add('online');
        else dot.classList.remove('online');
    });
}

// Gửi tin nhắn
document.getElementById('sendBtn').onclick = () => {
    if(roomLoading) return;
    if(!selectedRoomId) { alert("Hãy chọn người muốn nhắn!"); return; }
	
    //lấy giá trị từ input
    const content = document.getElementById('message').value.trim();
    if(!content) return;

    const payload = {
        chatRoomId: selectedRoomId,
        senderId: userId,
        content,
        type: 'TEXT',
        receiverId: selectedUserId
    };
	
    //object -> json để gửi server
    stompClient.send("/app/chat.send", {}, JSON.stringify(payload));
    document.getElementById('message').value = '';

};

// Hiển thị tin nhắn
function showMessage(message){
    const chatBox = document.getElementById('chatBox');
    const isYou = message.senderId === userId;

    // Chỉ append nếu là tin nhắn của mình hoặc đang chat với người gửi
    if(!isYou && selectedUserId !== Number(message.senderId)){
        return;
    }

    const div = document.createElement('div');
    div.className = 'message ' + (isYou ? 'you' : 'other');
    div.style.color = '#000';
    div.style.whiteSpace = 'pre-wrap';
    
    //Lấy nội dung tin nhắn từ object message
    const content = message.content || '';
    div.appendChild(document.createTextNode(content));

    chatBox.appendChild(div);
    chatBox.scrollTop = chatBox.scrollHeight;

    console.log("[DEBUG] message displayed:", message.senderName || (isYou ? 'You' : 'Unknown'), content);
}

//đăng xuất
function logout() {
    if (stompClient && stompClient.connected) {
        stompClient.send(
            "/app/status.offline",
            {},
            JSON.stringify({ userId })
        );

        stompClient.disconnect(() => {
            window.location.href = "/logout";
        });
    } else {
        window.location.href = "/logout";
    }
}

// Khi đóng tab -> báo offline
window.addEventListener('beforeunload', () => {
    if(stompClient && stompClient.connected)
        stompClient.send("/app/status.offline", {}, JSON.stringify({ userId }));
});
</script>

</body>
</html>
