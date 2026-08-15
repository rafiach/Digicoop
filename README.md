# 🛒 DigiCoop — Smart Cashier with Object Detection

DigiCoop adalah aplikasi Android (Kotlin + Jetpack Compose) yang mengotomatiskan proses checkout kasir di koperasi/toko retail menggunakan **deteksi objek berbasis YOLO** dan **pengenalan suara**. Alih-alih memindai barcode satu per satu, kasir cukup memotret barang belanja dan sistem akan mengenali produk, menghitung jumlah, lalu membuat struk transaksi secara otomatis.

Proyek ini merupakan tugas akhir (skripsi) di bidang computer vision terapan untuk sistem kasir digital.

## ✨ Fitur

- **📷 Deteksi Objek On-device (YOLO + TFLite)** — Model YOLO yang dikonversi ke TensorFlow Lite berjalan langsung di perangkat (dengan NNAPI delegate) untuk mengenali produk dari foto kamera secara real-time, tanpa harus terkoneksi internet untuk inferensinya.
- **🎙️ Pengenalan Suara** — Rekam perintah suara (disimpan sebagai WAV 16kHz mono) dan kirim ke backend untuk dikonversi menjadi daftar item belanja — alternatif input selain kamera.
- **🧾 Daftar Belanja & Struk Otomatis** — Hasil deteksi/suara masuk ke daftar belanja (tersimpan lokal via Room DB), lalu dihitung otomatis menjadi struk transaksi lengkap dengan total harga.
- **🔍 Pencarian Produk** — Query produk ke backend berdasarkan kata kunci.
- **💳 Sinkronisasi Transaksi** — Setiap transaksi dikirim ke backend dan menghasilkan nomor invoice.
- **📸 Live Camera (CameraX)** — Alur pemotretan barang menggunakan CameraX, dengan tampilan hasil foto beserta bounding box deteksi.

### Produk yang Dikenali (kelas model saat ini)
`ades`, `aqua`, `floridina`, `milku`, `mizone`, `orange water`, `pocari`, `teh pucuk`, `ultrajaya kacang hijau`, `ultramilk`

## 🛠️ Tech Stack

| Kategori | Teknologi |
|---|---|
| Bahasa | Kotlin |
| UI Toolkit | Jetpack Compose (Material 3), Navigation Compose |
| Computer Vision | TensorFlow Lite (model YOLO custom, NNAPI delegate) |
| Kamera | CameraX |
| Audio | AudioRecord (native, PCM → WAV) |
| Networking | Retrofit2 + OkHttp (REST API ke backend) |
| Local Storage | Room Database |
| Backend | REST API terpisah (endpoint deteksi gambar, audio, produk, & transaksi) |

## 📸 Screenshot

| Menu Utama | Deteksi Kamera | Struk |
|---|---|---|
| <img width="575" height="1280" alt="WhatsApp Image 2026-07-09 at 15 27 38" src="https://github.com/user-attachments/assets/363cd950-eac6-4c1c-9516-d180a3896480" /> | <img width="575" height="1280" alt="WhatsApp Image 2026-07-09 at 15 27 39" src="https://github.com/user-attachments/assets/c99d9691-1fec-48be-8945-23fdf0640b58" /> | <img width="575" height="1280" alt="WhatsApp Image 2026-07-09 at 15 27 40" src="https://github.com/user-attachments/assets/60aac364-e0d5-427b-a971-b6ca041c26a5" /> |

## 🔗 Integrasi Backend

Aplikasi ini adalah **client mobile** yang membutuhkan backend REST API terpisah (tidak termasuk dalam repo ini) dengan endpoint berikut:

| Endpoint | Method | Fungsi |
|---|---|---|
| `/api/detect/` | POST (multipart) | Deteksi objek dari gambar, mengembalikan daftar item & ringkasan |
| `/api/imgbbox/` | POST (multipart) | Mengembalikan gambar dengan anotasi bounding box |
| `/api/audio/` | POST (multipart) | Konversi rekaman suara menjadi ringkasan item belanja |
| `/api/produk/` | GET | Pencarian produk berdasarkan kata kunci |
| `/api/transaksi/` | POST | Membuat transaksi & menghasilkan invoice |

Base URL backend saat ini masih hardcoded ke alamat IP lokal (`RetrofitClient.kt`) — sesuaikan dengan alamat server backend kamu sebelum build.

## 🚀 Cara Menjalankan

### Prasyarat
- Android Studio (mendukung Kotlin & KSP terbaru)
- Android device/emulator dengan kamera & mikrofon, minimum SDK 27
- Backend API (Django/REST atau setara) yang sudah berjalan dan bisa diakses dari perangkat

### Instalasi

```bash
# 1. Clone repository
git clone https://github.com/rafiach/Digicoop.git
cd Digicoop

# 2. Sesuaikan BASE_URL backend di:
#    app/src/main/java/com/madmad/kusir/backend/RetrofitClient.kt

# 3. Buka project di Android Studio, sync Gradle, lalu Run
```

### 🔑 Izin yang Dibutuhkan

| Izin | Kegunaan |
|---|---|
| `CAMERA` | Memotret produk untuk deteksi objek |
| `RECORD_AUDIO` | Merekam perintah suara |
| `INTERNET` | Komunikasi dengan backend API |
| `READ/WRITE_EXTERNAL_STORAGE` (maxSdk 32) | Menyimpan file foto/audio sementara |

## 🗺️ Roadmap

- [ ] Base URL backend yang configurable (belum hardcoded)
- [ ] Peningkatan akurasi model untuk kelas produk yang lebih beragam (saat ini terbatas 10 jenis minuman)
- [ ] Riwayat transaksi di dalam aplikasi

## 👤 Author

- **Rafi Achmad** — [@rafiach](https://github.com/rafiach)
