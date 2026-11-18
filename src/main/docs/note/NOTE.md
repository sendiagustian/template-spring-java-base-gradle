# note — NOTE

## Keputusan

- 2026-11-18: modul ini hanya contoh template dan wajib dihapus saat proyek baru dimulai. Daftar lengkap file yang
  dihapus ada di `docs/_setup/new-project-checklist.md` bagian 3.
- 2026-11-18: data milik user lain dijawab 404, bukan 403, agar keberadaan id tidak bocor.
- 2026-11-18: rate limit 30 request / 60 detik per user untuk create, update, delete. List dan detail tidak dibatasi
  karena hanya membaca data milik sendiri dengan ukuran halaman terbatas.
- 2026-11-18: PUT adalah full replace; field yang tidak dikirim dikosongkan.
- 2026-11-18: field `status` (`NoteStatusEnum`: `draft`, `published`, `archived`) ditambahkan sebagai contoh aturan
  enum. Opsional di request dengan default `draft`, sehingga PUT tanpa `status` mengembalikannya ke `draft`
  (konsisten dengan full replace). Tidak ada aturan transisi antar status; tambahkan di service jika bisnis
  membutuhkannya.
- 2026-11-18: endpoint `GET /api/v1/notes/options` menyajikan pilihan status dari enum untuk dropdown FE.
- 2026-11-18: perubahan daftar status wajib lewat migration baru yang mengganti `ck_notes_status` di semua engine.
  Di SQLite, CHECK tidak bisa diubah, jadi perlu migration rebuild tabel `notes`.

## Konfirmasi

Tidak ada.

## Pekerjaan lanjutan

Tidak ada.
