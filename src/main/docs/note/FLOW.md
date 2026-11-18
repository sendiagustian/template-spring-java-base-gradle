# note — FLOW

Modul referensi: catatan milik user yang sedang login. Kode: `domain/note/`, tabel `notes`
(`db/migration/<engine>/V1__create_notes.sql`, data contoh `db/seeder/<engine>/S1__sample_notes.sql` untuk owner
`demo-user`), test: `NoteIntegrationTest`, `SeederIntegrationTest`,
`NoteStatusEnumTest`.

Semua endpoint membutuhkan JWT (`Authorization`). Endpoint write juga membutuhkan CSRF (cookie `XSRF-TOKEN` +
header `X-XSRF-TOKEN`). `ownerId` selalu diambil dari `UserModel.id()` (klaim `userId` di token), tidak pernah dari
request.

## Status (`NoteStatusEnum`)

| Nilai (JSON & DB) | Label | Arti |
|-------------------|-------|------|
| `draft` | Draft | Masih ditulis; default catatan baru |
| `published` | Published | Selesai dan siap dibaca |
| `archived` | Archived | Disimpan sebagai arsip |

- Disimpan di `notes.status` sebagai nilai di atas (`NoteStatusEnum.Converter`), dijaga CHECK constraint
  `ck_notes_status` di setiap engine.
- Nilai lain di body ditolak 400 `malformed_body`; di query param ditolak 422 (`errors.status`).

## GET /api/v1/notes

- Auth: JWT. Rate limit: tidak ada (read, sudah dibatasi `per_page` maks 50).
- Query: `search` (opsional, maks 100 karakter, dicari di `title` dan `content`), `status` (opsional, salah satu
  nilai status), `page`, `per_page` (default 10, maks 50), `sort_by` (`title`, `created_at`, `updated_at`; default
  `created_at`), `sort_direction` (`asc`/`desc`, default `desc`; nilai lain → 400).
- Langkah: `NoteController.list` → `NoteService.list` →
  `NoteRepository.findAll(ownedBy(ownerId) + hasStatus(status) + containsAny(search))`.
- Scoping: `ownedBy(ownerId)`; catatan user lain tidak pernah ikut.
- Query: 2 statement (select halaman + count), tidak bertambah sesuai jumlah data.
- Response 200: `DataPaginationResponse` dengan `data[]` (`NoteResponse`) dan `meta` (`page`, `per_page`, `total`,
  `total_pages`).

## GET /api/v1/notes/options

- Auth: JWT. Rate limit: tidak ada (tidak menyentuh database).
- Langkah: `NoteService.options` → `OptionResponse.of(NoteStatusEnum.values())`.
- Response 200: `DataResponse<NoteOptionsResponse>` `{statuses: [{value, label}, ...]}`, urutan sesuai enum.
  Dipakai FE untuk dropdown, sehingga FE tidak menyimpan daftar sendiri.

## GET /api/v1/notes/{id}

- Auth: JWT. `id` harus positif (selain itu 422).
- Langkah: `NoteService.detail` → `findByIdAndOwnerId(id, ownerId)`.
- Data milik user lain atau tidak ada → 404 `not_found`.
- Response 200: `DataResponse<NoteResponse>` (termasuk `status`).

## POST /api/v1/notes

- Auth: JWT + CSRF. Rate limit: 30 request / 60 detik per user.
- Body (`NoteRequest`): `title` wajib, tidak boleh kosong, maks 150; `content` opsional, maks 2000; `status`
  opsional (default `draft`). Field lain → 400 `malformed_body`.
- Langkah: `NoteService.create` membuat `NoteEntity`, mengisi `ownerId` dari token, menyalin `title` (di-trim),
  `content`, dan `status`, lalu `save`. `created_at`/`updated_at` diisi auditing (UTC).
- Response 201: `DataResponse<NoteResponse>`.

## PUT /api/v1/notes/{id}

- Auth: JWT + CSRF. Rate limit: 30 / 60 detik per user.
- Full replace: field yang tidak dikirim dikosongkan (`content` menjadi null, `status` kembali ke `draft`).
- Langkah: `findByIdAndOwnerId` → salin field → `saveAndFlush` (agar `updated_at` terisi sebelum response).
- Data milik user lain → 404, data tidak berubah.
- Response 200: `DataResponse<NoteResponse>`.

## DELETE /api/v1/notes/{id}

- Auth: JWT + CSRF. Rate limit: 30 / 60 detik per user.
- Langkah: `findByIdAndOwnerId` → `delete`. Data milik user lain → 404.
- Response 200: `WebResponse` (`success: true`).

## Format waktu

`created_at`/`updated_at` disimpan UTC dan dikirim dengan offset `APP_TIMEZONE`, contoh `2026-10-20T09:00:00+07:00`.
