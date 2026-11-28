# TaskAlarm Pro 6 (task_alarm_Pro_6)

Aplikasi tugas & alarm Android (Capacitor) dengan **input suara** di judul, deskripsi, dan catatan.

## Fitur
- Bar input cepat di Home: 🤖 + kolom ketik + 🎤 + tombol "+"
- Tombol 🎤 di kolom Judul, Deskripsi, dan Catatan pada form kegiatan
- Alarm layar penuh (nada, getar, tunda 10 menit), tetap berbunyi setelah HP restart
- Tugas selesai hilang dari Home dan tersimpan di Statistik > Tugas Selesai (klik kartunya)
- Tanggal lampau tidak bisa disimpan (ada peringatan)
- Nada default = nada alarm bawaan HP
- Kalender, statistik, riwayat, backup/restore, mode gelap

## Cara membangun APK (tanpa install apa pun di komputer)
1. Buat repository baru di GitHub bernama `task_alarm_Pro_6`.
2. Upload SEMUA isi folder ini (termasuk folder tersembunyi `.github`).
3. Buka tab **Actions** -> workflow **Build APK** -> tunggu hijau (sekitar 5-10 menit).
   Bisa juga dijalankan manual lewat **Run workflow**.
4. Buka run yang berhasil -> bagian **Artifacts** -> unduh `TaskAlarmPro-debug-apk` -> ekstrak -> `app-debug.apk`.
5. Pasang di HP (izinkan "Install dari sumber tidak dikenal").

## Struktur file (tidak ada yang perlu diganti manual)
| File/Folder | Fungsi |
|---|---|
| `www/index.html` | Seluruh tampilan & logika aplikasi (ubah fitur di sini) |
| `www/sounds/` | Nada alarm |
| `native/java/` | Kode Android: alarm, layanan bunyi, layar alarm, input suara |
| `scripts/patch-android.js` | Memasang kode native + izin ke proyek Android otomatis |
| `.github/workflows/build-apk.yml` | Robot GitHub yang membangun APK |
| `capacitor.config.json`, `package.json` | Konfigurasi proyek |

Folder `android/` dibuat otomatis saat build, jadi tidak ada di repo.

## Pemakaian pertama di HP
- Izinkan **Notifikasi**.
- Buka Pengaturan -> **Atur Izin Alarm Layar Penuh** dan aktifkan "Alarm & pengingat" serta "Tampil di atas aplikasi lain".
- Input suara memakai dialog suara Google, jadi aplikasi Google harus terpasang.
