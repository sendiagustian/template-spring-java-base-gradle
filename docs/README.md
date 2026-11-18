# Dokumentasi Tim

Folder ini berisi dokumentasi kerja tim: setup awal, rencana, checklist tugas per orang, dan catatan code review.
Dokumentasi perilaku kode per modul (alur endpoint, keputusan teknis) tidak ada di sini, melainkan di
`src/main/docs/`.

```
docs/
  README.md
  _setup/         setup awal proyek dan environment (diawali _ agar selalu di urutan teratas)
  plans/          rencana fitur / milestone
  tasks/          checklist tugas per orang
  code-reviews/   hasil code review, satu folder per tanggal review
```

## _setup/

Hal yang disepakati atau dikerjakan sekali di awal, lalu jarang berubah.

- [project-decisions.md](_setup/project-decisions.md): keputusan awal yang wajib disepakati sebelum fitur pertama
  dibangun (mode sesi, scaling, engine database, zona waktu, CORS).
- [new-project-checklist.md](_setup/new-project-checklist.md): langkah sekali jalan saat template disalin menjadi
  proyek baru, termasuk membersihkan API contoh `note`.
- [local-development.md](_setup/local-development.md): cara menjalankan aplikasi di mesin developer.

## plans/

Satu file per rencana: `plans/YYYY-MM-DD-<topik>.md`, contoh `plans/2026-11-20-modul-order.md`. Isi minimal:

- Tujuan dan ruang lingkup (apa yang masuk, apa yang tidak)
- Daftar endpoint/modul yang akan dibuat
- Keputusan yang masih terbuka dan siapa yang memutuskan
- Status: `draft`, `disetujui`, `selesai`, atau `dibatalkan`

## tasks/

Satu folder per orang, nama folder sesuai username git (huruf kecil): `tasks/<username>/`. Di dalamnya satu file
checklist per periode/sprint: `tasks/<username>/YYYY-MM-DD-<sprint-atau-topik>.md`.

```markdown
# Sprint 2026-11-18 — <nama>

- [ ] Modul order: migration + entity + repository
- [ ] Modul order: service + controller + test (link plan: ../../plans/2026-11-20-modul-order.md)
- [x] Review PR #12
```

Centang item saat selesai, jangan dihapus. Tugas yang dipindah ke periode berikutnya ditulis ulang di file baru
dengan catatan `(lanjutan dari YYYY-MM-DD)`.

## code-reviews/

Satu folder per tanggal review dijalankan: `code-reviews/YYYY-MM-DD/`. Di dalamnya satu file per cakupan yang
direview, contoh `code-reviews/2026-11-18/modul-note.md` atau `code-reviews/2026-11-18/branch-feat-order.md`.
Format setiap file:

```markdown
# Review: <cakupan> — YYYY-MM-DD

- Reviewer: <nama / agent>
- Cakupan: branch/commit/folder yang direview
- Metode: manual / /code-review / aislop scan (skor)

| # | Severity | File:baris | Temuan | Status |
|---|----------|------------|--------|--------|
| 1 | tinggi   | src/.../NoteService.java:42 | ... | open / fixed / won't fix (alasan) |
```

Status temuan diperbarui di file yang sama saat diperbaiki. Review ulang di tanggal lain dibuat sebagai folder baru.

## Aturan umum

- Bahasa Indonesia; nama kode, path, dan istilah teknis ditulis apa adanya.
- Jangan menaruh secret, connection string asli, atau data user asli.
- Tautkan ke file dengan path relatif, jangan menempel blok kode panjang.
