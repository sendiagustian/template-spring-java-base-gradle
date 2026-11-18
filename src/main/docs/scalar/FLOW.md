# scalar — FLOW

Endpoint pendukung dokumentasi API. Kode: `domain/scalar/`, konfigurasi di `properties/scalar.yaml`,
`ScalarConfig`, `OpenApiGroupConfig`, `OpenApiSchemaConfig`, `OpenApiSortConfig`. Semuanya public.

## GET /api/docs

Scalar UI (disediakan springdoc). Mati jika `SCALAR_ENABLED=false`. Di profile `prod`, developer tools dan tombol
test request disembunyikan.

## GET /v3/api-docs, /v3/api-docs/{group}

Spec OpenAPI lengkap, atau per grup: `v1` (`/api/v1/**`, dengan lock Authorization) dan `system`.

## GET /v3/api-docs/

`ApiDocsRedirectController`: redirect 301 ke `/v3/api-docs` (Scalar kadang meminta dengan garis miring di akhir).

## GET /favicon.svg, /favicon.ico

`FaviconService` membaca `assets/favicon.svg` dari classpath; `/favicon.ico` redirect 301 ke `/favicon.svg`.
Cache 1 hari.
