# system — NOTE

## Keputusan

- 2026-11-18: `/api/csrf-token` tidak memakai service karena hanya meneruskan token dari Spring Security.
- 2026-11-18: rate limit `database-check` 30/menit dan `csrf-token` 60/menit per IP, karena keduanya public.

## Konfirmasi

Tidak ada.

## Pekerjaan lanjutan

- Jika service berjalan lebih dari satu instance, hitungan rate limit harus dipindah ke store bersama (lihat
  `docs/_setup/project-decisions.md` di root).
