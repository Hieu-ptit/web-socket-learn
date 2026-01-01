#!/bin/bash

echo "================================"
echo "WebSocket Chat Application"
echo "================================"
echo ""

# Check if Maven is installed
if ! command -v mvn &> /dev/null; then
    echo "❌ Maven không được cài đặt. Vui lòng cài Maven trước."
    exit 1
fi

# Check Java version
JAVA_VERSION=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}' | cut -d'.' -f1)
if [ "$JAVA_VERSION" -lt 17 ]; then
    echo "❌ Cần Java 17 trở lên. Phiên bản hiện tại: $JAVA_VERSION"
    exit 1
fi

echo "✅ Java version: OK"
echo "✅ Maven: OK"
echo ""

# Build the project
echo "📦 Đang build project..."
mvn clean package -DskipTests

if [ $? -eq 0 ]; then
    echo ""
    echo "✅ Build thành công!"
    echo ""
    echo "🚀 Đang khởi động ứng dụng..."
    echo ""
    echo "📌 Mở trình duyệt và truy cập: http://localhost:8080"
    echo "📌 H2 Console: http://localhost:8080/h2-console"
    echo ""
    
    # Run the application
    mvn spring-boot:run
else
    echo "❌ Build thất bại. Vui lòng kiểm tra lỗi ở trên."
    exit 1
fi
