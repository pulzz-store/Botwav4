# Asisten JP v4.0 (`id.pulzzstore.asistenjp`)

Aplikasi Android native (Kotlin, **100% offline tanpa izin INTERNET**) dengan sistem **Auto-Scan & Auto-Reforward** untuk skala **100–200 kontak admin JP** tanpa perlu mengetik daftar nama kontak satu per satu.

## Fitur Utama & Perbaikan dari v3.0
1. **Tanpa Input 100–200 Nama Manual (Auto-Scan):**
   - Bot membuka WhatsApp otomatis, menyusuri baris chat dari atas ke bawah, dan mendeteksi sendiri mana admin JP berdasarkan **nomor penjual (`087869293876` / `0878-6929-3876`)** + **penanda format admin** (`FORMAT JP`, `FORMAT SELL`, `JASA JUAL AKUN`, `BUKAN AKUN ADMIN`, `BUKAN STOK`, `TITIPAN MEMBER`, `MC :`, `MC / REKBER`, `NO PENJUAL`, `NO SELLER`, `NOMER:`, dll.).
   - Kata `"rekber"`, `"jual"`, `"akun"`, `"dana"`, `"buyer"` **tidak lagi diblokir**, sehingga format **Keyy Store Riell**, **SEN17 STORE**, dan **R 177 (Skyzo)** seluruhnya lolos otomatis.
   - Chat buyer / bukan admin otomatis di-cache (`Skip 7 hari`) supaya batch berikutnya langsung loncat tanpa buang waktu.
2. **Multi-Produk & Poster Terbaru Otomatis:**
   - Memindai **dari bawah ke atas** sehingga selalu mengambil bubble **terbaru** per produk (bukan harga lama).
   - Klasifikasi otomatis per produk (`JASUN`, `SERBA_3K`, serta fallback otomatis `JP_XXXXXX` untuk produk baru di masa depan).
   - Anti-duplikat disimpan per **`(admin + produk + tanggal)`**, bukan global—jadi `Jasun` di `SEN17 STORE` tidak memblokir `Jasun` di `R 177` atau `Keyy Store Riell`.
3. **Klik Ikon Panah `↪` Berpasangan + Fallback Tekan-Tahan:**
   - `NodeFinder.kt` mencari tombol `↪` yang **sejajar vertikal di sebelah kiri bubble hijau yang cocok** (plus fallback long-press → toolbar `Teruskan`).
   - Di layar *Teruskan*, bot mengetik nama **admin yang sedang dibuka itu sendiri** dan hanya mengeklik baris yang namanya cocok (tidak pernah klik kontak acak).
4. **Heartbeat Loop, Batch & Checkpoint:**
   - Berjalan memakai timer `Handler` aktif (`650 ms`), sehingga tidak pernah bengong setelah jeda acak 8–15 detik maupun istirahat 3 menit setiap 10 menit aktif.
   - Sistem **Batch** (bawaan **40 admin/sesi**, batas harian **400 forward**), berhenti otomatis begitu batch penuh, dan langsung melanjutkan sisanya saat tombol **Mulai** ditekan lagi.
   - **`FLAG_KEEP_SCREEN_ON`** aktif otomatis selama bot berjalan agar layar Oppo A18 tidak mati di tengah proses.
   - **Deteksi Darurat Limit WA**: langsung berhenti otomatis bila terdeteksi dialog pembatasan / peninjauan resmi dari WhatsApp.
   - Tombol **`BL`** (Blacklist 1-klik) langsung di overlay melayang.

## Cara Build APK dari HP (tanpa PC)
1. Unggah isi `AsistenJP-Android-v4.zip` ke repositori GitHub (`pulzz-store/Botwav2` atau `pulzz-store/botwa`) memakai **GitPush ZIP v2** (pastikan `.github/workflows/build-apk.yml` ikut masuk).
2. Buka tab **Actions** → pilih **Build Asisten JP v4 APK** → klik **Run workflow**.
3. Setelah centang hijau, unduh artefak **`AsistenJP-v4-debug-apk`** lalu ekstrak `AsistenJP-v4-debug.apk`.

## Pengaturan Wajib di Oppo A18 (ColorOS)
- Jika **Aksesibilitas** bertuliskan *Setelan dibatasi*: **Pengaturan → Aplikasi → Asisten JP v4 → titik tiga kanan atas → Izinkan setelan terbatas**.
- Klik tombol **Izin Baterai** di dalam aplikasi → pilih **Izinkan** / **Jangan batasi** agar ColorOS tidak mematikan service di tengah jalan.
- Jika semua admin kamu dikumpulkan di **Diarsipkan**, centang *"Masuk ke 'Diarsipkan' otomatis saat mulai"* (dan di WhatsApp aktifkan **Setelan → Chat → Tetap arsipkan chat** agar admin tetap di dalam Arsip setelah dikirim ulang).
- Uji dulu 1× dengan **Mode Simulasi** aktif + tekan tombol **Keyy 3K / SEN17 Jasun / Buyer** di menu **Uji Deteksi Format JP** untuk memastikan deteksi sesuai, baru matikan Mode Simulasi.
- Catatan batas OS Android: layar HP wajib tetap menyala & tidak terkunci saat berjalan (disarankan sambil cas).
