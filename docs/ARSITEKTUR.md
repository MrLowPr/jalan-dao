# Arsitektur Dao Harmony

Target: Minecraft 1.20.1, Forge 47.4.0 (bukan Fabric/NeoForge), Java 17, official mappings.
Paket dasar: `com.mrlowpr.jalandao`.

| Modul | Paket | Isi |
|---|---|---|
| worldgen | `path` (SpawnSites), `data/jalandao/worldgen`, `tools/buat_struktur.py` | struktur dan tempat lahir |
| cultivation | `cultivation`, `path` | ranah, teknik, jalan, sekte |
| NPC | `npc` | entitas, dialog, misi, dagang |
| combat | `combat/duel`, `boss` | arena, aturan duel, bos |
| UI | `client`, `client/ui`, `guide` | layar, HUD, menu, panduan |
| persistence | `persistence`, `CultivationData`, `SiteData` | SavedData, data pemain, pembersihan peta statis |
| protection | `protection` | larangan mengubah area penting |

## Aturan
- Server authoritative: progression, duel, hadiah, hukuman, dan proteksi diputuskan di server.
  Client hanya mengirim permintaan (id entitas, aksi) yang divalidasi ulang.
- Kode client hanya di `client` dan `mixin`; kode bersama mencapainya lewat `DistExecutor` ke `ClientHooks`.
- Peta statis server dikosongkan di `persistence/Lifecycle` (`ServerStoppedEvent`); state client di
  `ClientHooks.clear` (`LoggingOut`).

## Alur duel
dialog -> `DuelManager.offer` (aturan dikirim) -> `DuelAcceptPacket` -> NPC asli dicadangkan di `DuelData`,
pemain dan lawan di dimensi `jalandao:arena` -> hasil -> pulang, NPC dipulihkan.
Keluar game = kalah; posisi asal tersimpan di data pemain. Server berhenti = batal tanpa hukuman.

## Build dan uji
Build lewat GitHub Actions (`.github/workflows/build.yml`): `gradle build`, `gradle runGameTestServer`,
`tools/uji_dunia.py`, lalu `tools/uji-client.sh` di layar virtual. Lokal: Java 17 + Gradle 8.8, perintah yang sama.
