# MIRAGE UI — Theme Engine Install Test PRD
**Version:** 0.2.0-test | **Status:** Implementation target | **Platform:** Native Android APK

## 1. Tujuan
Membuat APK non-root yang membuktikan pemilihan, preview, penerapan, dan persistensi tema di dalam MIRAGE UI. Rilis ini memprioritaskan Theme Engine, bukan seluruh roadmap produk.

## 2. Definisi install theme
Pada build ini, install/apply theme berarti menerapkan preset ke konfigurasi visual MIRAGE UI dan mengubah tampilan permukaan aplikasi yang sudah terhubung ke Theme Engine. Ini bukan pemasangan tema sistem Android, bukan penggantian ikon aplikasi pihak ketiga, bukan penggantian launcher, dan bukan perubahan System UI.

## 3. Ruang lingkup P0
- App shell MIRAGE UI dengan Full Liquid Glass.
- Theme Studio dengan tiga preset: Liquid Glass, Obsidian Cyan, Violet Pulse.
- Pemilihan preset terpisah dari tema aktif.
- Preview berubah tanpa mengubah tema aktif.
- Apply Theme memperbarui tampilan langsung tanpa restart.
- Simpan active_theme_id melalui Android SharedPreferences.
- Pulihkan tema terakhir saat aplikasi dibuka ulang.
- Tampilkan status aktif dan feedback.
- GitHub Actions menghasilkan debug APK sebagai artifact.

## 4. Alur pengguna
1. Buka aplikasi.
2. Aplikasi membaca tema aktif dari penyimpanan lokal; default Liquid Glass jika belum ada.
3. Pilih preset untuk preview.
4. Pastikan preview berubah tetapi tema aktif belum berubah.
5. Tekan Terapkan Tema.
6. UI berubah dan ID tema disimpan.
7. Tutup paksa lalu buka kembali aplikasi.
8. Tema terakhir harus tetap aktif.

## 5. Persyaratan
- THEME-001: katalog memuat preset valid.
- THEME-002: sistem membedakan selected theme dan active theme.
- THEME-003: preview tidak mengubah tema aktif.
- THEME-004: apply mengubah palet aplikasi tanpa restart.
- THEME-005: apply menyimpan ID tema secara lokal.
- THEME-006: startup memulihkan tema terakhir.
- THEME-007: ID tidak dikenal fallback ke Liquid Glass.
- THEME-008: UI menampilkan status dan feedback penerapan.

## 6. Acceptance criteria
- AC-001: APK berhasil dipasang dan dibuka pada perangkat yang memenuhi minSdk.
- AC-002: tiga preset tampil dan dapat dipilih.
- AC-003: preview berubah; tema aktif tidak berubah sebelum Apply.
- AC-004: Apply mengubah latar, aksen, dan panel.
- AC-005: tema tetap aktif setelah force-stop/relaunch.
- AC-006: tidak ada crash saat memilih/menerapkan setiap preset.
- AC-007: APK tersedia dari GitHub Actions.
- AC-008: package ID utama, minSdk 29, Kotlin, dan Compose dipertahankan.

## 7. Test plan
Install APK; verifikasi default; pilih Obsidian Cyan dan pastikan hanya preview berubah; apply dan verifikasi warna serta label aktif; force-stop/relaunch dan verifikasi persistensi; ulangi Violet Pulse dan Liquid Glass; cek portrait pada layar kecil dan besar. Bukti perangkat fisik belum boleh dinyatakan lulus sebelum benar-benar diuji.

## 8. Batas platform
- Min SDK 29 masih provisional.
- Tidak memerlukan root.
- CI menghasilkan debug-signed APK untuk pengujian.
- Konfigurasi Gradle saat ini menambahkan suffix .debug sehingga package APK pengujian adalah com.mirageui.app.debug dan terpasang berdampingan dengan aplikasi produksi.
- Tema sistem Android di luar cakupan.

## 9. Release gate
Build hanya siap diuji pengguna setelah GitHub Actions sukses dan artifact APK dapat diunduh. Instalasi fisik serta persistensi pada ASUS ROG Phone 6 / Android 14 berstatus not-run sampai diuji langsung.
