# system — FLOW

Endpoint infrastruktur. Kode: `domain/system/`. Semuanya public (didaftarkan di `ExcludeEndpointConst.SYSTEM_ENDPOINTS`)
dan tampil di grup Scalar `system`.

## GET /api/service-check

- Auth: tidak ada. Rate limit: tidak ada (tidak menyentuh database).
- Response 200: `WebResponse` `{success: true, message: "Service is up and running"}`.

## GET /api/database-check

- Auth: tidak ada. Rate limit: 30 / 60 detik per IP (public dan menyentuh database).
- Langkah: `HealthCheckController.databaseCheck` → `HealthCheckService.isDatabaseUp` →
  `HealthCheckRepository.isConnectionValid` (mengambil koneksi dari pool, `isValid` dengan timeout 2 detik).
- Response 200 jika koneksi valid, 503 `service_unavailable` jika tidak.

## GET /api/csrf-token

- Auth: tidak ada. Rate limit: 60 / 60 detik per IP.
- Langkah: `CsrfTokenController.csrfToken` menerima `CsrfToken` dari Spring Security (tanpa service); response
  sekaligus memasang cookie `XSRF-TOKEN`.
- Response 200: `DataResponse<CsrfTokenResponse>` `{header_name: "X-XSRF-TOKEN", token}`.
- Dipakai client tanpa dukungan cookie (mobile, script). Browser cukup membaca cookie `XSRF-TOKEN`.
