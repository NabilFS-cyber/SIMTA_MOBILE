# SIMTA_MOBILE (Sistem Informasi Manajemen Tugas Akhir)

SIMTA_MOBILE adalah aplikasi Android yang dibangun untuk memfasilitasi dan mendigitalisasi proses Tugas Akhir (TA) di perguruan tinggi. Aplikasi ini mengelola seluruh siklus TA, mulai dari pengajuan proposal, plotting dosen pembimbing, bimbingan, hingga penjadwalan sidang dan unggah dokumen final.

Aplikasi ini merupakan **Tugas Besar Mata Kuliah Mobile Programming**.

---

## 🌟 Fitur Utama berdasarkan Role (Aktor)

Aplikasi ini memiliki 5 jenis pengguna (Role) dengan fungsionalitas yang disesuaikan:

### 1. Mahasiswa (`mhs`)

- **Dashboard & Outline Tracker:** Memantau progres Tugas Akhir dari awal hingga akhir.
- **Pengajuan Proposal:** Mengunggah proposal TA (PDF) beserta judul dan usulan dosen pembimbing.
- **Log Bimbingan:** Mencatat aktivitas bimbingan, memilih tanggal menggunakan fitur _Date Picker_ interaktif, dan melampirkan file progres.
- **Unggah Dokumen Akhir:** Mengunggah draf/skripsi final dengan sistem **Riwayat Versi Dokumen** (mendukung revisi tanpa menimpa file lama).
- **Lihat Jadwal & Nilai:** Memantau jadwal seminar/sidang dan melihat nilai akhir.

### 2. Koordinator Tugas Akhir (`koor`)

- **Verifikasi Proposal:** Menerima atau menolak proposal yang diajukan oleh mahasiswa.
- **Plotting Dosen Pembimbing:** Menentukan dosen pembimbing berdasarkan usulan mahasiswa. (Jika ditolak oleh dosen, Koordinator dapat melakukan re-plotting).
- **Manajemen Penjadwalan:** Mengatur jadwal Seminar Proposal, Seminar Hasil, dan Sidang Akhir.
- **Verifikasi Kelayakan:** Memastikan mahasiswa sudah memenuhi syarat bimbingan sebelum diizinkan mendaftar sidang.

### 3. Dosen Pembimbing / Penguji (`dsn`)

- **Review Proposal:** Menerima atau menolak plot mahasiswa bimbingan.
- **Validasi Bimbingan:** Memverifikasi catatan _Log Bimbingan_ yang diisi oleh mahasiswa.
- **Review Dokumen (Skripsi):** Memeriksa dokumen akhir, memberikan catatan revisi, dan memberikan status (ACC / Revisi / Ditolak).
- **Input Nilai:** Memberikan nilai (huruf) untuk mahasiswa bimbingan/ujian.

### 4. Admin (`admin`)

- **Manajemen Pengguna (User):** Menambahkan, mengedit, atau menghapus data pengguna di sistem (Mahasiswa, Dosen, Koor, dll).
- **Monitoring Dokumen:** Memantau seluruh dokumen yang beredar di dalam sistem.
- **Reset Password:** Membantu melakukan _reset_ kata sandi (mengatur ulang password) bagi pengguna/mahasiswa yang lupa kata sandi.

### 5. Kepala Program Studi (`kaprodi`)

- **Statistik & Laporan:** Melihat grafik progres dan penyebaran status Tugas Akhir mahasiswa.

### 🌐 Fitur Global (Semua Role)

- **Ganti Password:** Seluruh aktor (Mahasiswa, Koordinator, Dosen, Admin, Kaprodi) dilengkapi dengan fitur keamanan untuk mengubah kata sandi akun mereka masing-masing secara mandiri melalui menu navigasi.

---

## 🛠️ Teknologi yang Digunakan

- **Bahasa Pemrograman:** Java
- **IDE:** Android Studio
- **Architecture:** MVVM (Model-View-ViewModel)
- **Networking:** Retrofit2 & OkHttp (untuk komunikasi API)
- **Database & Backend:** Supabase (PostgreSQL, Authentication, Storage, & REST API)
- **UI & Layout:** XML dengan ViewBinding & Material Design (CardView, BottomSheet, DatePicker, Custom Drawables)
- **Library Tambahan:** Gson (JSON Parsing), LiveData & ViewModel (Architecture Components)

---

## 🚀 Cara Instalasi & Menjalankan Aplikasi

Berikut adalah langkah-langkah untuk menjalankan _project_ ini di komputer Anda:

### Prasyarat:

1. Pastikan Anda sudah menginstal **Android Studio** versi terbaru (Koala / Ladybug atau yang lebih baru).
2. Memiliki koneksi internet aktif (karena aplikasi ini terhubung ke _database cloud_ Supabase).
3. (Opsional) Git terinstal di komputer.

### Langkah-langkah:

1. **Clone Repository ini** ke dalam komputer Anda:
   ```bash
   git clone https://github.com/NabilFS-cyber/SIMTA_MOBILE.git
   ```
2. Buka **Android Studio**.
3. Pilih **Open** dan arahkan ke folder `SIMTA_MOBILE` yang baru saja di-_clone_.
4. Tunggu beberapa saat hingga proses **Gradle Sync** selesai sepenuhnya (ditandai dengan indikator centang hijau di bawah).
5. Sambungkan perangkat Android fisik Anda menggunakan kabel USB (pastikan _USB Debugging_ menyala), atau jalankan **Android Emulator** bawaan Android Studio.
6. Klik tombol **Run App** (ikon "Play" berwarna hijau ▶️) di menu bagian atas, atau tekan `Shift + F10`.
7. Aplikasi akan ter-_build_ dan otomatis terbuka di perangkat/emulator Anda.

---

## 🔑 Akun Uji Coba (Dummy Accounts)

Untuk mempermudah pengujian aplikasi, berikut adalah beberapa akun _dummy_ yang dapat Anda gunakan di halaman _Login_:

| Role            | Username                  | Password      |
| :-------------- | :------------------------ | :------------ |
| **Mahasiswa**   | `mahasiswa@simta.ac.id`   | `password123` |
| **Koordinator** | `koordinator@simta.ac.id` | `password123` |
| **Dosen**       | `dosen@simta.ac.id`       | `password123` |
| **Admin**       | `admin@simta.ac.id`       | `password123` |
| **Kaprodi**     | `kaprodi@simta.ac.id`     | `password123` |

> _Catatan: Jika ada data yang tersangkut (error) saat pengujian alur secara intensif, Anda bisa masuk sebagai **Admin** dan menggunakan menu **Reset Global** untuk membersihkan seluruh data (Proposal, Bimbingan, Jadwal) dan mengulang pengujian dari awal layaknya aplikasi baru._

---
