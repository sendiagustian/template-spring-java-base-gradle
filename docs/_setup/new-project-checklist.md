# Checklist Memulai Proyek dari Template

Kerjakan sekali, saat template disalin menjadi proyek baru, sebelum fitur pertama dibangun. Centang setiap item.

## 1. Identitas proyek

- [ ] Ganti package `com.sendistudio.base` ke package proyek (folder `src/main/java` dan `src/test/java`, semua
      `package`/`import`, serta `package-info.java`).
- [ ] `build.gradle.kts`: `group`, `description`. `settings.gradle.kts`: `rootProject.name`.
- [ ] `application.yaml`: `application.name`, `desc`, `version`, `contact`.
- [ ] `properties/server.yaml`: `host` untuk staging dan prod.
- [ ] `assets/banner.txt` dan `assets/favicon.svg` (opsional).
- [ ] `app/security/SystemTokenGenerator.java`: identitas service-account (`SYSTEM_USERNAME`, `SYSTEM_USER_ID`,
      `SYSTEM_ROLE`) disesuaikan atau class-nya dihapus jika tidak ada panggilan antar-service.

## 2. Keputusan awal

- [ ] Isi dan sepakati semua baris di [project-decisions.md](project-decisions.md).
- [ ] Hapus folder migration engine yang tidak dipakai di `src/main/resources/db/migration/` dan entri
      `engineArtifacts` yang tidak diperlukan di `build.gradle.kts` (opsional).
- [ ] Salin `env/example.env` ke `env/local.env` dan isi nilainya ([local-development.md](local-development.md)).

## 3. Bersihkan modul contoh `note` (wajib)

API `/api/v1/notes` hanya contoh template dan tidak boleh ikut ke proyek. Hapus atau sesuaikan semua yang berikut:

- [ ] Kode: folder `src/main/java/.../domain/note/` (seluruhnya).
- [ ] Migration: `src/main/resources/db/migration/<engine>/V1__create_notes.sql` di setiap engine. Ganti dengan
      `V1__...` milik proyek. Selama belum pernah dijalankan di environment mana pun, V1 boleh ditulis ulang;
      setelahnya perubahan wajib lewat migration baru.
- [ ] Tag Scalar: konstanta `NOTES` dan entri `allTags`-nya di `constants/ScalarTagConst.java`.
- [ ] Test: `src/test/java/.../domain/note/` (`NoteIntegrationTest`, `NoteStatusEnumTest`).
- [ ] Test yang memakai endpoint note sebagai contoh, ganti ke endpoint modul pertama proyek:
      - `app/OpenApiGroupsTest.java` (path `/api/v1/notes`, schema `NoteResponse`/`NoteRequest`, enum status)
      - `app/SecurityIntegrationTest.java` (preflight CORS ke `/api/v1/notes`)
- [ ] Seeder contoh: `src/main/resources/db/seeder/<engine>/S1__sample_notes.sql` di setiap engine, dan test
      `app/SeederIntegrationTest.java` (ganti dengan seeder milik proyek, atau hapus jika belum ada).
- [ ] Dokumentasi modul: folder `src/main/docs/note/`.
- [ ] Rujukan ke modul note di `AGENTS.md` (bagian "Enum dan nilai pilihan" dan "Modul referensi") serta di
      `src/main/docs/crud-guide.md`: arahkan ke modul pertama proyek, atau tulis ulang sebagai contoh umum.
- [ ] Database lokal lama (`./data/local.db` untuk SQLite) dihapus agar Flyway membuat ulang dari V1 yang baru.

Sebaiknya modul pertama proyek dibuat dulu dengan menyalin bentuk modul note (ikuti
`src/main/docs/crud-guide.md`), baru kemudian modul note dihapus, supaya selalu ada contoh yang lulus test.

## 4. Verifikasi

- [ ] `.\gradlew build` hijau (test + NullAway).
- [ ] `.\runLocal.bat` jalan, `/api/docs` tidak lagi menampilkan tag `Notes`.
- [ ] `grep -ri "note" src` tidak lagi menemukan sisa modul contoh (selain kata biasa di komentar).
