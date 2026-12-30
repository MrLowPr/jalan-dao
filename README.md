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

## Bos
| Bos | Tempat | Ranah | Jurus | Pusaka |
|---|---|---|---|---|
| Harimau Giok Penjaga | Altar Urat Spirit | Pengumpulan Qi | Terkaman, Auman, Duri Giok | Cakar Giok |
| Arwah Kultivator Kuno | Makam Kuno | Pembangunan Fondasi | Tebasan, Langkah Bayangan, Pelayan Makam, Hujan Pedang | Pedang Arwah Kuno |
| Penatua Iblis Darah | Halaman Sekte | Inti Emas | Telapak Darah, Hentakan, Penyerapan Darah, Petir Iblis | Mutiara Darah |

- **Memanggil:** klik kanan segel di struktur dua kali, atau pakai jimat pemanggil (bisa dibuat) di mana saja. Segel pulih setelah satu hari game. Tidak bisa di Peaceful.
- **Tiga fase:** jurus baru terbuka saat nyawa bos tinggal 2/3 dan 1/3.
- **Peringatan:** lingkaran atau garis merah menandai tempat jurus akan jatuh.
- **Tekanan ranah:** kalau ranahmu di bawah ranah bos, damage-mu berkurang. Satu pukulan paling banyak 15% nyawa bos.
- **Hadiah:** jarahan, kultivasi, tambahan peluang terobosan. Kemenangan pertama memberi **Tanda Dao** permanen (+5% peluang, +2 hati).
- Ditinggalkan lebih dari 30 detik, bos menghilang dan segelnya terbuka lagi.
- Perintah uji (cheats): `/kultivasi bos jade_tiger`, `tomb_remnant`, atau `blood_elder`.

Di dunia lama, struktur yang sudah terbentuk tidak punya segel. Jelajahi chunk baru atau pakai jimat.

## NPC (20 jenis)
Klik kanan untuk bicara. Kultivator pengelana muncul di sekitar pemain di Overworld, dan sebagian menghuni struktur.

| Ranah | NPC | Peran |
|---|---|---|
| Manusia Fana | Petani Desa | dagang, misi antar gandum |
| | Pemburu Gunung | misi berburu |
| Pengumpulan Qi | Murid Luar Sekte, Murid Dalam Sekte | duel |
| | Pemetik Herba | dagang |
| | Kultivator Pengembara | misi, duel |
| | Bandit Kultivator | musuh |
| Pembangunan Fondasi | Tabib Pil | dagang pil, misi, berobat |
| | Pedagang Keliling | dagang |
| | Pendekar Pedang | duel |
| | Kultivator Iblis | musuh |
| | Penjaga Gerbang Sekte | duel, misi berburu |
| Inti Emas | Tetua Sekte | mengajar, duel |
| | Pandai Artefak | menjual pedang terbang dan jimat |
| | Peri Teratai | berobat |
| | Pembunuh Bayangan | musuh |
| Jiwa Baru Lahir | Ketua Sekte | tiga misi mengalahkan bos, duel |
| | Pertapa Gunung | mengajar |
| | Raja Iblis Muda | musuh |
| Transformasi Dewa | Leluhur Abadi | wejangan sekali seumur hidup, duel |

- **Duel** berhenti saat nyawa salah satu pihak tinggal 30%, tidak ada yang mati. Hadiah sekali sehari per jenis NPC.
- **Musuh** hanya muncul bila ranahnya paling tinggi satu tingkat di atasmu, dan tidak muncul di Peaceful.
- Batu Spirit adalah mata uang.
- Perintah (cheats): `/kultivasi npc semua` memajang ke-20 NPC (diam), `/kultivasi npc <id>` memanggil satu.

## Resep
| Hasil | Bahan |
|---|---|
| Jimat Harimau | kertas + 2 Batu Spirit + 2 Inti Binatang |
| Jimat Arwah | kertas + 4 Batu Spirit + 2 Inti Binatang + 2 tulang |
| Jimat Iblis | kertas + 4 Inti Binatang + 4 blok redstone |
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
