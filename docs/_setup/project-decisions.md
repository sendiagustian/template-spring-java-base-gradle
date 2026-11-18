# Keputusan Awal Proyek

File ini wajib diisi dan disepakati bersama sebelum fitur pertama dibangun. Agent (Claude/AI lain) harus
membaca file ini di awal sesi. Selama masih ada baris berstatus `BELUM DISEPAKATI`, agent wajib menanyakannya
ke user dulu, lalu mencatat jawabannya di sini. Agent tidak boleh memilih sendiri.

| # | Keputusan | Pilihan | Status |
|---|-----------|---------|--------|
| 1 | Mode sesi: stateless atau stateful | `stateless` (JWT di header, tanpa sesi server) / `if_required` (sesi server, perlu Spring Session) | BELUM DISEPAKATI |
| 2 | Metode scaling | 1 instance / horizontal (N instance di belakang load balancer) / sticky session | BELUM DISEPAKATI |
| 3 | Penyimpanan rate limit | in-memory (cukup untuk 1 instance) / Redis atau store bersama (wajib jika horizontal) | BELUM DISEPAKATI |
| 4 | Engine database | `sqlite` / `postgresql` / `mysql` / `oracle` | BELUM DISEPAKATI |
| 5 | Zona waktu default (`APP_TIMEZONE`) | contoh: `Asia/Jakarta`, `UTC` | BELUM DISEPAKATI |
| 6 | Origin CORS per environment (`CORS_ALLOWED_ORIGINS`) | daftar origin frontend untuk local, staging, prod | BELUM DISEPAKATI |

## Panduan memilih

### 1–3. Stateless vs stateful dan scaling

- **Stateless** (default template): tidak ada data sesi di server, setiap request membawa JWT. Instance bisa
  ditambah atau dikurangi bebas di belakang load balancer. Konsekuensinya, state bersama (rate limit, cache,
  blacklist token) harus disimpan di store bersama seperti Redis begitu jumlah instance lebih dari satu.
- **Stateful** (`APP_SESSION_POLICY=if_required`): login disimpan di sesi server dengan cookie `SESSION`.
  Agar bisa jalan di lebih dari satu instance, sesi harus disimpan di store bersama (Spring Session JDBC atau
  Redis). Sticky session hanya boleh dipakai sebagai solusi sementara. Login flow dan Spring Session belum ada di
  template, jadi harus ditambahkan saat opsi ini dipilih.
- `RateLimitInterceptor` bawaan menyimpan hitungan di memori instance. Cara ini hanya benar untuk 1 instance.
  Jika pilihan scaling-nya horizontal, ganti penyimpanannya ke store bersama sebelum production.

### 4. Engine database

Set `database.engine` di `properties/database.yaml` (atau env `DATABASE_ENGINE`). Migration ditulis di
`src/main/resources/db/migration/<engine>/`. Folder engine yang tidak dipakai boleh dihapus setelah keputusan ini
disepakati.

### 5. Zona waktu

Semua nilai tanggal-waktu disimpan sebagai `TIMESTAMP` dalam UTC. `APP_TIMEZONE` hanya menentukan offset saat
nilai dikirim ke client (contoh `2026-10-20T09:00:00+07:00`) dan zona untuk logika bisnis berbasis tanggal lokal
(misalnya "hari ini"). Set nilainya secara eksplisit di setiap environment, jangan mengandalkan default.

## Catatan keputusan

<!-- Isi dengan format: YYYY-MM-DD, keputusan, alasan, disepakati oleh siapa -->
