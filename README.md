# Dao Harmony: mod kultivasi xianxia (Minecraft 1.20.1, Forge 47, Java 17)

Dulu bernama Jalan Dao. `modid` tetap `jalandao` supaya dunia lama tetap terbaca. Pembagian modul: `docs/ARSITEKTUR.md`.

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
| G | Panel kultivasi |
| H | Panduan (atau `/panduan`) |

## Peluang terobosan
Selama bersila, persentase keberhasilan terobosan naik: pelan selagi bar kultivasi belum penuh, empat kali lebih cepat
setelah penuh, maksimal tambahan 50%. Matras mempercepatnya. Gagal menerobos menghilangkan separuh tambahan itu.

## Awal permainan
Saat pertama masuk dunia kamu membuat karakter: nama lengkap dan panggilan, jalan, sekte (atau tanpa sekte), lalu
tempat lahir. Layar bisa ditunda dan dibuka lagi dengan G.

| Jalan | Napas | Kitab | Sekte |
|---|---|---|---|
| Lurus | Awan Ungu (siang, langit terbuka) | Kebenaran Langit (terobosan +10%) | Pedang Awan Langit, Puncak Giok |
| Iblis | Darah Malam (malam) | Sutra Iblis Darah (membunuh x2, terobosan -10%) | Darah Bulan, Tulang Hitam |
| Liar | Kura-kura Terbalik (acak, bawah tanah) | Seratus Sungai (pil +50%) | Seribu Racun, Bayangan Bebas |
| Buddha | Teratai Hening (tanpa monster) | Hati Vajra (luka -15%, tribulasi -40%) | Vajra Emas, Teratai Putih |

Tiap jalan punya lima teknik sendiri (jurus, gerak, seni raga), ditambah jurus elemen dari akar spiritual.

**Anggota sekte** mendapat bonus meditasi, jatah pil harian, dan pangkat, dengan kewajiban satu tugas per hari
(tiga hari lalai, hak dibekukan). **Tanpa sekte** tidak mendapat dan tidak dibebani apa pun.

**Tempat lahir** (dunia normal): Lembah Bambu, Bukit Persik, Puncak Salju, Gurun Pasir Emas, Rawa Kabut, Dataran Damai.
Tiap tempat punya perkemahan, peti bekal, harta tersembunyi, anugerah rahasia, serta struktur penting dan kultivator
acak di sekitarnya.

## Muncul di balai kota
Di dunia normal, pemain baru muncul (dan respawn) di dalam balai kota ibu kota Yuan. Perkemahan tempat lahir beserta peti hartanya tetap dibuat; koordinatnya muncul di chat.

## Tanaman obat
Enam tanaman obat bermodel 3D tumbuh di pegunungan (Y 90 ke atas): Lingzhi Merah, Ginseng Seribu Tahun, Anggrek Giok, Rumput Api, Teratai Salju, dan Buah Darah Naga. Bisa dijual ke Tabib atau diracik jadi pil.

## Kompetisi sekte
Sekte besar menggelarnya secara acak: panen obat, berburu, memancing, atau lomba ringan tubuh. Hadiah juara: Biasa, Bagus, Langka, atau Fantastis. `/kultivasi kompetisi` untuk status; operator: `/kultivasi kompetisi mulai <jenis>` dan `selesai`.

## Duel arena
Tantang kultivator lewat dialog. Aturan, hadiah, dan hukuman ditampilkan sebelum kamu menyetujui, lalu kamu dan lawan
dipindah ke arena dengan wasit dan penonton. `/duel menyerah` untuk mundur, `/duel tonton <nama>` untuk menonton,
`/duel keluar` untuk kembali.

## Proteksi
Struktur, perkemahan, dan arena tidak bisa diubah pemain. OP dalam mode creative dikecualikan.
`/gamerule jalandaoProteksi false` mematikan proteksi struktur. Perkemahan yang dibuat sebelum v0.8.0 tidak terlindungi.

## Mengubah isi panduan
Datapack: `data/jalandao/panduan/*.json` (`urutan`, `judul`, `isi` per bahasa), lalu `/reload`.

## Dunia
- Pulau melayang (`/locate structure jalandao:pulau_sekte`, `pulau_roh`, `pulau_kecil`), dicapai dengan pedang terbang.
- Kultivator Fondasi ke atas bisa terbang: berpatroli, mengejar lawan di udara, dan turun bila didekati.
- Desa, kuil, pos penjarah, puri, dan pedagang keliling bawaan tidak lagi muncul di chunk baru.
- Musik, efek suara, menu, tombol, sebagian blok, barang, dan mob bawaan diganti versi orisinal yang dibuat lewat kode
  (`tools/buat_audio.py`, `tools/buat_vanila.py`, `tools/buat_ui.py`).

## Batas
Vanilla tidak bisa dihapus total dari Forge. Layar merah Mojang saat game dibuka, layar simpan singkat tertentu,
serta sebagian besar blok, item, mob, dan efek suara bawaan (langkah, hewan, cuaca) masih ada. Musik Nether dan End tidak diganti. Dimensi arena membuat game tunggal bisa
menampilkan peringatan "pengaturan eksperimental" sekali.

## Ranah
Dimulai sebagai Manusia Fana, lalu 14 ranah:

- **Bumi:** Pengembunan Qi, Pembangunan Fondasi, Pembentukan Inti, Jiwa Baru, Pemutusan Jiwa
- **Langit:** Kaisar, Suci, Penguasa, Tertinggi, Langit dan Bumi
- **Surga:** Yin dan Yang, Kesatuan, Langit Ilahi, Dao Langit

Penjelasan dan kemampuan tiap ranah ada di Kitab Ranah (G, lalu **Ranah**). Tribulasi petir muncul mulai terobosan
menuju Inti Emas; keluar dari Pemutusan Jiwa disertai Iblis Hati.

## Struktur
Muncul di chunk yang baru dibuat di Overworld.

| Struktur | Isi | Cari dengan |
|---|---|---|
| Paviliun Meditasi | matras, peti kecil, rumput spirit | `/locate structure jalandao:paviliun` |
| Altar Urat Spirit | Inti Urat Spirit, 4 matras, peti | `/locate structure jalandao:altar_urat` |
| Makam Kultivator Kuno | bawah tanah, spawner skeleton dan zombie, harta terbaik | `/locate structure jalandao:makam_kuno` |
| Halaman Sekte | aula, sudut alkimia, kebun herba, peti pusaka | `/locate structure jalandao:sekte` |

Bersila dalam 5 blok dari **Inti Urat Spirit** melipatgandakan kultivasi (bisa digabung dengan matras).

## Blok bangunan
Semua struktur dan perkemahan dibangun dari blok khusus Jalan Dao (bata, genteng, pilar, lentera, rak gulungan,
Peti Dao, dan lain-lain). Blok ini tidak punya resep dan tidak menjatuhkan apa pun saat dihancurkan; isi Peti Dao
tetap jatuh. Dunia lama: struktur yang sudah terbentuk tetap seperti semula, yang baru memakai blok khusus.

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

## Wilayah

Central Plains (tengah, ±6000 blok dari 0,0), Northern Tundra, Southern Wilds, Eastern Shores, dan Western Desert.
Bentuk tanah tetap bawaan; yang berbeda biomanya. Struktur tidak menggantung di atas air: di pesisir diberi fondasi
sampai dasar, dan pulau melayang hanya dibuat di atas daratan. Berlaku untuk chunk yang baru dibuat.

## Kekaisaran, kerajaan, dan jalan

Great Yuan Empire (benua Shenzhou, Qinglong, Chiyan, Xuanbing, Jinsha) di tengah; Great Tang Empire (Fenglan, Leize,
Houtu) di utara. Di dalamnya sepuluh kerajaan: yang agung berpusat di kota prefektur, yang kecil di kota distrik,
masing-masing dengan dua desa.

| Permukiman | Ukuran (blok) |
|---|---|
| Desa | 96×96 |
| Kota distrik | 192×192 |
| Kota prefektur | 320×320 |
| Ibu kota | 640×640 |

Tiap permukiman punya tembok atau pagar dengan empat gerbang, jalan utama, balai pusat beruang-ruang, rumah berkamar,
toko, penginapan dua lantai, dan taman. Jalan batu berlampu menghubungkan desa, kota, ibu kota, dan sekte, dengan
jembatan bertiang di atas air. `/kultivasi peta` menampilkan letaknya. Butuh dunia baru.

## Monster

Mob hostile bawaan Minecraft tidak lagi muncul (kecuali Naga Ender dan Wither). Penggantinya 17 monster:

| Tingkat | Monster | Kemunculan |
|---|---|---|
| Biasa | Fenglan, Heiti Hu, Duwu Mang, Xiangya Zhu | alami di tempat gelap, Overworld dan Nether |
| Penguasa wilayah | Jialong, Zilei Diao, Jiuwei Yaohu, Jinsha Xie, Xuanbing Xiong | langka, menurut bioma/wilayah, mulai ranah Qi |
| Legenda | Zhenlong, Fenghuang, Qilin (netral), Xuanwu | sangat langka, mulai ranah Nascent |
| Monster purba | Taotie, Qiongqi, Taowu, Hundun | sangat langka, malam hari, mulai ranah Nascent |

Operator bisa memanggilnya dengan `/kultivasi monster <id>`. Hasil buruan menggantikan bahan dari mob lama
(tulang, benang, bubuk mesiu, mutiara ender, batang blaze, dan lainnya).

## Sekte

Tiap sekte punya denah dan bentuk sendiri dengan bangunan berruang (14 sekte utama; 14 lainnya memakai denah serupa
dengan bahan berbeda). Bila letaknya di laut atau gerbang selatannya menghadap air, sekte diputar sehingga gerbang
menghadap daratan terdekat, dan jalannya menjadi jembatan berpagar dengan tiang sampai dasar.

Tiap sekte (49×65) terdiri dari gerbang gunung, menara lonceng dan genderang, balai penjaga, pelataran utama, balai
alkimia, asrama, aula utama, paviliun kitab, kebun herba, dan kolam meditasi.

28 sekte: 10 di Central Plains (pelataran taman), 4 di utara, 7 di selatan, 3 di barat, 4 di timur. Dibangun saat
pemain pertama kali mendekat (±200 blok). `/kultivasi sekte` menampilkan nama dan letaknya.

## Gerobak, bandit, dan terobosan

Gerobak pasokan (makanan, pil, obat, hasil tani, ikan) berjalan ke sekte; 30% di antaranya dihadang bandit. Pemain
dihadang dengan peluang 30% tiap ±5 menit di alam liar sampai ranahnya melewati Radiant; bandit merampas maksimal 5 koin.
Peluang terobosan dasar 100% di awal, turun 2% tiap dua ranah sampai Radiant.

Sekte awal: Mount Hua, Wudang, Heavenly Demon, Tang, Misty Cloud. Sekte lain tampil setelah didatangi.

## NPC (22 jenis)

NPC hidup memakai pohon perilaku: berjalan, bersila, terbang dengan pedang, berbelanja, mendatangi papan quest, mengobrol,
bertarung dengan NPC lawan, dan kabur saat terluka parah. NPC penetap muncul lagi 2–4 hari gim setelah mati.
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
- Perintah (cheats): `/kultivasi npc semua` memajang ke-21 NPC (diam), `/kultivasi npc <id>` memanggil satu.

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
`/kultivasi info`. Untuk operator (uji coba): `/kultivasi isi`, `/kultivasi akar`, `/kultivasi ranah <nama> [lapis]`,
`/kultivasi jalan <nama>`, `/kultivasi asal <tempat>` (bangun perkemahan tanpa pindah).

## Build
GitHub Actions membangun jar di setiap push, menjalankan GameTest di server, lalu menerbitkannya ke Releases.

Kredit dan lisensi pihak ketiga: `THIRD_PARTY.md`.
