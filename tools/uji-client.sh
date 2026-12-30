#!/usr/bin/env bash
# Menjalankan server dan client sungguhan di layar virtual, mencoba fitur, lalu mengambil screenshot.
set -u
mkdir -p run/client/config shots

echo "eula=true" > run/eula.txt
cat > run/server.properties <<'EOF'
online-mode=false
level-type=minecraft\:flat
generate-structures=false
spawn-protection=0
view-distance=4
difficulty=peaceful
EOF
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

gradle runServer > server.log 2>&1 &
tunggu server.log 'Done (' 600 || exit 1
JALANDAO_SERVER=localhost:25565 gradle runClient > client.log 2>&1 &
tunggu server.log 'Dev joined the game' 600 || { tail -80 client.log; exit 1; }
sleep 40

jendela=$(xdotool search --name 'Minecraft' | head -1)
xdotool windowmove "$jendela" 0 0 windowsize "$jendela" 1280 720 windowfocus "$jendela" mousemove 640 360
sleep 5
foto() { import -window root "shots/$1.png"; }
tombol() { xdotool keydown "$1"; sleep 0.4; xdotool keyup "$1"; sleep "${2:-2}"; }
perintah() { tombol t 2; xdotool type --delay 120 "$1"; sleep 1; tombol Return 3; }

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

# bangun tiap struktur di dunia datar (permukaan rumput di y=-61) lalu foto dari udara
perintah '/gamemode spectator'
perintah '/place template jalandao:paviliun 100 -61 0'
perintah '/place template jalandao:altar_urat 140 -61 0'
perintah '/place template jalandao:makam_kuno 180 -69 0'
perintah '/place template jalandao:sekte 220 -61 0'
tombol F1 1
lihat() { tombol F1 1; perintah "$1"; tombol F1 6; foto "$2"; }
lihat '/tp @s 105 -52 -9 0 28' 12-paviliun
lihat '/tp @s 146 -50 -10 0 32' 13-altar
lihat '/tp @s 186 -53 -12 0 24' 14-makam
lihat '/tp @s 236 -38 -24 0 30' 15-sekte
lihat '/tp @s 236 -52 8 0 18' 16-sekte-aula
tombol F1 1

# makam: lihat ruang bawah tanahnya
lihat '/tp @s 186 -66 10 0 10' 17-makam-dalam

# bersila di altar: harus muncul bonus aura
perintah '/gamemode survival'
perintah '/tp @s 146.5 -59.8 4.5 0 10'
sleep 3
tombol m 8
foto 18-bersila-di-altar
tombol m 3

# pastikan struktur jigsaw-nya sendiri sah
perintah '/place structure jalandao:paviliun 100 -60 80'
perintah '/place structure jalandao:sekte 220 -60 80'

gagal=0
pgrep -f 'forgeclientuserdev' > /dev/null || { echo 'Client mati saat diuji'; gagal=1; }
grep -E 'Mixin apply failed|InvalidInjectionException|MixinApplyError|Reported exception|#@!@#' client.log && gagal=1
grep -E 'at com\.mrlowpr' client.log server.log && gagal=1
grep -E 'Dev lost connection' server.log && gagal=1
exit $gagal
