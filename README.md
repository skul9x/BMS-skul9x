# ⚡ Ứng dụng Giám sát & Điều khiển JK-BMS Thời gian thực (`BMS-skul9x`)

[![Android](https://img.shields.io/badge/Nền_tảng-Android%208.0%2B%20(API%2026%2B)-3DDC84?style=flat-square&logo=android)](https://www.android.com/)
[![Kotlin](https://img.shields.io/badge/Ngôn_ngữ-Kotlin%202.0.21-7F52FF?style=flat-square&logo=kotlin)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/Giao_diện-Jetpack%20Compose%20Material%203-4285F4?style=flat-square&logo=jetpackcompose)](https://developer.android.com/jetpack/compose)
[![Kiến trúc](https://img.shields.io/badge/Kiến_trúc-Clean%20Architecture%20%2B%20MVI-brightgreen?style=flat-square)](https://developer.android.com/topic/architecture)
[![Giấy phép](https://img.shields.io/badge/Giấy_phép-MIT-blue?style=flat-square)](LICENSE)

Ứng dụng Android hiện đại, mượt mà và hiệu năng cao được xây dựng hoàn toàn bằng **Kotlin** và **Jetpack Compose (Material 3)**, chuyên dụng để giám sát dữ liệu đo xa (telemetry), kiểm tra điện áp từng cell pin, quản lý cảnh báo an toàn và điều khiển các khóa điện tử MOSFET của mạch quản lý pin thông minh **Jikong (JK-BMS)** qua kết nối Bluetooth Low Energy (BLE).

---

## 🌟 Tính Năng Nổi Bật

### 🔋 1. Giám Sát Thông Số Pin Thời Gian Thực
- **Đo lường điện áp & dòng điện độ chính xác cao:** Hiển thị liên tục Điện áp tổng pack pin ($V$), Dòng điện sạc/xả ($A$), Công suất tức thời ($W$), và Phần trăm dung lượng pin ($SoC\%$).
- **Theo dõi tuổi thọ & dung lượng:** Dung lượng khả dụng ($Ah$), Dung lượng thiết kế ($Ah$), Số chu kỳ sạc/xả (Cycle Count), Tổng dung lượng tích lũy, Tình trạng sức khỏe pin ($SoH\%$) và Thời gian hoạt động liên tục (Uptime).
- **Cảm biến nhiệt độ đa điểm:** Đọc nhiệt độ khối công suất Power MOSFET, Cảm biến nhiệt 1 và Cảm biến nhiệt 2 (hỗ trợ hiển thị nhiệt độ âm dưới $0^\circ\text{C}$).

### 📊 2. Trực Quan Hóa Điện Áp Từng Cell Pin & Cân Bằng Chủ Động
- **Lưới hiển thị Cell thích ứng:** Hỗ trợ từ 4S đến 32S (cho pin LiFePO4, Lithium-ion NMC, LTO).
- **Tự động làm nổi bật các chỉ số quan trọng:**
  - **Cell điện áp cao nhất ($V_{max}$):** Đánh dấu màu Xanh Ngọc (Emerald Green).
  - **Cell điện áp thấp nhất ($V_{min}$):** Đánh dấu màu Vàng Cảnh Báo (Amber Warning).
  - **Độ lệch điện áp ($\Delta V$):** Tính toán tức thời mức chênh lệch giữa cell cao nhất và thấp nhất theo đơn vị millivolt ($mV$).
  - **Điện áp trung bình ($V_{avg}$):** Giá trị điện áp trung bình toàn bộ pack pin.
- **Trạng thái Cân bằng chủ động (Active Balancing):** Huy hiệu (Badge) phát sáng động ngay trên cell đang được truyền năng lượng cân bằng.

### 🎛️ 3. Điều Khiển Khóa MOSFET & Mạch Cân Bằng
- **Khóa Sạc (Charge MOS):** Bật/tắt cổng sạc an toàn qua mã lệnh `0x1D`.
- **Khóa Xả (Discharge MOS):** Bật/tắt cổng cấp nguồn tải ra qua mã lệnh `0x1E`.
- **Cân Bằng Chủ Động (Active Balancer):** Kích hoạt/ngắt mạch cân bằng chủ động qua mã lệnh `0x1F`.
- **Phản hồi trạng thái tức thời:** Cập nhật giao diện ngay khi BMS xác nhận lệnh.

### 🛡️ 4. Trung Tâm Cảnh Báo & Chẩn Đoán An Toàn
- **Bộ giải mã cờ lỗi tự động:** Phân tích bitmask 16 bit từ BMS và hiển thị cảnh báo trực quan:
  - Quá áp pack pin (Pack Overvoltage - OVP) & Thấp áp pack pin (Pack Undervoltage - UVP)
  - Quá áp từng cell & Thấp áp từng cell
  - Quá nhiệt MOSFET & Quá nhiệt/quá lạnh cell pin
  - Quá dòng sạc & Quá dòng xả
  - Bảo vệ ngắn mạch & Cảnh báo dung lượng thấp

### 📡 5. Radar Quét BLE Độ Trễ Thấp & Tự Động Kết Nối Lại
- **Radar trực quan:** Hiệu ứng sóng radar mở rộng hiển thị các thiết bị JK-BMS xung quanh.
- **Chỉ số sóng RSSI:** Hiển thị cường độ tín hiệu $dBm$ kèm phân loại chất lượng sóng (Rất tốt, Tốt, Trung bình, Yếu).
- **Thương lượng MTU cao (512 bytes):** Tối ưu hóa băng thông nhận gói tin không bị nghẽn.
- **Tự động kết nối lại (Auto-Reconnect):** Cơ chế Reconnect thông minh theo hàm số mũ (1s, 2s, 4s, 8s, 16s) khi mất kết nối đột ngột ngoài tầm sóng.

### 🎮 6. Trình Giả Lập Virtual JK-BMS Tích Hợp (Demo Mode)
- **Trải nghiệm tức thì không cần phần cứng:** Cho phép dùng thử toàn bộ chức năng bảng điều khiển, biểu đồ, nút gạt switch ngay trên app.
- **Tổng hợp luồng dữ liệu chuẩn:** Tạo khung nhị phân 300 bytes mô phỏng chuẩn xác dao động điện áp 16 cell, dòng nạp xả, nhiệt độ và phân mảnh gói tin BLE MTU 20 bytes / 128 bytes.

---

## 🏗️ Kiến Trúc Hệ Thống & Công Nghệ

Dự án áp dụng chặt chẽ mô hình **Clean Architecture** kết hợp mô hình quản lý trạng thái **MVI (Model-View-Intent)** với luồng dữ liệu một chiều (Unidirectional Data Flow - UDF):

```
┌─────────────────────────────────────────────────────────────────┐
│                    Presentation Layer (UI)                      │
│     Jetpack Compose (Material 3) + BmsViewModel (StateFlow)     │
└────────────────────────────────▲────────────────────────────────┘
                                 │ (BmsUiState / BmsUiIntent)
┌────────────────────────────────┴────────────────────────────────┐
│                          Domain Layer                           │
│   UseCases (ScanDevices, ConnectBms, ObserveTelemetry, Switch)  │
│   Repository Interface (BmsRepository)                          │
└────────────────────────────────▲────────────────────────────────┘
                                 │
┌────────────────────────────────┴────────────────────────────────┐
│                           Data Layer                            │
│  ├─ BLE Core: BleConnectionManager, BleScanner, GattQueue       │
│  ├─ Protocol Engine: JkFrameParser, JkChecksum, JkCommand       │
│  ├─ Packet Assembler: JkPacketAssembler (Ghép mảnh BLE MTU)     │
│  └─ Virtual Simulator: MockJkBmsEngine (Giả lập phần cứng)      │
└─────────────────────────────────────────────────────────────────┘
```

- **Giao diện người dùng:** Jetpack Compose Material 3 với bảng màu High-Tech Dark Energy (`DarkSlateBg #0D1117`, `CardSurface #161B22`, `CyanAccent #00E5FF`, `EmeraldGreen #00E676`).
- **Xử lý bất đồng bộ:** Kotlin Coroutines, `StateFlow`, `SharedFlow`.
- **Bluetooth Low Energy:** Triển khai hàng đợi `GattQueue` tuần tự hóa các tác vụ đọc/ghi/cccd để ngăn chặn triệt để lỗi xung đột GATT Status 133.
- **Bộ giải mã nhị phân:** Bộ parser thuần Kotlin không phụ thuộc framework Android, tốc độ giải mã cực nhanh.

---

## 📡 Đặc Tả Giao Thức Jikong (JK-BMS BLE)

| Thông số | Giá trị quy chuẩn |
|---|---|
| **Service UUID** | `0000ffe0-0000-1000-8000-00805f9b34fb` (`0xFFE0`) |
| **Characteristic UUID** | `0000ffe1-0000-1000-8000-00805f9b34fb` (`0xFFE1`) |
| **Thuộc tính** | Read, Write Without Response, Notify |
| **Notification Descriptor** | CCCD `00002902-0000-1000-8000-00805f9b34fb` (`0x2902`) |
| **Tiền tố khung (Preamble)** | `0x55 0xAA 0xEB 0x90` |
| **Độ dài khung dữ liệu** | `300 bytes` (Byte kiểm tra CRC tại index 299) |
| **Công thức Checksum** | Modulo-256 additive: `Tổng các byte từ 0 đến 298 & 0xFF` |

### Tự động nhận diện phiên bản phần cứng (Hardware Version)
- **`0x01` (JK04):** Phiên bản phần cứng $\le 3.0$ (Base offset).
- **`0x02` (JK02 24S):** Phiên bản phần cứng $6.0 \rightarrow 10.x$ (Base offset, hỗ trợ tối đa 24 cell).
- **`0x03` (JK02 32S):** Phiên bản phần cứng $\ge 11.0$ (Tự động dịch chuyển dynamic offset $+32\text{ bytes}$, hỗ trợ tối đa 32 cell).

---

## 📂 Cấu Trúc Thư Mục Dự Án

```
com.example.bms_skul9x/
├── BmsApplication.kt                   # Khởi tạo DI và App Container
├── MainActivity.kt                     # Activity chính & Xin quyền BLE runtime
├── data/
│   ├── ble/                            # Trình quản lý Bluetooth Low Energy
│   │   ├── BleConnectionManager.kt     # Kết nối GATT, MTU & Auto-reconnect
│   │   ├── BleScanner.kt               # Quét thiết bị BLE độ trễ thấp
│   │   ├── GattQueue.kt                # Hàng đợi tuần tự hóa tác vụ GATT
│   │   ├── GattUuids.kt                # UUID Service, Characteristic & CCCD
│   │   └── model/                      # Trạng thái kết nối, model thiết bị
│   ├── mock/
│   │   └── MockJkBmsEngine.kt          # Trình giả lập khung truyền 300B JK-BMS
│   ├── protocol/                       # Bộ giải mã nhị phân giao thức JK
│   │   ├── JkChecksum.kt               # Tính toán & kiểm tra Modulo-256 CRC
│   │   ├── JkCommandBuilder.kt         # Tạo byte lệnh truy vấn & toggle switch
│   │   ├── JkFrameParser.kt            # Giải mã khung 300 bytes sang Model dữ liệu
│   │   ├── JkPacketAssembler.kt        # Ghép mảnh gói tin BLE (20B/128B -> 300B)
│   │   └── model/                      # JkBmsTelemetry, CellVoltage, Alarms, SwitchState
│   └── repository/
│       └── BmsRepositoryImpl.kt        # Hiện thực Repository hợp nhất BLE & Simulator
├── domain/
│   ├── repository/
│   │   └── BmsRepository.kt            # Domain Interface trừu tượng hóa Repository
│   └── usecase/                        # Các UseCase độc lập
│       ├── ConnectBmsUseCase.kt
│       ├── ControlBmsSwitchUseCase.kt
│       ├── ObserveTelemetryUseCase.kt
│       └── ScanDevicesUseCase.kt
├── ui/
│   ├── components/                     # Các linh kiện UI tái sử dụng (Gauge, Card, Tile)
│   ├── navigation/                     # Điều hướng màn hình (Scan <-> Dashboard)
│   │   └── BmsNavHost.kt
│   ├── screen/
│   │   ├── dashboard/                  # Bảng điều khiển thời gian thực & Lưới Cell
│   │   │   ├── BmsDashboardScreen.kt
│   │   │   ├── BmsStatusSection.kt
│   │   │   └── CellVoltagesGrid.kt
│   │   └── scan/                       # Màn hình Radar quét thiết bị & Nút Demo Mode
│   │       └── DeviceScanScreen.kt
│   ├── theme/                          # Bảng màu Material 3, Typography & Theme
│   │   ├── Color.kt
│   │   ├── Theme.kt
│   │   └── Type.kt
│   └── viewmodel/                      # Quản lý trạng thái MVI
│       ├── BmsUiIntent.kt              # Các Intent hành động người dùng
│       ├── BmsUiState.kt               # State bất biến chứa toàn bộ dữ liệu UI
│       └── BmsViewModel.kt             # Xử lý Intent và phát StateFlow
└── util/
    └── BlePermissionHelper.kt          # Quản lý quyền Bluetooth trên Android 12+
```

---

## 🚀 Hướng Dẫn Cài Đặt & Biên Dịch (Build)

### Yêu cầu môi trường:
- **Android Studio:** Bản Koala / Ladybug hoặc mới hơn.
- **JDK:** Java 17 trở lên.
- **Android SDK:** Compile SDK `35`, Target SDK `35`, Min SDK `26` (Android 8.0 Oreo).

### Các bước biên dịch:

1. **Clone repository:**
   ```bash
   git clone https://github.com/skul9x/BMS-skul9x.git
   cd BMS-skul9x
   ```

2. **Chạy bộ kiểm thử tự động (Unit & Integration Tests):**
   ```bash
   ./gradlew testDebugUnitTest
   ```

3. **Biên dịch file APK Debug:**
   ```bash
   ./gradlew assembleDebug
   ```
   File APK sau khi build nằm tại đường dẫn:
   `app/build/outputs/apk/debug/app-debug.apk`

---

## 🧪 Kiểm Thử & Đảm Bảo Chất Lượng

Dự án được bảo đảm bởi hệ thống kiểm thử toàn diện:
- **Kiểm thử giao thức:** Xác minh thuật toán tính Modulo-256 CRC, tự động dịch chuyển offset 32S, đóng gói byte lệnh điều khiển.
- **Kiểm thử ghép mảnh MTU:** Mô phỏng tiếp nhận các mảnh gói tin ngẫu nhiên (20B, 50B, 128B) và ghép thành công khung 300 bytes hoàn chỉnh.
- **Stress Test hiệu năng cao:** Xử lý liên tục **10.000 khung truyền (150.000 mảnh gói tin BLE)** với tỷ lệ thành công 100%, không rò rỉ bộ nhớ.
- **Kiểm thử tích hợp End-to-End:** Kiểm tra toàn bộ luồng từ lúc khởi tạo giả lập BLE đến khi hiển thị chính xác lên `BmsUiState` và điều khiển đóng cắt switch.

---

## 📄 Giấy Phép (License)

Dự án được phát hành theo giấy phép mã nguồn mở [MIT License](LICENSE).

---

*Thiết kế chuyên dụng cho các hệ thống lưu trữ năng lượng mặt trời (Solar ESS), xe điện (EV) và pin lưu trữ DIY.*
