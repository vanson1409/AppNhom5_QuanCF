# ☕ AppNhom5_QuanCF – Ứng Dụng Android Đặt Món & Quản Lý Vận Hành Quán Cà Phê

![Platform](https://img.shields.io/badge/Platform-Android%207.0%2B%20(API%2024%2B)-3DDC84?logo=android&logoColor=white)
![Language](https://img.shields.io/badge/Language-Java%20Native-ED8B00?logo=openjdk&logoColor=white)
![Database](https://img.shields.io/badge/Database-SQLite%20v5%20(10%20Tables)-003B57?logo=sqlite&logoColor=white)
![Course](https://img.shields.io/badge/TDMU-LING189-1B5E20)

Đồ án môn học **Phát triển ứng dụng di động (LING189)** thực hiện tại **Viện Công nghệ số – Trường Đại học Thủ Dầu Một (TDMU)**.  
Hệ thống số hóa quy trình vận hành quán cà phê quy mô vừa và nhỏ trên nền tảng Android thuần Java, phân quyền 3 vai trò (**Khách hàng `USER` – Nhân viên `STAFF` – Quản trị viên `ADMIN`**) trên cùng một cơ sở dữ liệu quan hệ cục bộ SQLite.

---

## 👨‍🏫 Thông Tin Đồ Án & Nhóm Thực Hiện (Nhóm 5)

- **Giảng viên hướng dẫn:** Th.S Nguyễn Kim Duy
- **Học kỳ:** Học kỳ 1 – Năm học 2026–2027

| STT | Họ và tên | MSSV | Lớp | Vai trò & Phân hệ phụ trách |
| :-: | :--- | :---: | :---: | :--- |
| 1 | **Phạm Trần Văn Sơn** | `2324802010117` | `D23CNTT02` | **Leader** • Kiến trúc hệ thống, CSDL SQLite, Luồng Khách hàng, Giỏ hàng, VietQR & tối ưu ảnh `LruCache` |
| 2 | **Phạm Xuân Hải** | `2324801030085` | `D23KTPM` | **Developer** • CSDL SQLite, Kho nguyên vật liệu, Lịch sử Thẻ kho, Công thức pha chế BOM & Quầy Nhân viên |
| 3 | **Đặng Hữu Vũ** | `2324801030111` | `D23KTPM` | **Developer** • Lưới lịch tuần 7×3, Xếp ca 2 vị trí, 3 Bậc lương, Quản lý tài khoản & Thống kê xuất `.CSV` |

---

## 🚀 4 Trụ Cột Nghiệp Vụ Cốt Lõi

1. **Đặt món cá nhân hóa & Thanh toán VietQR động (`USER`):**
   - Tìm kiếm tức thời (`TextWatcher`), lọc theo 5 nhóm danh mục, xem ảnh chụp đồ uống thực tế.
   - Tùy chọn kích cỡ ly **Size S (+0đ), Size M (+5.000đ), Size L (+10.000đ)** và tích chọn nhiều loại Topping đi kèm.
   - Hỗ trợ mã ưu đãi tại giỏ hàng: `NHOM5` (giảm 15%), `GIAM10K` (giảm 10.000đ), `SVTDMU` (giảm 20%).
   - Sinh mã QR chuyển khoản ngân hàng qua chuẩn QuickLink **VietQR (MBBank)** khớp số tiền thực trả và nội dung đơn hàng.

2. **Đối soát thanh toán & Quản lý Kho theo định mức Công thức BOM (`STAFF` & `ADMIN`):**
   - Tách riêng **Trạng thái xử lý pha chế** (`CHO_DUYET`, `DANG_PHA`, `HOAN_THANH`, `DA_HUY`) và **Trạng thái thanh toán** (`CHUA_THANH_TOAN`, `CHO_XAC_NHAN_QR`, `DA_THANH_TOAN`) kèm đẩy thông báo `NotificationCompat`.
   - Quản lý 13 mặt hàng nguyên vật liệu thuộc 4 nhóm vật tư, cảnh báo đỏ khi chạm định mức tồn tối thiểu (`min_stock`).
   - Tự động khấu trừ tồn kho theo công thức chuẩn BOM ngay khi đơn chuyển sang **Hoàn thành** (nhân hệ số Size S = `1.0x`, M = `1.2x`, L = `1.4x`; bao bì đơn vị `cái` giữ `1.0x` + cộng lượng Topping), lưu vết phiếu `XUAT_PHA_CHE` vào Thẻ kho và tự động chuyển món sang `Tạm hết` nếu thiếu nguyên liệu.

3. **Lưới lịch tuần 7×3, Xếp ca 2 vị trí, Chấm công két tiền & 3 Bậc lương (`STAFF` & `ADMIN`):**
   - Nhân viên chạm chọn buổi rảnh trực tiếp trên ma trận **7 ngày × 3 ca (21 ô)** cho tuần hiện tại hoặc tuần kế tiếp.
   - Admin điều phối mỗi buổi đủ 2 vị trí bắt buộc (**1 Thu ngân `GIU_CASH` + 1 Pha chế `PHA_CHE`**), ưu tiên nhân sự báo rảnh lên đầu danh sách và chặn xếp trùng một người giữ cả 2 vị trí trong cùng ca.
   - Vị trí **Pha chế** chấm công 1 chạm; vị trí **Giữ Cash** nhập tiền lẻ đầu ca và kiểm đếm tiền mặt cuối ca để đối soát Khớp/Lệch két.
   - Xét duyệt 3 bậc lương chuẩn: **Thử việc (`17.000đ/giờ`)**, **Chính thức (`21.000đ/giờ`)**, **Lâu năm (`25.000đ/giờ`)**.

4. **Kế toán Lợi nhuận ròng & Xuất báo cáo `.CSV` tiếng Việt (`ADMIN`):**
   - Hạch toán: `Lợi nhuận ròng = Doanh thu đơn hoàn thành − Chi phí nhập kho − Quỹ lương nhân viên`.
   - Xếp hạng doanh thu theo từng món hoặc danh mục (`INNER JOIN` + `GROUP BY`).
   - Xuất báo cáo tổng hợp 5 bảng ra tệp `.CSV` đính kèm `UTF-8 BOM` (hiển thị đúng tiếng Việt trên Excel), tuân thủ `Scoped Storage` (`MediaStore.Downloads` & `Storage Access Framework`) trên Android 10–15.

---

## 🗄️ Kiến Trúc Cơ Sở Dữ Liệu (`QuanCF_Nhom5.db` – SQLite Version 5)

Hệ thống gồm **10 bảng quan hệ** chia thành 3 cụm nghiệp vụ, sử dụng `SQLite Transaction` để bảo toàn tính nguyên tử (ACID):

- **Cụm Tài khoản & Bán hàng (4 bảng):** `Users`, `Products`, `Orders`, `OrderDetails`
- **Cụm Kho vật tư & Công thức BOM (3 bảng):** `Ingredients`, `ProductRecipes`, `StockTransactions`
- **Cụm Lịch tuần, Xếp ca & Bảng lương (3 bảng):** `ShiftRegistrations`, `WorkSchedules`, `ShiftLogs`

---

## 📱 Danh Sách 18 Màn Hình (Activities)

- **Xác thực & Khách hàng (6 màn hình):** `LoginActivity`, `RegisterActivity`, `MainActivity`, `ProductDetailActivity`, `CartActivity`, `OrderHistoryActivity`
- **Quầy Nhân viên (3 màn hình):** `StaffDashboardActivity`, `StaffProductActivity`, `StaffShiftActivity`
- **Kho & Công thức BOM (3 màn hình):** `InventoryActivity`, `StockHistoryActivity`, `AdminRecipeActivity`
- **Quản trị Hệ thống Admin (6 màn hình):** `AdminDashboardActivity`, `AdminProductActivity`, `AdminOrderActivity`, `AdminShiftActivity`, `AdminUserActivity`, `AdminStatActivity`

---

## 🔑 Tài Khoản Demo Kiểm Thử Nhanh

Ngay tại màn hình **Đăng nhập (`LoginActivity`)**, ứng dụng tích hợp sẵn **3 nút chọn nhanh vai trò Demo** ở cuối biểu mẫu để chuyển đổi kiểm thử tức thời mà không cần nhập phím thủ công:

| Vai trò | Tên đăng nhập (`username`) | Quyền hạn kiểm thử |
| :--- | :---: | :--- |
| **Quản trị viên (`ADMIN`)** | `admin` | Toàn quyền hệ thống, Thực đơn & BOM, Xếp ca, 3 Bậc lương, Nhân sự, Lợi nhuận & CSV |
| **Nhân viên (`STAFF`)** | `nv1` / `nv2` / `nv3` | Quầy nhân viên, Gạt Còn/Hết món, Lưới lịch tuần 7×3, Check-in/Out két tiền, Nhập/Xuất kho |
| **Khách hàng (`USER`)** | `khach` | Lọc thực đơn, Tùy chọn Size & Topping, Áp mã Voucher, Quét VietQR & Lịch sử đơn |

*(Mật khẩu mặc định của các tài khoản mẫu trong `seedData()`: `123`)*

---

## 🛠️ Hướng Dẫn Cài Đặt & Chạy Dự Án

1. Clone kho mã nguồn về máy:
   ```bash
   git clone [https://github.com/vanson1409/AppNhom5_QuanCF.git](https://github.com/vanson1409/AppNhom5_QuanCF.git)
