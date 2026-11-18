# Dokumentasi Modul

Dokumentasi perilaku kode, satu folder per modul. Nama folder sama dengan package domain-nya (`domain/<module>` →
`src/main/docs/<module>/`), contoh `note/`, `system/`. Folder ini hanya berisi `.md` dan tidak ikut dikemas ke jar.

Dokumentasi kerja tim (rencana, checklist tugas, code review, setup) ada di folder `docs/` di root repository,
bukan di sini.

```
docs/
  README.md
  crud-guide.md       panduan membuat modul CRUD baru (langkah dan checklist)
  <module>/
    FLOW.md
    NOTE.md
```

## FLOW.md

Cara kerja modul, satu bagian per endpoint, mengikuti urutan perjalanan request. Ini acuan untuk menilai apakah
perilaku kode sudah sesuai rencana.

Per endpoint:

- Method dan path, autentikasi (JWT/public), CSRF, dan rate limit (`@RateLimited`, batas dan alasannya)
- Request: path variable, query filter, field body beserta aturan validasinya
- Langkah: controller → service → repository, termasuk cabang dan kasus error
- Scoping kepemilikan data (IDOR): query mana yang membatasi ke pemilik, dan jawaban untuk data milik orang lain
- Tabel yang dibaca atau ditulis, dan jumlah query untuk endpoint list (bukti bebas N+1)
- Bentuk response dan status code

Tambahkan diagram sequence (mermaid) jika alurnya melibatkan sistem lain di luar backend.

## NOTE.md

Hal yang tidak terlihat jelas dari kode:

- Konfirmasi yang dibutuhkan dari bisnis atau tim FE/BE, dengan status (`open` / `answered`)
- Keputusan yang diambil, beserta alasan dan tanggalnya
- Keputusan rate limit untuk endpoint baru (disepakati bersama, sesuai aturan di `AGENTS.md`)
- Celah yang diketahui atau pekerjaan lanjutan

Tulis setiap item singkat. Jika sebuah pertanyaan sudah terjawab, perbarui item itu, jangan dihapus.

## Aturan

- Agent atau developer wajib membuat/memperbarui folder modul di perubahan yang sama dengan kodenya. Pekerjaan coding
  belum dianggap selesai sebelum `FLOW.md` dan `NOTE.md` modul itu sesuai dengan kode.
- Perbarui `FLOW.md` setiap kali perilaku endpoint berubah, dan `NOTE.md` setiap kali keputusan diambil atau dibatalkan.
- Jangan menaruh secret, connection string asli, atau data user asli di file ini.
- Tautkan ke kode dengan path; jangan menempel blok kode panjang.
- Bahasa Indonesia; nama endpoint, field, class, dan istilah teknis ditulis apa adanya.
