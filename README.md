# S-a-ph-m-H

Chương trình Java chạy nền trên Windows giúp bắt phím toàn hệ thống và giả lập gõ phím. Tiện ích này đặc biệt hữu ích khi bàn phím của bạn bị liệt phím **H**.

## Yêu cầu chuyển đổi phím
* Nhấn tổ hợp `Ctrl + J` -> Tự động nhập ký tự `h` (thường).
* Nhấn tổ hợp `Ctrl + Shift + E` -> Tự động nhập ký tự `H` (hoa).
* Nhấn phím `Escape` (ESC) -> Thoát nhanh chương trình.

## Cách hoạt động
* Sử dụng thư viện **JNativeHook** để đăng ký lắng nghe sự kiện bàn phím mức hệ thống (global listener) ngay cả khi ứng dụng chạy ẩn.
* Sử dụng **java.awt.Robot** để mô phỏng sự kiện gõ phím.
* Sử dụng cờ bảo vệ cùng hàng đợi bất đồng bộ (`ExecutorService`) để đảm bảo không bị lặp vô hạn (self-triggering) và không gây lag giao diện Windows.

---

## Hướng dẫn cài đặt & Chạy chương trình

### 1. Yêu cầu hệ thống
* Đã cài đặt **Java JDK 17** hoặc mới hơn.
* Đã cài đặt **Apache Maven**.

Để kiểm tra xem máy tính đã cài đặt chưa, mở Terminal (PowerShell hoặc CMD) và chạy:
```powershell
java -version
mvn -version
```

### 2. Cài đặt chi tiết (nếu chưa có Java/Maven)
* Tải và cài đặt JDK từ [Adoptium Eclipse Temurin](https://adoptium.net/). Trong lúc cài đặt, hãy tích chọn **"Add to PATH"**.
* Tải Apache Maven từ [Maven Downloads](https://maven.apache.org/download.cgi), giải nén và thêm thư mục `bin` vào biến môi trường `Path` của Windows.

### 3. Biên dịch và Chạy ứng dụng
Mở Terminal tại thư mục dự án và chạy lệnh:
* **Chạy trực tiếp qua Maven:**
  ```powershell
  mvn clean compile exec:java
  ```
* **Đóng gói thành file JAR tự chạy (chứa mọi thư viện phụ thuộc):**
  ```powershell
  mvn clean package
  ```
  Sau khi đóng gói, file JAR sẽ nằm trong thư mục `target`. Chạy file này bằng lệnh:
  ```powershell
  java -jar target/keyboard-remapper-1.0-SNAPSHOT-jar-with-dependencies.jar
  ```

---

## Lưu ý quan trọng
> [!IMPORTANT]
> **Quyền Chạy Chương Trình (Administrator):**
> Cơ chế Native Hook của Windows quy định rằng ứng dụng lắng nghe sự kiện phím phải chạy với quyền bằng hoặc cao hơn ứng dụng đang được focus. Nếu bạn đang nhập liệu vào một chương trình chạy dưới quyền Administrator (ví dụ: Command Prompt chạy Admin, Task Manager, v.v.), bạn cần chạy chương trình Java này dưới quyền Administrator (Run as Administrator) để nó hoạt động tốt.
