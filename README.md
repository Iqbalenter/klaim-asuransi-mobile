# Klaim Asuransi Mobile

**Judul Skripsi:** Perancangan Sistem Informasi Pengelolaan Klaim Asuransi Berbasis Mobile  
**Penulis:** Ade Rahmayani  
**Program Studi:** Rekayasa Perangkat Lunak  

---

## 1. Latar Belakang Singkat
Proses klaim asuransi yang masih manual atau semi-manual pada PT. Bank Mandiri Tunas Finance menyebabkan beberapa permasalahan: pengajuan klaim berjalan lambat, pemantauan status sulit dilakukan oleh nasabah secara real-time, dokumen fisik berisiko hilang atau menumpuk di kantor cabang, dan komunikasi perubahan status klaim belum efektif. Aplikasi ini dirancang untuk mengatasi permasalahan tersebut melalui pendekatan digitalisasi.

## 2. Tujuan Aplikasi
- Mempermudah nasabah mengajukan klaim secara mandiri.
- Mempermudah nasabah memantau status klaim secara real-time.
- Mengurangi penggunaan dokumen fisik untuk mencegah risiko penumpukan/kehilangan.
- Membantu petugas klaim melakukan verifikasi data dan dokumen digital dengan lebih cepat.
- Memberikan notifikasi status klaim otomatis kepada nasabah.
- Menyimpan data dan dokumen klaim secara terstruktur.

## 3. Manfaat Aplikasi
- **Bagi Nasabah:** Menghemat waktu, tenaga, dan mempermudah transparansi status.
- **Bagi Perusahaan:** Mengurangi biaya operasional administrasi, meningkatkan efisiensi verifikasi, dan meminimalisir kesalahan manusia.
- **Bagi Penulis:** Sebagai sarana penerapan ilmu Rekayasa Perangkat Lunak dalam penyelesaian masalah nyata industri.
- **Bagi Akademik:** Sebagai referensi pengembangan sistem informasi berbasis mobile, khususnya pengelolaan asuransi.

## 4. Batasan Sistem
Sesuai ruang lingkup skripsi, sistem ini memiliki batasan:
- Tidak membahas pengelolaan premi asuransi.
- Tidak membahas administrasi polis secara menyeluruh.
- Tidak ada integrasi pembayaran langsung dengan sistem perbankan.
- Hanya berbasis platform Android native (mobile).
- Hanya mendukung tiga jenis klaim: Kesehatan, Jiwa, dan Kendaraan.
- **Penyimpanan Dokumen:** Dokumen disimpan dalam bentuk `Base64` di dalam dokumen Cloud Firestore (menyesuaikan penggunaan Firebase free tier untuk kebutuhan prototipe dan demonstrasi skripsi).

## 5. Teknologi yang Digunakan
- **Bahasa Pemrograman:** Kotlin
- **UI Toolkit:** Jetpack Compose, Material Design 3
- **Arsitektur:** MVVM (Model-View-ViewModel), Repository Pattern
- **Asynchronous Processing:** Coroutines, Flow
- **Backend & Database:** Firebase Authentication (Login/Register), Cloud Firestore (Data & Base64 Documents)

## 6. Role Pengguna
- **Nasabah:** Mengajukan klaim, mengunggah dokumen Base64, melihat riwayat klaim, dan mendapatkan notifikasi.
- **Petugas Klaim:** Memeriksa daftar klaim masuk, memverifikasi dokumen (Valid/Tidak Valid), mengubah status klaim, dan melihat laporan ringkas klaim.

## 7. Fitur Aplikasi
**Fitur Nasabah:**
1. Login dan Register akun nasabah.
2. Dashboard nasabah berisi ringkasan jumlah klaim.
3. Form pengajuan klaim baru.
4. Upload dokumen pendukung berupa gambar/PDF (dikompresi dan dikonversi ke Base64).
5. Riwayat klaim dengan filter status.
6. Detail klaim, timeline status, dan preview dokumen Base64.
7. Notifikasi dalam aplikasi (*in-app notification*).
8. Mengunggah ulang dokumen jika status klaim dikembalikan menjadi "Butuh Perbaikan".

**Fitur Petugas:**
1. Login akun petugas.
2. Dashboard petugas dengan ringkasan seluruh klaim.
3. Daftar klaim masuk yang dapat difilter dan dicari.
4. Verifikasi dokumen (melihat preview dokumen Base64, menandai Valid/Tidak Valid, memberi catatan).
5. Mengubah status klaim (Diajukan -> Dalam Verifikasi -> Disetujui -> Dibayarkan -> Selesai).
6. Halaman laporan ringkas jumlah klaim.

## 8. Struktur Folder Project
```
/app/src/main/java/com/example/
├── data/
│   ├── firebase/       # Firebase repositories implementation
│   ├── mock/           # Fake repositories implementation (Mock Data)
│   ├── model/          # Kotlin Data Classes (User, Claim, ClaimDocument, etc.)
│   └── repository/     # Interfaces for repositories
├── ui/
│   ├── auth/           # Login dan Register screens
│   ├── components/     # Reusable Compose components
│   ├── nasabah/        # Screens untuk role Nasabah
│   ├── navigation/     # NavHost dan Routing aplikasi
│   ├── petugas/        # Screens untuk role Petugas
│   └── theme/          # Material 3 Color, Typography, Theme
├── utils/              # Helper utilities (Base64, Compression, FileSize)
├── viewmodel/          # ViewModels dan ViewModelFactory
└── MainActivity.kt
```

## 9. Struktur Database Firestore
Koleksi utama yang digunakan dalam sistem ini meliputi:
1. `users`: Menyimpan profil dan role pengguna (nasabah atau petugas).
2. `claims`: Menyimpan data pengajuan klaim (nomor polis, estimasi nilai, deskripsi kejadian, dll).
3. `claim_documents`: Menyimpan dokumen pendukung klaim dalam string *Base64*, serta status verifikasinya.
4. `claim_status_history`: Menyimpan riwayat perubahan status klaim untuk dirender pada *timeline*.
5. `notifications`: Menyimpan pemberitahuan otomatis untuk nasabah.

## 10. Penjelasan Penyimpanan Base64
Aplikasi ini menggunakan penyimpanan dokumen berbasis `Base64` pada Cloud Firestore karena sistem dikembangkan sebagai prototipe skripsi dan menyesuaikan penggunaan Firebase *free tier*. Dokumen dikompres terlebih dahulu (JPEG kualitas rendah, batas ukuran maksimum ~500KB) sebelum dikonversi ke *string* Base64 agar ukuran data tetap kecil dan dapat masuk ke limit per-dokumen Firestore (maks. 1 MB). Penyimpanan Base64 ini digunakan semata-mata untuk kebutuhan demonstrasi dan pengujian skripsi.

## 11. Batasan Teknis Penyimpanan Base64
- Penyimpanan Base64 **hanya untuk prototipe**.
- Gambar secara otomatis di-resize dan dikompresi agar ukuran di bawah 500 KB sebelum diunggah.
- Tidak disarankan untuk menyimpan file berukuran besar.
- Untuk implementasi skala produksi nyata, dokumen klaim **sebaiknya disimpan menggunakan *object storage*** seperti Firebase Cloud Storage, AWS S3, atau server penyimpanan file khusus.

## 12. Metode Pengembangan: Waterfall
Sistem ini dirancang menggunakan siklus pengembangan perangkat lunak tipe *Waterfall*:
1. **Requirement Analysis:** Menganalisis masalah lambatnya proses klaim manual dan mengumpulkan kebutuhan user (nasabah & petugas).
2. **System Design:** Merancang arsitektur aplikasi Android dan diagram UML.
3. **Implementation:** Melakukan pengkodean (Kotlin & Compose) menggunakan penyimpanan Base64.
4. **Testing:** Melakukan uji coba dengan Black Box Testing untuk menjamin fungsionalitas.
5. **Maintenance:** Memelihara prototipe dan menyelesaikan revisi apabila ditemukan *bug* pada demo.

---

## 13. Perancangan UML (Mermaid)

### A. Use Case Diagram
```mermaid
usecaseDiagram
    actor Nasabah
    actor PetugasKlaim
    
    Nasabah --> (Register/Login)
    Nasabah --> (Mengajukan Klaim Baru)
    Nasabah --> (Mengunggah Dokumen Base64)
    Nasabah --> (Memantau Status Klaim)
    Nasabah --> (Melihat Notifikasi)
    
    PetugasKlaim --> (Login)
    PetugasKlaim --> (Melihat Daftar Klaim Masuk)
    PetugasKlaim --> (Memverifikasi Dokumen Klaim)
    PetugasKlaim --> (Mengubah Status Klaim)
    PetugasKlaim --> (Melihat Laporan Klaim)
```

### B. Activity Diagram Pengajuan Klaim
```mermaid
graph TD
    A[Mulai] --> B[Nasabah login ke aplikasi]
    B --> C[Memilih Menu 'Ajukan Klaim']
    C --> D[Mengisi form data klaim]
    D --> E[Memilih jenis dokumen pendukung]
    E --> F[Memilih/Memfoto dokumen]
    F --> G[Sistem melakukan kompresi & konversi ke Base64]
    G --> H{Apakah file > 500 KB?}
    H -- Ya --> I[Tampilkan pesan error ukuran terlalu besar]
    I --> F
    H -- Tidak --> J[Sistem menyimpan data klaim dan dokumen Base64 ke Firestore]
    J --> K[Klaim berhasil dibuat dengan status 'Diajukan']
    K --> L[Selesai]
```

### C. Activity Diagram Verifikasi Klaim
```mermaid
graph TD
    A[Mulai] --> B[Petugas login ke aplikasi]
    B --> C[Memilih klaim yang berstatus 'Diajukan']
    C --> D[Melihat detail klaim nasabah]
    D --> E[Membuka dokumen pendukung (render dari Base64)]
    E --> F{Apakah dokumen valid?}
    F -- Ya --> G[Tandai dokumen 'Valid']
    F -- Tidak --> H[Tandai dokumen 'Tidak Valid' dan beri catatan]
    G --> I[Petugas mengubah status klaim]
    H --> I
    I --> J[Sistem menyimpan status baru di Firestore]
    J --> K[Sistem men-*generate* notifikasi untuk nasabah]
    K --> L[Selesai]
```

### D. Sequence Diagram Pengajuan Klaim
```mermaid
sequenceDiagram
    actor N as Nasabah
    participant UI as ClaimForm UI
    participant VM as ClaimFormViewModel
    participant Rep as ClaimRepository
    participant DB as Firestore
    
    N->>UI: Isi data klaim & klik 'Lanjut'
    UI->>VM: submitClaim(data)
    VM->>Rep: createClaim(Claim Object)
    Rep->>DB: save document to 'claims'
    DB-->>Rep: docId
    Rep-->>VM: return Success(docId)
    VM-->>UI: navigateTo(UploadDocumentScreen)
    
    N->>UI: Upload File (Gambar/PDF)
    UI->>UI: Compress image & Convert to Base64
    UI->>VM: uploadDocument(base64Data)
    VM->>Rep: save to 'claim_documents'
    Rep->>DB: save document
    DB-->>Rep: success
    Rep-->>VM: return Success
    VM-->>UI: show Success Message
```

### E. Sequence Diagram Perubahan Status Klaim
```mermaid
sequenceDiagram
    actor P as Petugas Klaim
    participant UI as DetailKlaimPetugas UI
    participant VM as VerificationViewModel
    participant CRep as ClaimRepository
    participant NRep as NotificationRepository
    participant DB as Firestore
    
    P->>UI: Pilih Status Baru & Input Catatan
    P->>UI: Klik 'Simpan Perubahan'
    UI->>VM: updateClaimStatus(newStatus)
    VM->>CRep: updateClaimStatus()
    CRep->>DB: update doc in 'claims'
    DB-->>CRep: success
    VM->>CRep: addClaimStatusHistory()
    CRep->>DB: add history doc
    VM->>NRep: createNotification(userId, message)
    NRep->>DB: add notification doc
    DB-->>NRep: success
    VM-->>UI: show Success Message
```

### F. Class Diagram
```mermaid
classDiagram
    class User {
        +String uid
        +String fullName
        +String email
        +String role
    }
    class Claim {
        +String claimId
        +String claimNumber
        +String userId
        +String claimType
        +Double estimatedAmount
        +String status
        +String officerNote
    }
    class ClaimDocument {
        +String documentId
        +String claimId
        +String documentType
        +String base64Data
        +Int fileSizeKb
        +String verificationStatus
    }
    class ClaimStatusHistory {
        +String historyId
        +String claimId
        +String status
        +String note
        +Long createdAt
    }
    class NotificationItem {
        +String notificationId
        +String userId
        +String message
        +Boolean isRead
    }
    
    User "1" -- "many" Claim : submits >
    Claim "1" -- "many" ClaimDocument : contains >
    Claim "1" -- "many" ClaimStatusHistory : tracks >
    User "1" -- "many" NotificationItem : receives >
```

---

## 14. Pengujian Sistem (Black Box Testing)

Tabel berikut menunjukkan hasil pengujian fungsionalitas aplikasi menggunakan metode Black Box:

| No | Fitur yang Diuji | Skenario Pengujian | Input | Output yang Diharapkan | Hasil | Kesimpulan |
|---|---|---|---|---|---|---|
| 1 | Login Berhasil | Pengguna memasukkan email dan password yang valid. | Email: "nasabah1@example.com", Password: "123..." | Masuk ke Dashboard (Nasabah/Petugas). | Sesuai | Lulus |
| 2 | Login Gagal | Pengguna memasukkan kata sandi yang salah. | Email valid, Password salah | Menampilkan pesan "Email atau kata sandi tidak sesuai." | Sesuai | Lulus |
| 3 | Register Berhasil | Pengguna mengisi form registrasi lengkap. | Form data yang valid | Akun terbuat, mengarahkan ke dashboard. | Sesuai | Lulus |
| 4 | Register Gagal | Pengguna mencoba registrasi dengan email kosong. | Form dengan email kosong | Menampilkan error validasi "Semua field wajib diisi." | Sesuai | Lulus |
| 5 | Pengajuan Klaim | Pengguna mengisi form klaim secara lengkap dan valid. | Semua input form terisi benar | Klaim tersimpan dengan status awal "Diajukan". | Sesuai | Lulus |
| 6 | Pengajuan Gagal | Pengguna mengajukan klaim tanpa deskripsi. | Deskripsi < 20 huruf | Pesan error peringatan untuk melengkapi deskripsi. | Sesuai | Lulus |
| 7 | Upload Dok Base64 | Pengguna mengunggah gambar < 500 KB. | File JPG (300 KB) | Gambar berhasil dikonversi ke Base64 dan tersimpan. | Sesuai | Lulus |
| 8 | Upload Dok Gagal | Pengguna mengunggah gambar resolusi sangat tinggi dan ukuran > 5 MB yang gagal dikompres di bawah limit. | File ukuran besar (5MB) | Muncul pesan peringatan "Ukuran dokumen terlalu besar." | Sesuai | Lulus |
| 9 | Riwayat Klaim | Nasabah membuka menu "Riwayat Klaim". | Navigasi menu | Menampilkan list seluruh klaim miliknya. | Sesuai | Lulus |
| 10 | Detail & Base64 | Nasabah membuka detail klaim miliknya. | Klik *card* klaim | Menampilkan data lengkap beserta gambar dari Base64. | Sesuai | Lulus |
| 11 | Timeline Status | Nasabah melihat timeline pada halaman detail. | - | Menampilkan riwayat perubahan klaim beserta tanggal. | Sesuai | Lulus |
| 12 | Daftar Klaim Petugas | Petugas masuk ke menu "Klaim Masuk". | Navigasi menu | Menampilkan semua klaim dari seluruh nasabah. | Sesuai | Lulus |
| 13 | Verifikasi Dok Valid | Petugas memverifikasi dokumen klaim secara digital. | Klik 'Tandai Valid' | Status dokumen berubah menjadi "Valid". | Sesuai | Lulus |
| 14 | Verifikasi Tidak Valid | Petugas menolak dokumen (cth: blur). | Klik 'Tidak Valid' | Status dokumen berubah, petugas wajib menyertakan catatan. | Sesuai | Lulus |
| 15 | Ubah Status Klaim | Petugas memperbarui status dari "Diajukan" ke "Dalam Verifikasi". | Pilih dropdown status | Status klaim berubah, riwayat tercatat. | Sesuai | Lulus |
| 16 | Notifikasi Masuk | Sistem mengecek notifikasi nasabah. | Aksi ubah status (no. 15) | Notifikasi baru muncul di aplikasi milik Nasabah. | Sesuai | Lulus |
| 17 | Upload Ulang Dok | Status diubah menjadi "Butuh Perbaikan", nasabah melengkapi ulang. | Klik tombol upload ulang | Dokumen baru ditambahkan ke klaim terkait. | Sesuai | Lulus |
| 18 | Setujui Klaim | Petugas menyetujui klaim yang valid. | Pilih status "Disetujui" | Klaim resmi disetujui, siap dilanjutkan untuk pembayaran. | Sesuai | Lulus |
| 19 | Tolak Klaim | Petugas menolak klaim palsu/tidak valid. | Pilih status "Ditolak" | Klaim ditutup, status ditolak permanen. | Sesuai | Lulus |
| 20 | Laporan Ringkas | Petugas membuka halaman "Laporan". | Navigasi laporan | Muncul *summary* data klaim (total per status). | Sesuai | Lulus |

## 15. Kesimpulan Implementasi
Aplikasi "Klaim Asuransi Mobile" ini terbukti **dapat mendukung tujuan skripsi**. Proses pengajuan klaim menjadi jauh lebih cepat dibandingkan metode manual, nasabah dimudahkan dengan sistem transparansi status *real-time* dan notifikasi, serta petugas klaim terbantu efisiensinya berkat form digital tanpa perlu memilah-milah tumpukan map fisik.

---

## Catatan Pengembangan (Penting)

1. **Prototipe Skripsi (Firebase Mocking):**
   Aplikasi yang berjalan pada repository ini secara *default* sudah disuntikkan dengan `FakeRepository` (Mock Data Memory). Hal ini dilakukan agar aplikasi tetap bisa berjalan, di-preview, dan dipresentasikan di sidang skripsi meskipun Firebase *Project* asli belum dikonfigurasi.
2. **Setup Firebase Asli (Production Mode):**
   Jika ingin menggunakan integrasi Cloud Firestore asli:
   - Buat *project* di [Firebase Console](https://console.firebase.google.com).
   - Tambahkan *app* Android dengan *package name* sesuai `build.gradle.kts`.
   - Unduh `google-services.json` dan letakkan di dalam folder `/app`.
   - Aktifkan fitur *Email/Password Authentication* dan *Cloud Firestore*.
   - Ubah isi file `/app/src/main/java/com/example/utils/DependencyProvider.kt` dengan melakukan inisiasi terhadap `Firebase...Repository` alih-alih `Fake...Repository`.
3. **Penyimpanan Gambar via Base64:**
   Fitur *upload* gambar menggunakan konversi Base64. Ini adalah solusi *workaround* untuk demo tanpa Firebase Storage. Implementasi riil untuk skala enterprise **wajib diganti** menggunakan Firebase Storage SDK atau AWS S3.
4. **Security Rules Firestore:**
   Berikut adalah rekomendasi awal untuk Firestore *Security Rules*:
   ```javascript
   rules_version = '2';
   service cloud.firestore {
     match /databases/{database}/documents {
       match /users/{userId} {
         allow read, write: if request.auth != null && request.auth.uid == userId;
       }
       match /claims/{claimId} {
         allow read: if request.auth != null && (resource.data.userId == request.auth.uid || get(/databases/$(database)/documents/users/$(request.auth.uid)).data.role == "petugas");
         allow create: if request.auth != null && request.resource.data.userId == request.auth.uid;
         allow update: if request.auth != null && get(/databases/$(database)/documents/users/$(request.auth.uid)).data.role == "petugas";
       }
       // ... rules lainnya.
     }
   }
   ```
