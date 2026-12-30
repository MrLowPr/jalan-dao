# Jalan Dao: mod kultivasi (Minecraft 1.20.1, Forge 47)

## Pasang
1. Pasang Forge 47 untuk Minecraft 1.20.1.
2. Ambil `.jar` dari halaman **Releases**, taruh di folder `mods` (client dan server).

## Kontrol (bisa diubah di Options > Controls)
| Tombol | Fungsi |
|---|---|
| M | Duduk bersila dan berkultivasi (tekan lagi untuk bangkit) |
| K | Terobosan |
| R | Gunakan teknik |
| Z | Ganti teknik |
| G | Panel dan panduan |

## Peluang terobosan
Selama bersila, persentase keberhasilan terobosan naik: pelan selagi bar kultivasi belum penuh, empat kali lebih cepat
setelah penuh, maksimal tambahan 50%. Matras mempercepatnya. Gagal menerobos menghilangkan separuh tambahan itu.

## Ranah
Manusia Fana, Pengumpulan Qi (9 lapis), Pembangunan Fondasi, Inti Emas, Jiwa Baru Lahir, Transformasi Dewa.
Tribulasi petir muncul saat menembus Inti Emas (3 sambaran), Jiwa Baru Lahir (6), dan Transformasi Dewa (9).

## Struktur
Muncul di chunk yang baru dibuat di Overworld.

| Struktur | Isi | Cari dengan |
|---|---|---|
| Paviliun Meditasi | matras, peti kecil, rumput spirit | `/locate structure jalandao:paviliun` |
| Altar Urat Spirit | Inti Urat Spirit, 4 matras, peti | `/locate structure jalandao:altar_urat` |
| Makam Kultivator Kuno | bawah tanah, spawner skeleton dan zombie, harta terbaik | `/locate structure jalandao:makam_kuno` |
| Halaman Sekte | aula, sudut alkimia, kebun herba, peti pusaka | `/locate structure jalandao:sekte` |

Bersila dalam 5 blok dari **Inti Urat Spirit** melipatgandakan kultivasi (bisa digabung dengan matras).

## Resep
| Hasil | Bahan |
|---|---|
| 2 Pil Pengumpul Qi | 2 Rumput Spirit + 1 Batu Spirit |
| Pil Pembangun Fondasi | 4 Rumput Spirit + 2 Batu Spirit + 1 Inti Binatang + 1 emas batangan |
| Pil Inti Emas | 3 Inti Binatang + Pil Fondasi + blaze powder + diamond |
| Pil Pembersih Sumsum | 4 Rumput Spirit + 2 Inti Binatang + golden apple |
| Pedang Terbang | Batu Spirit di atas, kiri, kanan pedang besi; Inti Binatang di bawah |
| Matras Meditasi | baris atas: wol, Batu Spirit, wol; baris bawah: 3 gandum |
| Gulungan Dao | 2 kertas + 1 kantung tinta |

## Perintah
`/kultivasi info`. Untuk operator (uji coba): `/kultivasi isi`, `/kultivasi akar`, `/kultivasi ranah <nama> [lapis]`.

## Build
GitHub Actions membangun jar di setiap push, menjalankan GameTest di server, lalu menerbitkannya ke Releases.

Kredit dan lisensi pihak ketiga: `THIRD_PARTY.md`.
