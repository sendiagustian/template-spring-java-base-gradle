# Panduan Modul CRUD

Langkah membuat modul CRUD baru. Contoh lengkap yang mengikuti semua langkah ini ada di `domain/note`
(dokumentasinya di [note/FLOW.md](note/FLOW.md)). Aturan lengkapnya ada di `AGENTS.md`.

Contoh berikut memakai modul `order` dengan tabel `orders`.

## 0. Sebelum mulai

- Pastikan `docs/_setup/project-decisions.md` (root) sudah disepakati.
- Sepakati bersama user endpoint mana yang diberi rate limit dan berapa batasnya.
- Tentukan apakah data dimiliki user (perlu scoping owner untuk IDOR) atau data bersama.

## 1. Enum untuk field pilihan

Setiap field dengan pilihan tetap (status, type, kategori, ...) menjadi enum. Contoh: `NoteStatusEnum`.

- `domain/order/_datas/enums/OrderStatusEnum.java` (atau `data/enums/` jika dipakai lintas domain), implements
  `ValueEnum`, dengan konstruktor `(value, label)` dan JavaDoc bahasa Inggris di setiap konstanta.
- Nilai snake_case huruf kecil (`pending`, `in_progress`); label opsional untuk dropdown.
- `@JsonCreator public static OrderStatusEnum fromValue(String value)` → `ValueEnum.fromValue(...)`.
- Nested `public static class Converter extends ValueEnumConverter<OrderStatusEnum>` untuk JPA.

## 2. Migration

`src/main/resources/db/migration/<engine>/V<n>__create_orders.sql` untuk engine yang dipakai proyek.

- Nama tabel/kolom bahasa Inggris, snake_case, tabel jamak.
- Kolom waktu `TIMESTAMP` (MySQL: `DATETIME(6)`), nilai UTC. `created_at`/`updated_at` `NOT NULL`.
- Index untuk kolom yang dipakai filter, terutama kolom owner.
- Kolom enum: `VARCHAR` + CHECK constraint bernama `ck_orders_status` dengan daftar nilai yang sama persis dengan
  enum, di setiap engine. Mengubah daftar nilai nanti = migration baru (lihat `AGENTS.md`, bagian Enum).

## 3. Entity

`domain/order/entities/OrderEntity.java`, turunan `BaseEntity`.

- `@Table`/`@Column` eksplisit. Field wajib diberi nilai awal (`= ""`), field opsional diberi `@Nullable`.
- Relasi `@ManyToOne(fetch = FetchType.LAZY)`. Jangan menambah cascade tanpa alasan tertulis.
- Field enum: `@Convert(converter = OrderStatusEnum.Converter.class)` + `@Column(name = "status", ...)`, dengan nilai
  awal (`= OrderStatusEnum.PENDING`). Jangan pakai ordinal.

## 4. Repository

`domain/order/repositories/OrderRepository.java`:
`JpaRepository<OrderEntity, Long>` + `JpaSpecificationExecutor<OrderEntity>`.

- Untuk data milik user: `Optional<OrderEntity> findByIdAndOwnerId(Long id, String ownerId)` dan
  `Specification` `ownedBy(ownerId)`. Jangan sediakan jalur `findById` untuk dipakai service.
- Relasi yang dibutuhkan response: `@EntityGraph(attributePaths = ...)` atau query `JOIN FETCH`.

## 5. Request dan response

- `_datas/requests/OrderRequest.java`: record berisi field yang boleh diisi client saja, dengan constraint
  `jakarta.validation` di setiap field. Field opsional diberi `@Nullable`.
- `_datas/requests/OrderFilterRequest.java`: filter list (record, field `@Nullable`).
- `_datas/responses/OrderResponse.java`: record dengan `static from(OrderEntity)`. Timestamp bertipe `Instant`.
- Field pilihan di request, filter, dan response bertipe enum, bukan `String`.
- Jika FE butuh dropdown: `_datas/responses/OrderOptionsResponse.java` berisi `List<OptionResponse>` dari
  `OptionResponse.of(OrderStatusEnum.values())`, disajikan lewat `GET /api/v1/orders/options`.

## 6. Service

`domain/order/services/OrderService.java`:

- Setiap method menerima `ownerId` (jika data milik user) dan meneruskannya ke repository.
- Data tidak ditemukan atau milik orang lain → `ResourceNotFoundException` (404).
- Salin field request ke entity satu per satu di method `apply(...)`.
- List: `PageUtil.toPageable(paging, sorting, SORTABLE_FIELDS, DEFAULT_SORT)` lalu kembalikan `PageResultModel`.
  `SORTABLE_FIELDS` dan `DEFAULT_SORT` memakai method reference (`OrderEntity::getCreatedAt`), bukan string.
- Update: `saveAndFlush` agar `updated_at` sudah terisi sebelum response dibuat.
- `@Transactional(readOnly = true)` untuk baca, `@Transactional` untuk tulis.

## 7. Controller

`domain/order/controllers/OrderController.java`:

- `@RequestMapping("/api/v1/orders")`, `@ApiTokenHeader`, `@Tag(name = ScalarTagConst.ORDERS)`; daftarkan tag di
  `ScalarTagConst`.
- User diambil dengan `@Parameter(hidden = true) @AuthenticationPrincipal UserModel user`, lalu `user.id()`.
- `@Valid @RequestBody`, `@Valid @ParameterObject @ModelAttribute`, `@PathVariable @Positive Long id`.
- `@RateLimited(...)` sesuai kesepakatan; `@ResponseStatus(HttpStatus.CREATED)` untuk create.
- `@Operation(summary = ...)` bahasa Inggris untuk Scalar.

## 8. Test

`src/test/java/.../domain/order/OrderIntegrationTest.java`, turunan `IntegrationTestBase`. Minimal:

- [ ] Alur create → detail → update → delete oleh pemilik
- [ ] User lain mendapat 404 untuk detail, update, delete, dan tidak melihat data di list
- [ ] Field yang tidak dideklarasikan ditolak (400 `malformed_body`)
- [ ] Validasi gagal → 422 dengan `errors`
- [ ] Write tanpa CSRF → 403 `csrf_invalid` (request lain memakai `csrfToken()`)
- [ ] Rate limit → 429 dengan `Retry-After`
- [ ] List memakai jumlah query tetap (`countStatements(...)`)
- [ ] Enum: nilai valid tersimpan di DB sebagai value dan dikembalikan snake_case; nilai tidak valid di body → 400,
      di query param → 422
- [ ] Schema OpenAPI memuat daftar nilai enum (assertion di `OpenApiGroupsTest`)
- [ ] CHECK constraint di setiap engine sama dengan enum (test seperti `NoteStatusEnumTest`)

## Opsional: data contoh (seeder)

Jika modul butuh data awal untuk dicoba di local, tambahkan `src/main/resources/db/seeder/<engine>/S<n>__orders.sql`
di setiap engine dengan pola `INSERT ... SELECT ... WHERE NOT EXISTS (...)` (contoh: `S1__sample_notes.sql`), lalu
tambahkan test idempoten seperti `SeederIntegrationTest`.

## 9. Dokumentasi dan pengecekan akhir

- [ ] `src/main/docs/order/FLOW.md` dan `src/main/docs/order/NOTE.md` dibuat/diperbarui
- [ ] `.\gradlew build` hijau (termasuk NullAway)
- [ ] Endpoint tampil benar di `/api/docs` (grup `v1`)
