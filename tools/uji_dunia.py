#!/usr/bin/env python3
"""Menyalakan server dunia normal lalu memeriksa lewat RCON bahwa struktur dan bijih benar-benar muncul."""
import pathlib
import re
import socket
import struct
import subprocess
import sys
import time

run = pathlib.Path("run")
run.mkdir(exist_ok=True)
(run / "eula.txt").write_text("eula=true\n")
(run / "server.properties").write_text(
    "online-mode=false\nlevel-name=dunia-uji\nlevel-seed=20261230\nview-distance=4\n"
    "max-tick-time=-1\nenable-rcon=true\nrcon.password=uji\nrcon.port=25575\n")

log = open("dunia.log", "w")
server = subprocess.Popen(["gradle", "runServer"], stdout=log, stderr=subprocess.STDOUT)


def packet(sock, kind, body):
    data = struct.pack("<ii", 1, kind) + body.encode() + b"\0\0"
    sock.sendall(struct.pack("<i", len(data)) + data)
    size = struct.unpack("<i", read(sock, 4))[0]
    return read(sock, size)[8:-2].decode(errors="replace")


def read(sock, n):
    out = b""
    while len(out) < n:
        chunk = sock.recv(n - len(out))
        if not chunk:
            raise ConnectionError("RCON terputus")
        out += chunk
    return out


def fail(message):
    print("GAGAL:", message)
    print("\n".join(pathlib.Path("dunia.log").read_text(errors="replace").splitlines()[-60:]))
    server.kill()
    sys.exit(1)


for _ in range(600):
    if "RCON running on" in pathlib.Path("dunia.log").read_text(errors="replace"):
        break
    if server.poll() is not None:
        fail("server berhenti sebelum siap")
    time.sleep(1)
else:
    fail("server tidak siap dalam 10 menit")

rcon = socket.create_connection(("127.0.0.1", 25575), timeout=300)
packet(rcon, 3, "uji")


def cmd(text):
    answer = packet(rcon, 2, text)
    print("> " + text + "\n  " + answer)
    return answer


for name in ("paviliun", "altar_urat", "makam_kuno", "sekte", "pulau_sekte", "pulau_roh", "pulau_kecil"):
    if not re.search(r"\[-?\d+, ~, -?\d+\]", cmd("locate structure jalandao:" + name)):
        fail("struktur tidak ditemukan di dunia normal: " + name)

# desa bawaan sudah diganti: tidak boleh ditemukan lagi
if re.search(r"\[-?\d+, ~, -?\d+\]", cmd("locate structure minecraft:village_plains")):
    fail("desa bawaan masih dibuat")

# hitung bijih batu spirit di area 64x64 dengan menggantinya
cmd("forceload add 0 0 63 63")
time.sleep(20)
total = 0
for x in (0, 32):
    for z in (0, 32):
        for y1 in (-48, -16, 16):
            for ore, host in (("spirit_stone_ore", "stone"), ("deepslate_spirit_stone_ore", "deepslate")):
                out = cmd(f"fill {x} {y1} {z} {x + 31} {y1 + 31} {z + 31} minecraft:{host} replace jalandao:{ore}")
                found = re.search(r"filled (\d+)", out)
                total += int(found.group(1)) if found else 0
print("Total bijih batu spirit di 64x64:", total)
if total == 0:
    fail("bijih batu spirit tidak muncul")

# bangun keenam tempat lahir seperti yang dilakukan saat pemain memilihnya
def has(x, y, z, block):
    return "passed" in cmd(f"execute if block {x} {y} {z} {block}").lower()


for origin in ("bamboo", "peach", "snow", "desert", "swamp", "plains"):
    started = time.time()
    out = cmd("kultivasi asal " + origin)
    print(f"  ({time.time() - started:.0f} detik)")
    found = re.search(r"spawn (-?\d+) (-?\d+) (-?\d+) bioma=(\w+) npc=(\d+) struktur=(.*)", out)
    if not found:
        fail("tempat lahir tidak terbentuk: " + origin)
    x, y, z = (int(found.group(i)) for i in (1, 2, 3))
    if found.group(4) != "true":
        fail("bioma tempat lahir tidak ditemukan: " + origin)
    cmd(f"forceload add {x - 8} {z - 8} {x + 8} {z + 8}")
    time.sleep(3)
    for dx, dy, dz, block in ((0, 0, 0, "jalandao:meditation_mat"), (0, 0, 3, "jalandao:dao_chest"), (-2, -2, 2, "jalandao:dao_chest")):
        if not has(x + dx, y + dy, z + dz, block):
            fail(f"{origin}: {block} tidak ada di perkemahan")
    marks = {"paviliun": (5, 1, 5, "jalandao:meditation_mat"), "altar_urat": (6, 1, 6, "jalandao:spirit_vein_core"),
             "makam_kuno": (6, 1, 12, "jalandao:seal_remnant"), "sekte": (16, 1, 11, "jalandao:seal_demon")}
    structures = [s.split() for s in found.group(6).strip().split(";") if s]
    if len(structures) != 4:
        fail(f"{origin}: struktur penting tidak lengkap: {structures}")
    for name, sx, sy, sz in structures:
        dx, dy, dz, block = marks[name]
        cx, cy, cz = int(sx) + dx, int(sy) + dy, int(sz) + dz
        cmd(f"forceload add {cx} {cz}")
        time.sleep(2)
        if not has(cx, cy, cz, block):
            fail(f"{origin}: {name} tidak terbentuk")
    cmd("forceload remove all")

cmd("stop")
server.wait(timeout=300)
