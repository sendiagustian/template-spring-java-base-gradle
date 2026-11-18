## Proyek

Template Spring Boot 4 (Java 25, Gradle Kotlin DSL) untuk REST API dengan JPA/Hibernate, Spring Data, dan
Flyway. Root package: `com.sendistudio.base`. Dipakai sebagai dasar service baru: salin, lalu ikuti
`docs/_setup/new-project-checklist.md` (ganti identitas, isi keputusan awal, hapus API contoh `note`).

## Keputusan awal proyek (wajib)

Baca `docs/_setup/project-decisions.md` di awal setiap sesi. Jika masih ada baris berstatus `BELUM DISEPAKATI`,
tanyakan dulu ke user sebelum membangun fitur, lalu catat jawabannya di file itu. Jangan memilih sendiri.
Yang harus disepakati: mode sesi (stateless/stateful) beserta metode scaling-nya, penyimpanan rate limit, engine
database, `APP_TIMEZONE`, dan origin CORS per environment.

## Bahasa

- Semua yang berkaitan dengan kode wajib berbahasa Inggris: komentar dan JavaDoc, nama file/folder/class/variabel,
  nama database/tabel/kolom, pesan response API, enum, serta teks dokumentasi API di Scalar (`@Operation`,
  `@Schema`, `@Tag`, deskripsi security scheme).
- Catatan dan dokumentasi `.md` (termasuk `CLAUDE.md`, `AGENTS.md`, isi kedua folder `docs/`) cukup berbahasa
  Indonesia. Istilah teknis dan nama kode di dalamnya tetap ditulis apa adanya.

## Perintah

```powershell
.\runLocal.bat                     # local: muat env/local.env, compile berkelanjutan + bootRun di satu terminal
.\runStaging.bat / .\runProd.bat   # sama, untuk profile staging / prod
.\run.ps1 local -NoWatch           # bootRun saja
. .\run.ps1 local -EnvOnly         # hanya memuat env/local.env ke terminal ini
.\gradlew build                    # Build + test + NullAway
.\gradlew test                     # Semua test (JUnit 5); tidak butuh env/*.env
.\gradlew test --tests "com.sendistudio.base.domain.note.NoteIntegrationTest"   # Satu class test
```

Profile: `local` (fallback default, port 5050), `staging` (port 8080), `prod` (port 8000). Docker per profile:
`Dockerfile-local`, `Dockerfile-staging`, `Dockerfile-prod`.

Run pertama: salin `env/example.env` ke `env/local.env` dan isi nilainya (detail di
`docs/_setup/local-development.md`).

## Dokumentasi

Ada dua folder dokumentasi dengan tujuan berbeda:

- `docs/` (root): dokumentasi kerja tim. `_setup/` (keputusan awal, checklist memulai proyek, cara
  menjalankan), `plans/` (rencana fitur), `tasks/<username>/` (checklist per orang), `code-reviews/YYYY-MM-DD/`
  (hasil review per tanggal, gitignored). Format setiap folder ada di `docs/README.md`.
- `src/main/docs/`: dokumentasi perilaku kode, satu folder per modul (`FLOW.md`,
  `NOTE.md`), plus `crud-guide.md`. Aturannya ada di `src/main/docs/README.md`.

Aturan untuk agent:

- Setiap selesai mengerjakan kode sebuah modul, buat atau perbarui `src/main/docs/<module>/`
  di perubahan yang sama. Pekerjaan belum dianggap selesai sebelum `FLOW.md` dan `NOTE.md` sesuai dengan kode.
- Saat membuat modul CRUD baru, ikuti `src/main/docs/crud-guide.md`.
- Hasil code review ditulis ke `docs/code-reviews/<tanggal review>/<cakupan>.md`.

## Arsitektur

Struktur di `src/main/java/com/sendistudio/base`:

- `app/`: plumbing framework, yaitu `configs/`, `converters/`, `filters/`, `interceptors/`, `handlers/` (+ exception custom),
  `properties/`, `annotations/`, `resolvers/`, `utils/`, `helpers/`, `security/`, `dialects/`
- `domain/<feature>/`: fitur bisnis (contoh lengkap ada di `domain/note`)
  - `_datas/requests/`: record request body dan filter query (divalidasi `jakarta.validation`)
  - `_datas/responses/`: payload response dari service (controller membungkusnya dengan envelope)
  - `_datas/enums/`: enum khusus domain
  - `_datas/views/`: projection query dan data perantara immutable yang bukan satu tabel
  - `_datas/parsers/`: penerjemah format (XLSX/JSON, dll.)
  - `entities/`: entity JPA, satu per tabel
  - `repositories/`: repository Spring Data (+ `Specification`)
  - `services/`: orkestrasi dan logika bisnis
  - `controllers/`: layer HTTP, tanpa logika bisnis
- `domain/_shared/services/`: service yang benar-benar dipakai dua domain atau lebih
- `constants/`: `ScalarTagConst`, `ExcludeEndpointConst`
- `data/`: tipe global, yaitu `entities/` (`IdEntity`, `BaseEntity`), `models/` (`UserModel`, `PagingModel`,
  `SortingModel`, `PageResultModel`), `responses/` (`WebResponse`, `DataResponse`, `DataPaginationResponse`),
  `enums/` (`ErrorCodeEnum`)

### Alur coding domain

Urutan layer wajib:

```
Controller  →  Service  →  Repository  →  Entity
```

1. **Migration + Entity**: tulis migration Flyway dulu, lalu entity yang memetakan tabelnya.
2. **Repository**: `JpaRepository` + `JpaSpecificationExecutor` bila perlu filter dinamis.
3. **Service**: inject repository lewat `@RequiredArgsConstructor`. Berisi aturan bisnis, validasi di luar
   bentuk request, transisi state, dan orkestrasi. Menerima `_datas/requests/`, mengembalikan `_datas/responses/`
   (atau `PageResultModel<...>` untuk list). Pakai `@Transactional` (`readOnly = true` untuk baca).
4. **Controller**: inject service, petakan verb HTTP, bungkus hasil dengan `DataResponse`/`DataPaginationResponse`,
   dan beri anotasi `@Tag(name = ScalarTagConst.X)`.
5. **Dokumentasi modul**: perbarui `src/main/docs/<module>/FLOW.md` dan `NOTE.md` (lihat bagian Dokumentasi).

### Penempatan data dan suffix file

- Nama file Java wajib menunjukkan perannya: `*Controller`, `*Service`, `*Repository`, `*Entity`, `*Request`,
  `*Response`, `*View`, `*Parser`, `*Util`, `*Model`, `*Converter`, dan `*Enum` untuk setiap enum.
- Entity tidak boleh keluar dari layer service. Controller hanya mengembalikan `_datas/responses/`. Mapping
  entity → response dilakukan di tipe response (`static from(...)`) atau di service.
- Hasil join dan kalkulasi masuk ke `_datas/views/` (projection interface/record), bukan entity.
- Request body dan filter query yang dikelompokkan masuk ke `_datas/requests/`. Jangan memecah signature menjadi
  banyak parameter skalar.
- Repository hanya berisi query: method turunan, `@Query`, `Specification`. Tidak boleh ada aturan bisnis atau
  pemanggilan service lintas domain.
- Fungsi stateless lintas domain masuk `app/utils/` dengan suffix `*Util`. Helper khusus domain tetap di domainnya.
- Service baru dipindah ke `domain/_shared/services/` hanya jika memang sudah dipakai dua domain atau lebih.

### Enum dan nilai pilihan

Contoh lengkapnya `NoteStatusEnum` di `domain/note` (+ kolom `status` di migration `V1__create_notes.sql`, endpoint
`GET /api/v1/notes/options`, `NoteStatusEnumTest`). Infrastruktur generiknya ada di `app/converters/`.

1. Field request maupun response yang nilainya berupa pilihan tetap (status, type, kategori, action, scope,
   option/select) wajib bertipe enum, bukan `String`. Nilai di luar daftar otomatis ditolak: di body JSON → 400
   `malformed_body`; di query param → 422 `validation_failed` (`errors.<field>`).
2. Enum mengimplementasikan `ValueEnum`: nilai JSON-nya `value()` snake_case huruf kecil (lewat `@JsonValue` di
   interface), plus `@JsonCreator static fromValue(String)` yang memanggil `ValueEnum.fromValue(...)`. Query param
   dan path variable dibind dengan nilai yang sama oleh `ValueEnumConverterFactory` (bukan nama konstanta Java).
3. Di database disimpan sebagai string nilai enum, tidak pernah ordinal. Pakai `AttributeConverter`: setiap enum
   punya nested `public static class Converter extends ValueEnumConverter<XEnum>`, dan field entity diberi
   `@Convert(converter = XEnum.Converter.class)`. Dengan begitu nilai DB = nilai JSON. Kolomnya wajib diberi CHECK
   constraint bernama (`ck_<tabel>_<kolom>`) dengan daftar nilai yang sama persis, di setiap engine
   `db/migration/<engine>/`.
4. Setiap konstanta enum wajib punya JavaDoc singkat berbahasa Inggris.
5. Enum yang hanya dipakai satu domain ditaruh di `domain/<feature>/_datas/enums/`, yang dipakai lintas domain di
   `data/enums/` (contoh `ErrorCodeEnum`, `SortDirectionEnum`). Suffix `*Enum` wajib.
6. Schema OpenAPI/Scalar harus menampilkan daftar nilai enum (snake_case) untuk field request, response, dan query
   param. `OpenApiSchemaConfig` sudah menangani ini lewat `@JsonValue`; buktikan dengan assertion di
   `OpenApiGroupsTest` untuk setiap enum baru.
7. Jika FE butuh daftar pilihan untuk dropdown, sediakan dari enum yang sama lewat endpoint options
   (`OptionResponse.of(XEnum.values())`), jangan hardcode list terpisah. Label tampilan didefinisikan di enum
   (`label()`; default sama dengan `value()`).
8. Menambah, mengubah, atau menghapus nilai enum wajib disertai migration baru yang memperbarui CHECK constraint
   di semua engine (migration lama tidak diedit). PostgreSQL/MySQL/Oracle: drop lalu tambah ulang constraint.
   SQLite tidak bisa mengubah CHECK, jadi butuh migration rebuild tabel. Test seperti `NoteStatusEnumTest` memastikan
   CHECK terbaru di setiap engine sama dengan isi enum.

### Null safety

Aturan null diterapkan secara ketat dan diperiksa saat build, bukan hanya sebagai warning IDE.

- Setiap package di `src/main/java` wajib punya `package-info.java` dengan `@NullMarked` (JSpecify). Artinya semua
  tipe dianggap non-null kecuali diberi `org.jspecify.annotations.@Nullable`. Package baru wajib langsung dibuatkan
  `package-info.java`.
- NullAway (lewat Error Prone) berjalan di setiap `compileJava` dengan severity ERROR. Potensi null dereference,
  `return null` dari method non-null, atau mengirim nilai `@Nullable` ke parameter non-null menggagalkan build.
- Jangan mematikan NullAway, memakai `@SuppressWarnings("NullAway")`, atau `@NullUnmarked` untuk menghindari error.
  Perbaiki kontraknya: beri `@Nullable` jika null memang valid, atau beri nilai awal jika tidak.
- Pola yang dipakai:
  - Field wajib diberi nilai awal (`private String title = "";`, `= new Cors()`), field opsional diberi `@Nullable`.
  - Nilai dari luar (Spring `@Nullable`, `getParameter`, `getHeader`) disimpan ke variabel lokal, dicek, lalu
    dipakai. Jangan memanggil getter yang sama dua kali setelah cek null.
  - Pakai `Optional` untuk hasil yang mungkin kosong dari method publik; `@Nullable` untuk parameter/field opsional.
  - Model sederhana ditulis sebagai `record` (contoh `UserModel`, `PagingModel`, `SortingModel`).
  - Hindari meng-override method library yang parameternya tidak beranotasi (Eclipse melaporkan "illegal
    redefinition"); pakai bean lambda atau konfigurasi (contoh `ServerConfig`, `JacksonConfig`).
  - Jika override method library yang return-nya `@Nullable` tetapi implementasi kita tidak pernah mengembalikan null,
    tulis `@NonNull` secara eksplisit di return-nya (contoh `PageParamsResolver.resolveArgument`). Default
    `@NullMarked` saja akan dilaporkan bentrok dengan anotasi warisan.
- `lombok.config` membuat getter/setter Lombok ikut membawa `@Nullable` dari field.
- Test tidak diperiksa NullAway, tetapi tetap tidak boleh menimbulkan error null di IDE. Jangan membuat
  `package-info.java` di `src/test`: package test yang namanya sama dengan package main sudah ikut `@NullMarked` dari
  main, dan file kedua dengan nama package yang sama akan bentrok di classpath.
- VS Code memakai anotasi yang sama (`.vscode/settings.json` + `.vscode/jdt.prefs`): pelanggaran null di kode kita
  adalah error, sedangkan konversi dari library tanpa anotasi (JDK, jjwt, Hamcrest) diabaikan seperti NullAway.

### Entity dan JPA

- Turunkan dari `BaseEntity` (id identity + `created_at`/`updated_at` yang diisi auditing) atau `IdEntity`
  (id tanpa timestamp). Tabel dengan key lain mendeklarasikan `@Id` sendiri. `id` dan timestamp bertipe `@Nullable`
  karena kosong sebelum persist; mapping ke response memeriksanya (contoh `NoteResponse.from`).
- Selalu tulis `@Table(name = ...)` dan `@Column(name = ...)` secara eksplisit. Nama tabel/kolom snake_case
  bahasa Inggris, nama tabel jamak (`notes`, `order_items`).
- `ddl-auto=validate`: Hibernate memvalidasi entity terhadap skema saat startup. Mapping yang tidak cocok harus
  gagal, jangan pernah di-"perbaiki" otomatis.
- Bebas N+1 query:
  - Semua relasi `@ManyToOne`/`@OneToOne` wajib `fetch = FetchType.LAZY`. Koleksi selalu lazy.
  - Data relasi yang dibutuhkan response diambil sekaligus dengan `@EntityGraph`, `JOIN FETCH`, atau projection
    di `_datas/views/`. Jangan mengakses relasi lazy di dalam loop.
  - `open-in-view` dimatikan dan `default_batch_fetch_size` diset 50 sebagai jaring pengaman, bukan solusi utama.
  - Setiap endpoint list wajib punya test yang membatasi jumlah query dengan `countStatements(...)` dari
    `IntegrationTestBase` (contoh: `NoteIntegrationTest.listRunsAFixedNumberOfQueries`).
- Jangan menambah cascade atau orphan removal tanpa alasan yang ditulis di komentar entity.

### Migration (Flyway)

- Lokasi: `src/main/resources/db/migration/<engine>/V<n>__<deskripsi>.sql`, dengan `<engine>` = `sqlite`,
  `postgresql`, `mysql`, atau `oracle`. Spring memilih folder sesuai URL JDBC (`{vendor}`).
- Setiap perubahan skema harus lewat migration. Tidak boleh ada DDL langsung di database.
- Migration yang sudah dijalankan atau dirilis tidak boleh diedit. Perubahan berikutnya dibuat sebagai file
  `V<n+1>` baru yang additive.
- Data seed ada di `src/main/resources/db/seeder/<engine>/S<n>__<deskripsi>.sql` (sejajar `db/migration`), dijalankan
  `SeederHelper` saat startup jika `SEED_ENABLED=true` (default `false`). Seeder tidak punya riwayat, jadi setiap
  insert wajib idempotent: `INSERT ... SELECT ... WHERE NOT EXISTS (...)` berdasarkan kunci natural (MySQL/Oracle
  memakai `FROM DUAL`). Seeder hanya berisi data, tidak pernah DDL. Data yang wajib ada agar aplikasi berjalan masuk
  migration. Detail dan contoh: `docs/_setup/local-development.md` bagian Seeder.
- SQL yang mengubah data di database bersama (INSERT/UPDATE/DELETE/ALTER/DROP/TRUNCATE) harus ditampilkan
  lengkap beserta dampaknya, lalu tunggu konfirmasi user. Query baca boleh langsung dijalankan.

### Pemilihan engine database

Satu engine untuk semua profile, diset sekali lewat `database.engine` di `properties/database.yaml` (atau env
`DATABASE_ENGINE`): `sqlite`, `postgresql`, `mysql`, atau `oracle`. Tiap profile hanya mengisi
`url`/`username`/`password`. Nilainya dibind ke enum `DatabaseEngine` yang membawa class driver, ukuran pool
(SQLite = 1 writer), dan dialect yang dipaksakan (hanya SQLite, lewat `app/dialects/SqliteDialect`). Saat build,
`build.gradle.kts` membaca `database.yaml` lalu membundel driver JDBC, modul Flyway, dan dialect engine tersebut.
`-PdbEngines=...` meng-override untuk build ramping, dan Dockerfile memakai `ARG DB_ENGINES`. Menambah engine baru
= satu konstanta enum + satu entri `engineArtifacts` di `build.gradle.kts` + satu folder migration.

### Konfigurasi

`application.yaml` hanya berisi identitas aplikasi dan daftar import. Setiap pengaturan masuk ke file grupnya di
`src/main/resources/properties/`:

| File | Isi |
|------|-----|
| `server.yaml` | host/port per profile, `server.*` Tomcat, virtual threads, multipart, error web |
| `logging.yaml` | level, pola, dan file log |
| `database.yaml` | engine + koneksi per profile (opsional, gitignored; bisa diganti env) |
| `persistence.yaml` | JPA/Hibernate, Flyway, dan flag seeder (`application.seeder.enabled`) |
| `api.yaml` | konvensi JSON dan `application.timezone` |
| `security.yaml` | session policy, CORS, rate limit, secret JWT, password jasypt |
| `scalar.yaml` | springdoc dan Scalar UI |

- Pengaturan baru masuk ke file grup yang sesuai (atau file grup baru yang di-import di `application.yaml`) beserta
  class properties-nya di `app/properties/`. Jangan menambah key langsung di `application.yaml`.
- Blok per profile (`local`/`staging`/`prod`) dipilih `ProfileHelper.pick(...)` saat runtime, jadi port dan
  DataSource TIDAK diset lewat `server.port` atau `spring.datasource.*`.
- Secret dan nilai yang berbeda per environment tidak pernah ditulis di yaml. Yaml hanya berisi placeholder env
  (`${APP_SECRET_TOKEN}` tanpa default jika wajib), dan daftar lengkap variabelnya ada di `env/example.env`. Variabel
  baru wajib ditambahkan ke `env/example.env` dan ke komentar di `Dockerfile-*`.

### Tanggal dan waktu

- Setiap penulisan tanggal-waktu memakai tipe `java.time.Instant` dan kolom `TIMESTAMP` yang menyimpan UTC
  (`hibernate.jdbc.time_zone=UTC`). MySQL memakai `DATETIME(6)` karena `TIMESTAMP` MySQL berhenti di 2038.
  Jangan simpan tanggal-waktu sebagai string, dan jangan pakai `LocalDateTime` untuk momen waktu.
- Zona konversi default diset lewat env `APP_TIMEZONE` (`application.timezone` di `api.yaml`), wajib diisi eksplisit
  di setiap environment. Response API mengirim `Instant` sebagai ISO 8601 dengan offset zona itu
  (`2026-10-20T09:00:00+07:00`, lihat `JacksonConfig`). Input dari client harus ISO 8601 dengan offset.
- Logika "tanggal lokal" (hari ini, awal bulan) memakai `AppProperties.getTimezone()`, bukan zona JVM.

### Keamanan

Endpoint, alur, dan aturan keamanan di bawah ini berlaku untuk semua API baru.

- **Sesi**: `application.security.session-policy` (`APP_SESSION_POLICY`) diisi sesuai keputusan awal proyek.
  Default `stateless`: `JwtAuthFilter` membangun `UserModel` dari klaim token (`sub`, `userId`, `role`) tanpa
  akses database.
- **JWT**: `JwtTokenUtil` punya tiga jenis token (`AccessToken`, `RefreshToken`, `ForgotPasswordToken`) dengan secret
  masing-masing dari `application.security.jwt.*` (env `APP_SECRET_TOKEN`, `APP_SECRET_REFRESH`,
  `APP_SECRET_FORGOT_PASSWORD`, minimal 32 karakter). Token selalu punya masa berlaku; token kedaluwarsa, salah tanda
  tangan, atau dari jenis lain ditolak. Startup gagal jika secret tidak di-set.
- **CSRF (default aktif)**: semua POST/PUT/PATCH/DELETE wajib membawa token CSRF (cookie `XSRF-TOKEN` + header
  `X-XSRF-TOKEN` dengan nilai sama). Client tanpa cookie mengambil token dari `GET /api/csrf-token`.
  `ExcludeEndpointConst.csrfIgnored` sengaja kosong. Pengecualian CSRF harus didiskusikan dan disetujui dulu.
- **CORS**: dikonfigurasi di kode (`SecurityConfig`), bukan di reverse proxy/web server. Origin diambil dari
  `CORS_ALLOWED_ORIGINS` (dipisah koma) dan tidak boleh `*` (startup gagal). Header yang diizinkan didaftar
  eksplisit.
- **Rate limit**: endpoint yang berpotensi disalahgunakan (login, register, lupa password, form publik, semua
  write, endpoint mahal atau yang menyentuh database tanpa auth) wajib diberi `@RateLimited(requests, windowSeconds)`.
  Saat membuat API baru, putuskan bersama user secara transparan apakah endpoint itu perlu rate limit dan berapa
  batasnya, lalu tulis keputusannya di `src/main/docs/<module>/NOTE.md`. Penyimpanan bawaan in-memory hanya untuk 1 instance
  (lihat keputusan scaling).
- **IDOR**: data milik user selalu diambil lewat query yang di-scope ke pemiliknya
  (`findByIdAndOwnerId(id, user.id())`, `Specification` dengan filter owner). Jangan pernah `findById` lalu cek
  pemilik belakangan, dan jangan menerima `owner_id`/`user_id` dari request. Data milik orang lain dijawab 404
  (bukan 403) agar keberadaan id tidak bocor. ID dari URL tetap divalidasi (`@Positive`). Setiap modul wajib punya
  test akses lintas user (contoh: `anotherUserCannotReachTheNote`).
- **Mass assignment dan validasi input**: setiap request punya tipe sendiri di `_datas/requests/` yang hanya berisi
  field yang boleh diisi client, dan wajib diberi constraint `jakarta.validation` (`@NotBlank`, `@Size`, `@Positive`,
  dst.) serta `@Valid` di controller. Entity tidak boleh menjadi `@RequestBody`. Field yang tidak dideklarasikan
  ditolak (`fail-on-unknown-properties: true` → 400 `malformed_body`). Service menyalin field satu per satu ke entity.
  Field seperti owner, role, status, dan timestamp tidak pernah diambil dari request.
- **Alamat client**: `server.forward-headers-strategy: native`, sehingga `IpHelper` cukup memakai
  `getRemoteAddr()`. Jangan mem-parse `X-Forwarded-For` sendiri. Proxy publik didaftarkan di
  `SERVER_TOMCAT_REMOTEIP_INTERNAL_PROXIES`.
- Endpoint publik didaftarkan terpusat di `ExcludeEndpointConst`, bukan di `SecurityConfig`.

### Standar response

- Envelope: `{success, code, message, data, meta, errors}`. Field `null` tidak dikirim, dan `code` hanya muncul saat
  error (`ErrorCodeEnum`).
- Nama field JSON snake_case (naming Jackson global). Pagination `meta` = `page`, `per_page`, `total`,
  `total_pages`.
- Validasi gagal → 422 dengan `errors` berbentuk `{field_snake_case: [pesan]}`. Kegagalan validasi bisnis di
  service dilempar sebagai `ValidationFailedException`.
- Error dilempar memakai exception di `app/handlers/exceptions/` (`ResourceNotFoundException`,
  `BadRequestException`, `ConflictException`, dst.), lalu dipetakan oleh `GlobalExceptionHandler`. Teks error
  database hanya di-log, tidak pernah dikembalikan ke client.

### API docs (Scalar)

springdoc + Scalar UI di `/api/docs` (spec di `/v3/api-docs`, per grup di `/v3/api-docs/<grup>`). Konfigurasinya
ada di `properties/scalar.yaml` (tema, layout, override prod) dan `ScalarConfig`.

- Grup dokumen dideklarasikan di `OpenApiGroupConfig`: `v1` (`/api/v1/**`, dengan lock Authorization) dan
  `system` (health check + CSRF, tanpa lock). Prefix atau surface baru wajib punya grup sendiri.
- Setiap operasi write otomatis diberi requirement header CSRF, jadi "Try it" di Scalar ikut mengirim token.
- Schema ditampilkan snake_case (`OpenApiSchemaConfig`). Tambahkan `@ParameterObject` pada filter
  `@ModelAttribute` supaya field-nya muncul sebagai query param.
- Tag endpoint pakai `@Tag(name = ScalarTagConst.X)` dan daftarkan tag baru di `ScalarTagConst`.
- Matikan di prod dengan `SCALAR_ENABLED=false`.

### Konvensi request

- Constructor injection via Lombok `@RequiredArgsConstructor`, tanpa field `@Autowired`.
- Filter GET dikelompokkan dalam `@Valid @ParameterObject @ModelAttribute ...Request`. Perintah JSON memakai
  `@Valid @RequestBody ...Request`.
- Pagination/sorting memakai `@PageParams`/`@SortParams` (query `page`, `per_page`, `sort_by`, `sort_direction`)
  dengan `@ApiPageParams`/`@ApiSortParams`. `per_page` dibatasi `maxSize` dan nilai yang lebih besar dipotong.
  `sort_direction` adalah `SortDirectionEnum` (`asc`/`desc`, huruf besar juga diterima); nilai lain ditolak 400.
- `PagingModel` dan `SortingModel` diteruskan apa adanya ke service. Service memakai `PageUtil.toPageable` dengan
  peta nama sort API → properti entity yang di-allow-list, ditulis type-safe (`Map<String, TypedPropertyPath<XEntity, ?>>`
  berisi `XEntity::getTitle`, dst.; juga untuk `Sort.by(...)`), bukan string nama properti. Kolom dari client tidak
  boleh masuk query langsung.
- User yang login diambil dengan `@Parameter(hidden = true) @AuthenticationPrincipal UserModel user`, lalu
  `user.id()` diteruskan ke service.
- `@ApiTokenHeader` dipasang di level controller jika semua endpoint butuh JWT, atau di level method untuk
  controller campuran.

### Testing

- `IntegrationTestBase` menjalankan app lengkap dengan file SQLite sementara (tanpa Docker) dan secret uji:
  Flyway menjalankan migration `sqlite`, Hibernate memvalidasi semua entity, dan MockMvc tersedia. Untuk engine lain,
  tambahkan base Testcontainers sesuai engine yang dipilih.
- Request write di test memakai `csrfToken()` dari base class, bukan `csrf()` milik spring-security-test (yang
  mengganti repository CSRF untuk test berikutnya). Token JWT dibuat dengan `bearer(userId)`.
- Setiap modul minimal punya test: alur CRUD, akses lintas user (IDOR), field tak dikenal ditolak, validasi 422, enum
  (nilai valid tersimpan sebagai value, nilai tidak valid ditolak, schema memuat daftar nilai),
  write tanpa CSRF ditolak, rate limit, dan batas jumlah query untuk list.
- Test properties tanpa database memakai `@Configuration` minimal (lihat `AppPropertiesTest`). Jangan
  component-scan seluruh app di sana.

### Modul referensi

`domain/note` (+ `db/migration/*/V1__create_notes.sql`, tag `ScalarTagConst.NOTES`, `NoteIntegrationTest`,
`NoteStatusEnumTest`, `src/main/docs/note/`) adalah contoh lengkap semua aturan di atas, bukan fitur proyek. Saat
proyek baru dimulai, salin bentuknya untuk modul pertama, lalu hapus semuanya mengikuti bagian 3
`docs/_setup/new-project-checklist.md`. Jika agent menemukan modul note masih ada di proyek yang sudah berjalan,
ingatkan user untuk membersihkannya.
