# Local Development

## Prasyarat

- JDK 25 (Gradle toolchain akan memakai JDK 25 yang terpasang)
- PowerShell (bawaan Windows; terminal default VS Code di Windows)
- Keputusan di [project-decisions.md](project-decisions.md) sudah disepakati

## Environment variable per environment

Nilai yang tidak boleh ada di `properties/*.yaml` (secret, origin CORS, zona waktu, koneksi database) disimpan di
file env per environment. Template-nya ada di root repository: `env/example.env` (sejajar dengan `src/`).

1. Salin `env/example.env` ke `env/local.env` (juga `env/staging.env` / `env/prod.env` jika perlu menjalankan
   profile itu di mesin sendiri). File `env/*.env` gitignored, kecuali `example.env`.
2. Isi semua `APP_SECRET_*` (minimal 32 karakter). Cara generate ada di bawah.
3. Variabel baru yang wajib di-set per environment selalu ditambahkan ke `env/example.env` dan ke daftar di bawah
   beserta komentarnya, juga ke daftar di `Dockerfile-*`.

Di server (staging/prod), variabel yang sama di-set di platform deployment, bukan lewat file.

### Daftar variabel (siap salin)

Isi `env/local.env` minimal seperti ini. Untuk staging/prod, ganti blok database dengan prefix profile-nya
(`DATABASE_STAGING_*` / `DATABASE_PROD_*`) dan sesuaikan nilai lainnya.

```properties
# --- Database (pengganti properties/database.yaml) ---
DATABASE_ENGINE=sqlite
DATABASE_LOCAL_URL=jdbc:sqlite:./data/local.db
# DATABASE_LOCAL_USERNAME=
# DATABASE_LOCAL_PASSWORD=
# DATABASE_STAGING_URL=jdbc:postgresql://localhost:5432/db_staging
# DATABASE_STAGING_USERNAME=
# DATABASE_STAGING_PASSWORD=
# DATABASE_PROD_URL=jdbc:postgresql://localhost:5432/db_prod
# DATABASE_PROD_USERNAME=
# DATABASE_PROD_PASSWORD=

# --- Secret (wajib, tanpa default, minimal 32 karakter; app tidak mau start jika kosong) ---
APP_SECRET_TOKEN=
APP_SECRET_REFRESH=
APP_SECRET_FORGOT_PASSWORD=
APP_SECRET_ENCRYPTOR=

# --- Keputusan awal proyek (docs/_setup/project-decisions.md) ---
APP_TIMEZONE=Asia/Jakarta
APP_SESSION_POLICY=stateless
CORS_ALLOWED_ORIGINS=http://localhost:3000,http://localhost:5050

# --- Opsional ---
# SCALAR_ENABLED=true
# RATE_LIMIT_ENABLED=true
# SEED_ENABLED=false
# SERVER_TOMCAT_REMOTEIP_INTERNAL_PROXIES=
```

| Variabel | Wajib | Default | Keterangan |
|----------|-------|---------|------------|
| `DATABASE_ENGINE` | ya* | - | `sqlite`, `postgresql`, `mysql`, `oracle` (*atau isi `database.yaml`) |
| `DATABASE_<PROFILE>_URL` / `_USERNAME` / `_PASSWORD` | ya* | - | koneksi untuk profile `LOCAL`, `STAGING`, `PROD` |
| `APP_SECRET_TOKEN` | ya | - | secret access token JWT |
| `APP_SECRET_REFRESH` | ya | - | secret refresh token JWT |
| `APP_SECRET_FORGOT_PASSWORD` | ya | - | secret token lupa password |
| `APP_SECRET_ENCRYPTOR` | ya | - | password jasypt (`ENC(...)`, `EncryptUtil`) |
| `APP_TIMEZONE` | ya | `Asia/Jakarta` | zona waktu tampilan; penyimpanan selalu UTC |
| `APP_SESSION_POLICY` | ya | `stateless` | `stateless` atau `if_required` |
| `CORS_ALLOWED_ORIGINS` | ya | `http://localhost:3000,http://localhost:5050` | origin frontend, dipisah koma, tidak boleh `*` |
| `SCALAR_ENABLED` | tidak | `true` | set `false` di prod |
| `RATE_LIMIT_ENABLED` | tidak | `true` | hanya dimatikan untuk load test |
| `SEED_ENABLED` | tidak | `false` | jalankan seeder saat startup (lihat bagian Seeder) |
| `SERVER_TOMCAT_REMOTEIP_INTERNAL_PROXIES` | tidak | - | IP proxy publik (mis. Cloudflare) di depan aplikasi |

Generate secret di PowerShell (jalankan sekali per secret):

```powershell
$b = New-Object byte[] 32; [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($b); [Convert]::ToBase64String($b)
```

## Seeder

Data contoh atau master data awal ada di `src/main/resources/db/seeder/<engine>/S<n>__<deskripsi>.sql`, sejajar
dengan folder `db/migration/`. Script dijalankan berurutan (`S1`, `S2`, ...) oleh `SeederHelper` saat startup jika
`SEED_ENABLED=true`:

```powershell
# sekali jalan di local: set di env/local.env, atau langsung di terminal sebelum run
$env:SEED_ENABLED = "true"; .\run.ps1 local
```

- Seeder tidak punya tabel riwayat, jadi bisa berjalan berkali-kali. Setiap insert wajib dicek dulu agar tidak
  duplikat: `INSERT INTO ... SELECT ... WHERE NOT EXISTS (SELECT 1 FROM ... WHERE <kunci natural>)`. MySQL dan
  Oracle memakai `FROM DUAL` sebelum `WHERE`. Contoh: `db/seeder/<engine>/S1__sample_notes.sql`.
- Timestamp diisi UTC dengan fungsi tiap engine: PostgreSQL `CURRENT_TIMESTAMP AT TIME ZONE 'UTC'`, MySQL
  `UTC_TIMESTAMP(6)`, Oracle `SYS_EXTRACT_UTC(SYSTIMESTAMP)`, SQLite epoch milidetik
  (`CAST(strftime('%s', 'now') AS INTEGER) * 1000`).
- Seeder hanya untuk data. Perubahan skema tetap lewat `db/migration`. Data yang wajib ada agar aplikasi berjalan
  (mis. role default) sebaiknya masuk migration, bukan seeder.
- Biarkan `SEED_ENABLED=false` di staging/prod kecuali ada rencana seeding yang sudah disepakati.

## Menjalankan aplikasi

Semua berjalan di satu terminal VS Code. Compile berkelanjutan berjalan di background, sehingga devtools me-restart
aplikasi setiap kali file disimpan, dan `bootRun` berjalan di foreground.

```powershell
.\runLocal.bat            # atau: .\run.ps1 local
.\runStaging.bat          # profile staging, memakai env/staging.env
.\runProd.bat             # profile prod, memakai env/prod.env
.\run.ps1 local -NoWatch  # bootRun saja, tanpa compile berkelanjutan
```

`Ctrl+C` menghentikan aplikasi sekaligus compiler di background.

Untuk memuat env ke terminal yang sedang dibuka saja (misalnya sebelum menjalankan perintah Gradle lain), jalankan
script secara dot-source:

```powershell
. .\run.ps1 local -EnvOnly
```

## Test

```powershell
.\gradlew test
```

Test tidak membutuhkan `env/*.env`: secret dan database (file SQLite sementara) disediakan oleh
`IntegrationTestBase`.

## Null safety

Setiap package diberi `@NullMarked` (JSpecify) di `package-info.java`, dan NullAway memeriksanya saat compile.
Potensi null dereference menggagalkan build. Aturan lengkap ada di `AGENTS.md` bagian "Null safety". Di VS Code,
analisis null memakai anotasi yang sama (lihat `.vscode/settings.json` dan `.vscode/jdt.prefs`).
