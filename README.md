# ShuttleHub — Hệ thống Quản lý Lịch Đặt Sân Cầu Lông (COS141 — J2EE)

Ứng dụng Web quản lý lịch đặt sân cầu lông xây dựng bằng **Java 21 & Spring Boot 4.2.0** cho Đồ án cuối kỳ học phần **Phát triển ứng dụng với J2EE (`COS141`)** — Khoa CNTT, Trường Đại học Công nghệ TP.HCM (HUTECH).

---

## 1. Công nghệ & Kiến trúc

| Thành phần | Công nghệ / Phiên bản | Vai trò |
|---|---|---|
| **Ngôn ngữ & Runtime** | Java 21 (tương thích JDK 21 & JDK 25) | Ngôn ngữ lập trình chính |
| **Framework** | Spring Boot **4.2.0** (`spring-boot-starter-parent`) | Nền tảng ứng dụng Web & DI |
| **Web & Giao diện** | Spring Web MVC + Thymeleaf 3.1 + Bootstrap 5.3 + Chart.js 4 | Render phía server + lưới lịch tương tác |
| **Truy cập dữ liệu** | Spring Data JPA + Hibernate 7 | ORM, `@EntityGraph`, `Page<T>`, `Pageable` |
| **Bảo mật** | Spring Security (`BCryptPasswordEncoder`, CSRF, RBAC) | Xác thực & phân quyền `CUSTOMER` / `ADMIN` |
| **Kiểm tra dữ liệu** | Spring Boot Validation (`jakarta.validation`) | Xác thực form đăng ký, CRUD, đặt sân |
| **Cơ sở dữ liệu** | MySQL 8 (mặc định), H2 In-Memory (`h2`), PostgreSQL (`prod`) | Lưu trữ 7 bảng chuẩn hóa 3NF |
| **Triển khai** | Maven Wrapper (`mvnw`), Docker, Docker Compose, Render (`render.yaml`) | Đóng gói & chạy trực tuyến |

---

## 2. Tính năng nổi bật

1. **Lưới lịch đặt sân trực quan (6 Sân × 18 Khung giờ 05:00–23:00)**:
   - Hiển thị trạng thái trực tiếp từng ô: **Trống**, **Đang chọn**, **Đã đặt**, **Đã qua giờ**, **Bảo trì**.
   - Hỗ trợ chọn nhiều khung giờ trên cùng 1 sân, tự động tính giá động theo khung giờ và cộng dịch vụ đi kèm.
2. **Bảng giá động linh hoạt (`PricingRule`)**:
   - Phân tách tự động Ngày thường (T2–T6: Sáng sớm giảm 20k, Hành chính giá gốc, Giờ vàng 17h–21h phụ thu +40k, Giờ muộn +10k) và Cuối tuần (T7–CN: +30k).
3. **Cơ chế Chống đặt trùng lịch 2 lớp (Anti Double-Booking)**:
   - Tầng ứng dụng: kiểm tra nguyên tử trong `@Transactional`.
   - Tầng CSDL: ràng buộc `UNIQUE` trên cột `slot_lock_key` (`"{courtId}_{yyyy-MM-dd}_{startHour}"`). Khi hủy đơn, hệ thống set `slot_lock_key = NULL` để giải phóng khung giờ ngay lập tức mà vẫn lưu toàn vẹn lịch sử hủy.
4. **Dịch vụ phụ trợ & Quản lý tồn kho tự động**:
   - Đặt kèm thuê vợt Yonex/Lining, ống cầu, nước điện giải; tự động trừ kho khi đặt và hoàn kho khi hủy đơn.
5. **Thanh toán mô phỏng & Chính sách hủy sân**:
   - Hỗ trợ thanh toán tại quầy hoặc chuyển khoản **VietQR** (kèm biên nhận điện tử và mã QR mô phỏng).
   - Khách hàng được tự hủy đơn trực tuyến nếu còn trước giờ chơi tối thiểu **2 tiếng**.
6. **Cổng Quản trị Admin toàn diện (`/admin`)**:
   - **Dashboard Chart.js**: KPI doanh thu ngày/tháng, tỷ lệ lấp đầy sân `%`, biểu đồ doanh thu 7 ngày và cơ cấu doanh thu theo từng sân.
   - **Quản lý đơn đặt (chuẩn Bài 7.1 COS141)**: tìm kiếm đa điều kiện, sắp xếp, phân trang phía CSDL, giới hạn `maxPageSize = 20`, whitelist cột sắp xếp và kẹp trang an toàn không văng lỗi 500.
   - **Đặt hộ khách vãng lai tại quầy**, duyệt đơn, check-in, xác nhận thanh toán, hoàn tất, hủy đơn.
   - **CRUD đầy đủ**: Sân cầu lông, Bảng giá khung giờ, Dịch vụ phụ trợ và Quản lý tài khoản người dùng.

---

## 3. Tài khoản Demo mặc định (Tự động khởi tạo bởi `DataSeeder`)

| Vai trò | Tên đăng nhập | Mật khẩu | Phạm vi truy cập |
|---|---|---|---|
| **Quản trị viên (`ADMIN`)** | `admin` | `Admin@123` | Toàn quyền `/admin/**` + đặt sân |
| **Khách hàng (`CUSTOMER`)** | `khach1` | `123456` | Đặt sân, lịch sử đơn, hủy sân, hồ sơ |
| **Khách hàng (`CUSTOMER`)** | `khach2` | `123456` | Đặt sân, lịch sử đơn, hủy sân, hồ sơ |

---

## 4. Hướng dẫn Cài đặt & Chạy chương trình

### Yêu cầu môi trường
- **Java JDK 21** trở lên (đã kiểm chứng chạy tốt trên JDK 21 & JDK 25).
- **MySQL 8 / Laragon / XAMPP** (cho chế độ mặc định), hoặc không cần cài DB nếu chạy chế độ dự phòng **H2**.
- Không cần cài sẵn Maven toàn cục vì dự án đi kèm **Maven Wrapper** (`mvnw.cmd` / `./mvnw`).

### Cách 1: Chạy với MySQL cục bộ (Mặc định theo giáo trình COS141)
1. Bật **Laragon** hoặc **XAMPP** để khởi chạy dịch vụ MySQL trên cổng `3306` (user `root`, mật khẩu rỗng). Database `badminton_db` sẽ được tạo tự động nhờ `createDatabaseIfNotExist=true`.
2. Mở terminal tại thư mục `badminton-booking` và chạy:
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```
3. Truy cập trình duyệt tại: `http://localhost:8080`

### Cách 2: Chạy nhanh bằng Profile dự phòng H2 (Không cần bật MySQL)
```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=h2"
```
- Ứng dụng: `http://localhost:8080`
- H2 Web Console: `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:badminton_db`, User: `sa`, Password: để trống).

### Cách 3: Đóng gói JAR & chạy độc lập
```powershell
.\mvnw.cmd clean package
java -jar target/badminton-booking-1.0.0.jar --spring.profiles.active=h2
```

### Cách 4: Chạy bằng Docker Compose (App + MySQL 8.4)
```powershell
docker compose up --build
```

---

## 5. Hướng dẫn Kiểm thử Tự động

```powershell
.\mvnw.cmd test
```
Bộ kiểm thử bao phủ 3 tầng:
- `BookingRepositoryTest` (`@DataJpaTest`): ràng buộc `UNIQUE` `slot_lock_key`, giải phóng khóa khi hủy, lọc/phân trang và tổng hợp doanh thu.
- `PricingAndValidatorTest` (JUnit 5): tính giá giờ sáng/thường/vàng/cuối tuần và chuẩn hóa tham số phân trang không hợp lệ.
- `BookingServiceIntegrationTest` (`@SpringBootTest`): đặt sân kèm dịch vụ & trừ kho, chống đặt trùng, quy tắc tự hủy 2 tiếng & hoàn kho, quy trình đặt hộ vãng lai.
- `SecurityAndWebMvcTest` (`@SpringBootTest` + `MockMvc` + Spring Security): kiểm tra quyền truy cập Guest / Customer / Admin (`403`) và xử lý an toàn tham số phân trang sai.

---

## 6. Hướng dẫn Triển khai Trực tuyến Miễn phí lên Render.com (5 phút)

1. Đẩy thư mục `badminton-booking` lên một repository **Public** trên **GitHub**.
2. Đăng nhập [https://render.com](https://render.com) → chọn **New +** → **Blueprint** (hoặc **Web Service** chọn Runtime **Docker**).
3. Kết nối repository GitHub vừa tạo — Render sẽ tự đọc file [`render.yaml`](render.yaml) và [`Dockerfile`](Dockerfile), build JAR bằng JDK 21 và cấp ngay đường dẫn HTTPS dạng `https://shuttlehub-badminton-booking.onrender.com`.
4. *(Tùy chọn)* Nếu muốn gắn PostgreSQL/MySQL ngoài, thêm các biến môi trường `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`, `SPRING_DATASOURCE_DRIVER` trong mục **Environment** của Render.
