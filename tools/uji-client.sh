#!/usr/bin/env bash
# Menjalankan server dan client sungguhan di layar virtual, mencoba fitur, lalu mengambil screenshot.
set -u
mkdir -p run/client/config shots

echo "eula=true" > run/eula.txt
echo '[{"uuid":"380df991-f603-344c-a090-369bad2a924a","name":"Dev","level":4,"bypassesPlayerLimit":false}]' > run/ops.json
cat > run/client/options.txt <<'EOF'
onboardAccessibility:false
lang:id_id
skipMultiplayerWarning:true
joinedFirstServer:true
pauseOnLostFocus:false
tutorialStep:none
renderDistance:4
guiScale:2
soundCategory_master:0.0
EOF
echo 'earlyWindowControl = false' > run/client/config/fml.toml

tunggu() { # tunggu <file> <teks> <detik>
  for _ in $(seq 1 "$3"); do grep -q "$2" "$1" 2>/dev/null && return 0; sleep 1; done
  echo "Waktu habis menunggu: $2"; tail -60 "$1"; return 1
}

foto() { import -window root "shots/$1.png"; }
tombol() { xdotool keydown "$1"; sleep 0.4; xdotool keyup "$1"; sleep "${2:-2}"; }
perintah() { tombol t 2; xdotool type --delay 120 "$1"; sleep 1; tombol Return 3; }
# klik pada koordinat piksel layar 1280x720
klik() { xdotool mousemove "$1" "$2" click 1; sleep "${3:-2}"; }

# mulai <tipe dunia> <nama dunia> <log server> <log client>
mulai() {
  cat > run/server.properties <<EOF
online-mode=false
level-type=minecraft\\:$1
level-name=$2
level-seed=20261230
spawn-protection=0
view-distance=6
difficulty=peaceful
max-tick-time=-1
EOF
  [ "$1" = flat ] && echo 'generate-structures=false' >> run/server.properties
  gradle runServer > "$3" 2>&1 &
  server_pid=$!
  tunggu "$3" 'Done (' 600 || exit 1
  JALANDAO_SERVER=localhost:25565 gradle runClient > "$4" 2>&1 &
  client_pid=$!
  tunggu "$3" 'Dev joined the game' 600 || { tail -80 "$4"; exit 1; }
  sleep 45
  jendela=$(xdotool search --name 'Minecraft' | head -1)
  xdotool windowmove "$jendela" 0 0 windowsize "$jendela" 1280 720 windowfocus "$jendela" mousemove 640 360
  sleep 5
}

# karakter <nama> <panggilan> <jalan ke-> <sekte ke-> <x tempat> <y tempat> <awalan foto> <jeda>
karakter() {
  klik 640 266 1; xdotool type --delay 120 "$1"; sleep 1
  klik 640 346 1; xdotool type --delay 120 "$2"; sleep 1
  foto "$7-1-nama"; klik 844 562
  klik 426 $((208 + 48 * $3)); foto "$7-2-jalan"; klik 844 562
  klik 476 $((208 + 48 * $4)); foto "$7-3-sekte"; klik 844 562
  klik "$5" "$6"; foto "$7-4-tempat"; klik 844 562 "$8"
  # panduan terbuka sendiri untuk pemain baru
  foto "$7-5-panduan"; tombol Escape 2
}

# ========== dunia normal: pembuatan karakter dan tempat lahir ==========
mulai normal asal server-asal.log client-asal.log
foto a0-layar-pertama
# Jalan Buddha, Misty Cloud Sect (satu-satunya sekte awal Buddha, urutan 1), Bukit Persik
karakter 'Li Wei Han' 'Wei' 3 1 794 208 a 60
foto a5-tiba
perintah '/time set noon'
perintah '/gamerule doDaylightCycle false'
tombol F5 2; tombol F1 2; foto a6-tiba-pemain; tombol F1 1; tombol F5 2; tombol F5 2
perintah '/gamemode spectator'
perintah '/tp @s ~ ~14 ~-18 0 35'
sleep 12; tombol F1 6; foto a7-perkemahan; tombol F1 1
perintah '/tp @s ~ ~40 ~-30 0 40'
sleep 20; tombol F1 6; foto a8-sekitar; tombol F1 1
perintah '/tp @s ~ ~-54 ~48 0 0'
perintah '/gamemode survival'
sleep 5
tombol m 8; foto a9-anugerah; tombol m 3
tombol g 4; foto a10-panel
klik 766 570 3; foto a11-sekte
klik 640 510 3; klik 832 510 2
klik 640 570 3; foto a12-kitab-ranah
tombol Escape 2
perintah '/kultivasi ranah core 1'
tombol z 1; tombol z 1; foto a13-teknik
tombol r 1; foto a14-jurus
perintah '/kultivasi info'
perintah '/execute if entity @e[type=jalandao:cultivator] run say NPC-tempat-lahir'
foto a15-info
perintah '/stop'
sleep 5
kill "$client_pid" 2>/dev/null; pkill -f 'forgeclientuserdev'
wait "$server_pid"
sleep 10

# ========== dunia datar: semua fitur ==========
mulai flat world server.log client.log
foto 00-buat-karakter
# Jalan Lurus, tanpa sekte, Dataran Damai (di dunia datar perkemahan dibuat di tempat)
karakter 'Zhang San' 'Dev' 0 0 794 304 b 15
perintah '/tp @s 0 -60 -40 0 0'
perintah '/clear'
perintah '/kill @e[type=!player]'
perintah '/time set noon'
perintah '/kultivasi ranah qi 3'
foto 01-masuk
tombol m 8
foto 02-bersila-depan
tombol F5 4
tombol F5 6
foto 03-bersila-belakang
tombol m 4
tombol g 4
foto 04-panel
tombol Escape 2
perintah '/clear'
perintah '/give @s jalandao:flying_sword'
perintah '/kultivasi ranah foundation 2'
xdotool mousedown 3; sleep 0.6; xdotool mouseup 3; sleep 2
xdotool keydown space; sleep 2; xdotool keyup space; sleep 2
foto 05-terbang
tombol F5 6
foto 06-terbang-belakang
tombol F5 6
foto 07-terbang-depan
tombol F5 2                       # kembali ke orang pertama
xdotool mousedown 3; sleep 0.6; xdotool mouseup 3; sleep 6   # turun dari pedang
perintah '/clear'
tombol r 1
foto 08-teknik
# naik ke Inti Emas; terobosan bisa gagal, jadi dicoba beberapa kali
perintah '/kultivasi ranah foundation 3'
for _ in 1 2 3 4 5 6; do
  perintah '/kultivasi isi'
  tombol k 2
done
foto 09-tribulasi
sleep 15
foto 10-setelah-tribulasi
perintah '/kultivasi info'
foto 11-info

# bangun tiap struktur di dunia datar (permukaan rumput di y=-61) lalu foto dari udara.
# Pemain harus dipindah dekat dulu: area yang belum dimuat tidak bisa diisi.
perintah '/gamemode spectator'
perintah '/gamerule doDaylightCycle false'
perintah '/time set noon'
perintah '/effect give @s minecraft:night_vision infinite 0 true'
lihat() { perintah "$1"; tombol F1 6; foto "$2"; tombol F1 1; }
taruh() { perintah "/tp @s $1 -40 $2"; sleep 8; perintah "/place template jalandao:$3 $1 -61 $2"; }

taruh 100 0 paviliun
lihat '/tp @s 105 -52 -9 0 28' 12-paviliun
taruh 140 0 altar_urat
lihat '/tp @s 146 -50 -10 0 32' 13-altar
# dunia datar terlalu dangkal untuk mengubur makam, jadi ditaruh di atas tanah
taruh 180 0 makam_kuno
lihat '/tp @s 196 -46 -10 35 24' 14-makam
lihat '/tp @s 186 -60 10.5 0 8' 15-makam-dalam
taruh 220 0 sekte
lihat '/tp @s 236 -38 -24 0 30' 16-sekte
lihat '/tp @s 236.5 -57 13 0 8' 17-sekte-aula

# bersila di altar (matras + urat spirit): harus muncul bonus aura
perintah '/tp @s 146.5 -59.8 4.5 0 10'
sleep 6
perintah '/gamemode survival'
sleep 3
tombol m 8
foto 18-bersila-di-altar
tombol m 3

# pastikan struktur jigsaw-nya sendiri sah
perintah '/gamemode spectator'
perintah '/tp @s 120 -30 80'
sleep 8
perintah '/place structure jalandao:paviliun 100 -60 80'
perintah '/place structure jalandao:altar_urat 130 -60 80'
foto 19-place-structure

# ---------- bos ----------
perintah '/gamemode creative'
perintah '/difficulty easy'
perintah '/gamerule doMobSpawning false'
perintah '/kill @e[type=!player]'
perintah '/kultivasi ranah core 3'
klik_kanan() { xdotool mousedown 3; sleep 0.3; xdotool mouseup 3; sleep "${1:-2}"; }
# segel(x z): berdiri dua blok di barat segel, menghadap timur ke bawah, klik dua kali
buka_segel() { perintah "/tp @s $1 -60 $2 -90 29"; sleep 6; klik_kanan 2; foto "$3-segel"; klik_kanan 5; }

buka_segel 144.5 3.5 20
perintah '/tp @s 141.5 -60 0.5 -59 8'
sleep 3; foto 21-harimau
perintah '/kill @e[type=jalandao:jade_tiger]'

buka_segel 184.5 12.5 22
perintah '/tp @s 184.5 -60 14.8 -135 5'
sleep 3; foto 23-arwah
perintah '/kill @e[type=jalandao:tomb_remnant]'

buka_segel 234.5 11.5 24
perintah '/tp @s 236.5 -59.8 5.5 0 -5'
sleep 3; foto 25-iblis
perintah '/kill @e[type=jalandao:blood_elder]'
perintah '/kill @e[type=item]'

# bertarung sungguhan di lapangan: pemain dibuat tahan agar jurus bisa difoto
perintah '/tp @s 60 -60 40 0 10'
sleep 6
perintah '/gamemode survival'
perintah '/effect give @s minecraft:resistance 900 4 true'
perintah '/clear'
for bos in jade_tiger:30 tomb_remnant:32 blood_elder:34; do
  nama=${bos%:*}; n=${bos#*:}
  perintah '/tp @s 60 -60 40 0 10'
  sleep 2
  perintah "/kultivasi bos $nama"
  foto "$n-$nama-serang-a"
  sleep 1; foto "$n-$nama-serang-b"
  sleep 2; foto "$n-$nama-serang-c"
  # turunkan ke fase 3 lalu selesaikan dengan damage milik pemain supaya hadiahnya keluar
  perintah "/data merge entity @e[type=jalandao:$nama,limit=1] {Health:40f}"
  sleep 4; foto "$((n+1))-$nama-fase3"
  sleep 3
  perintah "/damage @e[type=jalandao:$nama,limit=1] 1000 minecraft:player_attack by @s"
  sleep 2
  perintah "/damage @e[type=jalandao:$nama,limit=1] 1000 minecraft:player_attack by @s"
  sleep 3; foto "$((n+1))-$nama-hadiah"
  perintah '/kill @e[type=!player]'
done
tombol g 4
foto 36-panel-tanda
tombol Escape 2
perintah '/kultivasi info'
foto 37-info-tanda

# ---------- NPC ----------
perintah '/kill @e[type=!player]'
perintah '/gamemode creative'
perintah '/time set noon'
perintah '/tp @s 60 -60 200 0 12'
sleep 6
perintah '/clear'
perintah '/kultivasi npc semua'
sleep 5
tombol F1 2; foto 40-npc-semua; tombol F1 1
perintah '/tp @s 63.5 -60 203.5 0 8'
sleep 2; tombol F1 2; foto 41-npc-kiri; tombol F1 1
perintah '/tp @s 56.5 -60 203.5 0 8'
sleep 2; tombol F1 2; foto 42-npc-kanan; tombol F1 1

panggil() { perintah '/kill @e[type=!player]'; perintah '/tp @s 60 -60 200 0 10'; perintah "/kultivasi npc $1"; sleep 2; }
# tombol dialog ke-n (mulai 0) pada layar 1280x720 dengan guiScale 2
klik_tombol() { xdotool mousemove 800 $((394 + 44 * $1)) click 1; sleep 3; }
terima_duel() { klik 690 562 2; }

panggil pedagang
klik_kanan 3; foto 43-dialog-pedagang
klik_tombol 0; foto 44-dagang
tombol Escape 2

perintah '/gamemode survival'
perintah '/effect give @s minecraft:resistance 900 4 true'
panggil murid_luar
klik_kanan 3; foto 45-dialog-duel
klik_tombol 0; foto 46-aturan-duel
terima_duel; foto 46b-hitung-mundur
sleep 8; foto 46c-arena
perintah '/damage @e[type=jalandao:cultivator,tag=jalandao_lawan,limit=1] 1000 minecraft:player_attack by @s'
foto 47-duel-menang
sleep 8; foto 47b-pulang
perintah '/execute if dimension minecraft:overworld run say Dev-pulang-dari-arena'
perintah '/execute if entity @e[type=jalandao:cultivator,distance=..24] run say NPC-kembali'
# duel kedua: menyerah, harus kena hukuman
panggil murid_dalam
klik_kanan 3; klik_tombol 0; terima_duel
sleep 8
perintah '/duel menyerah'
foto 47c-menyerah
sleep 8

panggil pemburu
klik_kanan 3; foto 48-dialog-misi
klik_tombol 0; foto 49-misi-diterima
tombol Escape 2
for _ in 1 2 3 4 5; do
  perintah '/summon jalandao:fenglan 66 -60 200 {NoAI:1b}'
  perintah '/damage @e[type=jalandao:fenglan,limit=1] 1000 minecraft:player_attack by @s'
done
perintah '/tp @s 60 -60 200 0 10'
sleep 2
klik_kanan 3; foto 50-misi-siap
klik_tombol 0; foto 51-misi-selesai
tombol Escape 2

# kemunculan alami di sekitar pemain
perintah '/difficulty peaceful'
perintah '/kill @e[type=!player]'
perintah '/tp @s 60 -60 400 0 10'
perintah '/gamerule doMobSpawning true'
sleep 75
perintah '/execute if entity @e[type=jalandao:cultivator] run say NPC-alami-muncul'
perintah '/tp @s @e[type=jalandao:cultivator,limit=1,sort=nearest]'
sleep 2; foto 52-npc-alami
perintah '/gamerule doMobSpawning false'

# NPC ikut terbentuk bersama struktur
perintah '/kill @e[type=!player]'
perintah '/gamemode spectator'
perintah '/tp @s 220 -40 100'
sleep 8
perintah '/place template jalandao:sekte 220 -61 100'
perintah '/execute if entity @e[type=jalandao:cultivator] run say NPC-sekte-ada'
perintah '/tp @s 236 -52 92 0 30'
sleep 6; tombol F1 2; foto 53-sekte-berpenghuni; tombol F1 1

# ---------- ranah tingkat Langit dan Surga ----------
perintah '/gamemode survival'
perintah '/kultivasi ranah emperor 1'
sleep 3; tombol space 0.1; tombol space 0.1; xdotool keydown space; sleep 1; xdotool keyup space; sleep 2
foto 54-kaisar-terbang
perintah '/kultivasi ranah heavenly_dao 3'
sleep 3
tombol g 4; foto 55-panel-dao-langit
klik 640 570 3; foto 56-kitab-dao-langit
tombol Escape 2

# ---------- pulau melayang, NPC terbang, dan tampilan pengganti ----------
perintah '/kill @e[type=!player]'
perintah '/gamemode spectator'
perintah '/time set noon'
perintah '/tp @s 500 -40 500'
sleep 8
perintah '/place template jalandao:pulau_sekte 500 -30 520'
perintah '/place template jalandao:pulau_roh 550 -35 520'
perintah '/place template jalandao:pulau_kecil 480 -35 520'
perintah '/tp @s 520 -2 470 0 20'
sleep 12; tombol F1 6; foto 70-pulau; tombol F1 1
perintah '/tp @s 563 -14 508 0 30'
sleep 8; tombol F1 6; foto 71-pulau-roh; tombol F1 1
# NPC terbang
perintah '/kill @e[type=!player]'
perintah '/gamemode creative'
perintah '/tp @s 60 -60 600 0 -15'
sleep 6
perintah '/kultivasi npc pendekar'
perintah '/tag @e[type=jalandao:cultivator,limit=1] add jalandao_terbang'
sleep 5; foto 72-npc-terbang
sleep 2; foto 73-npc-terbang
# halaman sekte taman (Central Plains) dan paviliun segi delapan
perintah '/kill @e[type=!player]'
perintah '/tp @s 300 -30 300'
sleep 6
perintah '/place template jalandao:sekte_sejuk 276 -61 268'
sleep 10
perintah '/tp @s 300 -30 356 180 30'
sleep 8; tombol F1 2; foto 74-sekte-gerbang; tombol F1 1
perintah '/tp @s 300 -8 300 180 90'
sleep 6; tombol F1 2; foto 75-sekte-atas; tombol F1 1
perintah '/tp @s 300 -52 312 180 25'
sleep 6; tombol F1 2; foto 76-sekte-pelataran; tombol F1 1
perintah '/place template jalandao:paviliun 356 -61 300'
sleep 4
perintah '/tp @s 361 -54 320 180 15'
sleep 6; tombol F1 2; foto 77-paviliun; tombol F1 1
# mob bawaan dengan rupa dan nama baru, serta blok bawaan
perintah '/kill @e[type=!player]'
perintah '/difficulty easy'
perintah '/time set midnight'
perintah '/tp @s 60 -60 700 0 8'
sleep 5
# tiga foto berisi semua monster, berjajar dan diam
monster() { # monster <foto> <jarak> <id...>
  nama=$1; jarak=$2; shift 2
  perintah '/kill @e[type=!player]'
  x=$((60 - ($# - 1) * jarak / 2))
  for id in "$@"; do
    perintah "/summon jalandao:$id $x -60 $((706 + jarak)) {NoAI:1b,Rotation:[150f,0f],PersistenceRequired:1b}"
    x=$((x + jarak))
  done
  sleep 2; tombol F1 2; foto "$nama"; tombol F1 1
}
monster 74-monster-biasa 3 fenglan heiti_hu duwu_mang xiangya_zhu
monster 74b-monster-penguasa 5 jialong zilei_diao jiuwei_yaohu jinsha_xie xuanbing_xiong
monster 74c-monster-legenda 8 zhenlong fenghuang qilin xuanwu
monster 74d-monster-purba 6 taotie qiongqi taowu hundun
perintah '/kill @e[type=!player]'
perintah '/time set noon'
perintah '/kill @e[type=!player]'
x=55
for blok in dirt grass_block stone cobblestone sand gravel deepslate oak_log birch_log spruce_log oak_planks oak_leaves; do
  perintah "/setblock $x -60 705 minecraft:$blok"
  x=$((x+1))
done
perintah '/clear'
perintah '/give @s minecraft:iron_sword'
perintah '/give @s minecraft:bread'
perintah '/give @s minecraft:apple'
perintah '/give @s minecraft:diamond_sword'
foto 75-blok-dan-barang
perintah '/difficulty peaceful'

# ---------- menu utama dan layar memuat saat membuat dunia ----------
# putus koneksi sebelum titik ini berarti ada masalah; sesudahnya client memang sengaja dimatikan
putus=0
grep -E 'Dev lost connection' server.log && putus=1
kill "$client_pid" 2>/dev/null; pkill -f 'forgeclientuserdev'
sleep 10
rm -rf run/client/saves
JALANDAO_SERVER= gradle runClient > client-menu.log 2>&1 &
client_pid=$!
# di mesin uji tidak ada perangkat suara, jadi baris OpenAL juga dianggap siap
tunggu client-menu.log 'Sound engine started\|OpenAL' 600
sleep 30
jendela=$(xdotool search --name 'Minecraft' | head -1)
xdotool windowmove "$jendela" 0 0 windowsize "$jendela" 1280 720 windowfocus "$jendela" mousemove 640 360
sleep 5
foto 60-menu-utama
klik 640 296 5; foto 61-buat-dunia
klik 480 684 4; foto 61b-peringatan-eksperimental
# dunia dengan dimensi tambahan meminta konfirmasi sekali
klik 480 330 1; foto 62-memuat-a
sleep 2; foto 63-memuat-b
sleep 3; foto 64-memuat-c
sleep 60; foto 65-dunia-baru

gagal=0
grep -q 'Selamat datang, Li Wei Han' client-asal.log || { echo 'Karakter tidak dibuat di dunia normal'; gagal=1; }
grep -q 'anugerah tanah kelahiranmu' client-asal.log || { echo 'Anugerah tidak muncul'; gagal=1; }
grep -q 'NPC-tempat-lahir' server-asal.log || { echo 'Tidak ada NPC di tempat lahir'; gagal=1; }
grep -q 'Jatah sekte diterima' client-asal.log || { echo 'Jatah sekte tidak diterima'; gagal=1; }
grep -E 'Mixin apply failed|Reported exception|#@!@#|at com\.mrlowpr' client-asal.log server-asal.log && gagal=1
grep -q 'Selamat datang, Zhang San' client.log || { echo 'Karakter tidak dibuat di dunia datar'; gagal=1; }
grep -q 'kau bisa terbang' client.log || { echo 'Terbang bebas tidak aktif'; gagal=1; }
grep -q 'Kamu menang duel melawan' client.log || { echo 'Duel tidak selesai'; gagal=1; }
grep -q 'Misi selesai!' client.log || { echo 'Misi tidak selesai'; gagal=1; }
grep -q 'NPC-alami-muncul' server.log || { echo 'NPC tidak muncul alami'; gagal=1; }
grep -q 'NPC-sekte-ada' server.log || { echo 'Sekte tanpa NPC'; gagal=1; }
pgrep -f 'forgeclientuserdev' > /dev/null || { echo 'Client mati saat diuji'; gagal=1; }
grep -E 'Mixin apply failed|Reported exception|#@!@#|at com\.mrlowpr' client-menu.log && gagal=1
grep -q 'Hukuman:' client.log || { echo 'Hukuman duel tidak diterapkan'; gagal=1; }
grep -q 'Dev-pulang-dari-arena' server.log || { echo 'Pemain tidak dipulangkan dari arena'; gagal=1; }
grep -q 'NPC-kembali' server.log || { echo 'NPC lawan tidak dipulihkan'; gagal=1; }
grep -E 'Mixin apply failed|InvalidInjectionException|MixinApplyError|Reported exception|#@!@#' client.log && gagal=1
grep -E 'at com\.mrlowpr' client.log server.log && gagal=1
[ $putus = 0 ] || { echo 'Client terputus saat diuji'; gagal=1; }
# ketiga bos harus memberi hadiah, termasuk saat pukulan pertama pemain langsung mematikan
grep -q 'Tanda Dao: 3 / 3' client.log || { echo 'Hadiah bos tidak lengkap'; grep -E 'Tanda Dao' client.log; gagal=1; }
exit $gagal
