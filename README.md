# WebSocket Chat Application

Ứng dụng chat thời gian thực sử dụng Spring Boot WebSocket với đầy đủ các tính năng:

## ✨ Tính năng

- ✅ Chat thời gian thực (real-time)
- ✅ Hiển thị trạng thái online/offline
- ✅ Hiển thị người dùng đang nhập (typing indicator)
- ✅ Tham gia/rời khỏi phòng chat
- ✅ Lưu lịch sử chat vào database
- ✅ Nhiều phòng chat (General, Random, Technology)
- ✅ Giao diện đẹp và responsive

## 🚀 Hướng dẫn chạy

### Yêu cầu
- Java 17 trở lên
- Maven 3.6+

### Bước 1: Build project
```bash
cd websocket-chat
mvn clean install
```

### Bước 2: Chạy ứng dụng
```bash
mvn spring-boot:run
```

Hoặc chạy file JAR:
```bash
java -jar target/websocket-chat-1.0.0.jar
```

### Bước 3: Truy cập ứng dụng
Mở trình duyệt và truy cập: **http://localhost:8080**

## 🗄️ Database

Ứng dụng sử dụng H2 in-memory database. Để xem database:
- URL: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:chatdb`
- Username: `sa`
- Password: (để trống)

## 📡 API Endpoints

### REST API
- `POST /api/rooms?roomId={roomId}&roomName={roomName}` - Tạo phòng chat mới
- `GET /api/rooms` - Lấy danh sách tất cả phòng chat
- `GET /api/rooms/{roomId}/history` - Lấy lịch sử chat của phòng
- `GET /api/rooms/{roomId}/users` - Lấy danh sách người dùng online trong phòng
- `GET /api/rooms/{roomId}/online-users` - Lấy thông tin chi tiết người dùng online

### WebSocket Endpoints
- `/ws` - WebSocket connection endpoint
- `/app/chat.sendMessage/{roomId}` - Gửi tin nhắn
- `/app/chat.addUser/{roomId}` - Tham gia phòng
- `/app/chat.typing/{roomId}` - Thông báo đang nhập
- `/app/chat.stopTyping/{roomId}` - Dừng thông báo đang nhập

### Subscribe Topics
- `/topic/room/{roomId}` - Nhận tin nhắn trong phòng
- `/topic/room/{roomId}/typing` - Nhận thông báo typing
- `/topic/room/{roomId}/users` - Nhận cập nhật danh sách người dùng

## 🧪 Test với nhiều người dùng

1. Mở nhiều tab trình duyệt
2. Mỗi tab nhập tên khác nhau
3. Thử gửi tin nhắn, chuyển phòng, typing...
4. Quan sát real-time updates ở tất cả các tab

## 📁 Cấu trúc project

```
websocket-chat/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/example/websocketchat/
│   │   │       ├── config/          # WebSocket configuration
│   │   │       ├── controller/      # REST & WebSocket controllers
│   │   │       ├── entity/          # JPA entities
│   │   │       ├── model/           # Data models
│   │   │       ├── repository/      # JPA repositories
│   │   │       ├── service/         # Business logic
│   │   │       └── listener/        # WebSocket event listeners
│   │   └── resources/
│   │       ├── application.properties
│   │       └── static/
│   │           ├── index.html       # Frontend UI
│   │           └── js/
│   │               └── main.js      # WebSocket client
│   └── test/
└── pom.xml
```

## 🛠️ Công nghệ sử dụng

- **Backend:**
  - Spring Boot 3.2.0
  - Spring WebSocket
  - STOMP protocol
  - Spring Data JPA
  - H2 Database
  - Lombok

- **Frontend:**
  - HTML5, CSS3, JavaScript
  - SockJS (WebSocket fallback)
  - STOMP.js

## 📝 Ghi chú

- Database H2 chạy in-memory, dữ liệu sẽ mất khi restart ứng dụng
- Để dùng database persistent, thay đổi cấu trúc trong `application.properties`
- Port mặc định: 8080 (có thể thay đổi trong application.properties)

## 🎯 Tính năng nâng cao có thể thêm

- Xác thực người dùng (authentication)
- Mã hóa tin nhắn
- Gửi file/hình ảnh
- Emoji picker
- Thông báo âm thanh
- Private messages
- Video/audio call
- Message reactions

## 📞 Support

Nếu gặp vấn đề, hãy kiểm tra:
1. Java version (phải >= 17)
2. Port 8080 có bị chiếm không
3. Maven dependencies đã download đầy đủ chưa
4. Logs trong console để xem lỗi chi tiết
