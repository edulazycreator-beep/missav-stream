# MissAV Stream — catatan proyek

Aplikasi streaming MissAV (Kotlin + Compose + M3). Repo: edulazycreator-beep/missav-stream, package `com.munawar.missavstream`.

## Struktur
- `data/MissavClient.kt` — ambil HTML via WebView headless (cookie `cf_clearance`), parse Jsoup, `extractStream()` + `unpack()` untuk URL m3u8 tersamar eval-packer.
- `data/Models.kt`, `FavoritesStore.kt`, `Prefs.kt` — model, favorit (SharedPreferences), base URL.
- `ui/MainViewModel.kt` — state Loading/Error/Ready.
- `ui/HomeScreen.kt` (tab: /en/new, /en/release, /en/uncensored-leak, /en/english-subtitle), `SearchScreen`, `GenresScreen`, `DetailScreen`, `PlayerScreen`, `FavoritesScreen`.
- `PlayerScreen.kt` — ExoPlayer + `OkHttpDataSource` dengan header Referer/Origin/UA.

## Build
- VPS: `gradle assembleDebug --console=plain` (repo tanpa gradlew).
- GitHub Actions: workflow scaffold, artifact app-debug.

## Keputusan
- Cloudflare memblokir HTTP biasa (403) → HTML diambil lewat WebView, media lewat OkHttp (TLS fingerprint browser).
- Host media wajib `c.surrit.com` + `Referer: https://missav.ws/`.
- Domain MissAV sering pindah → base URL bisa diubah di Pengaturan.

## Pelajaran
- Halaman detail 403 → butuh sesi WebView + cookie, bukan HTTP biasa.
- `surrit.com` 403 `UserDisable` → pakai `c.surrit.com` + Referer missav.ws.
- URL stream tak terdeteksi regex → halaman memakai eval-packer → unpack per blok, ambil `playlist.m3u8`.
- `curl`/`HttpURLConnection` 403 tapi OkHttp 200 → beda TLS fingerprint; jangan pakai DefaultHttpDataSource.
- `gradlew` tidak ada di repo → pakai `gradle` global.
- `runner__write_files` menulis ke `/work`, bukan `/work/<repo>` → salin dengan `cp` bila perlu.
- `matchParentSize` adalah anggota `BoxScope`, bukan top-level → jangan import `androidx.compose.foundation.layout.matchParentSize` → hapus import, pakai langsung di dalam `Box`.
- `shapes.small` kini `CircleShape` → komponen yang butuh sudut kecil harus pakai `RoundedCornerShape(10.dp)` eksplisit.
- Baris home butuh banyak request → WebView dipakai bergantian, muat berurutan satu permintaan per baris (jangan paralel, WebView tunggal).
- APK rilis otomatis ke release `apk-latest` (aset `missav-stream-redesign.apk`) tiap push ke main; link https tanpa login.
