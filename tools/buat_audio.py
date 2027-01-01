#!/usr/bin/env python3
"""
Menyintesis musik dan efek suara orisinal (tanpa sampel dari pihak lain), lalu menyimpannya sebagai OGG.
Butuh numpy dan ffmpeg. Jalankan dari akar repo: python3 tools/buat_audio.py
"""
import json
import pathlib
import subprocess
import tempfile
import wave

import numpy as np

ASSETS = pathlib.Path(__file__).resolve().parent.parent / "src/main/resources/assets"
OUT = ASSETS / "jalandao/sounds"
RATE = 32000
# tangga nada pentatonik D
SCALE = [146.83, 164.81, 185.00, 220.00, 246.94, 293.66, 329.63, 369.99, 440.00, 493.88, 587.33]


def t(seconds):
    return np.arange(int(seconds * RATE)) / RATE


def pluck(freq, seconds, rng, damp=0.996):
    """Dawai petik (Karplus-Strong), mirip guzheng."""
    n = int(RATE / freq)
    buf = rng.uniform(-1, 1, n)
    buf = (buf + np.roll(buf, 1)) / 2
    out = np.empty(int(seconds * RATE))
    for i in range(out.size):
        out[i] = buf[i % n]
        buf[i % n] = damp * 0.5 * (buf[i % n] + buf[(i + 1) % n])
    return out


def pad(freq, seconds, attack=1.5):
    x = t(seconds)
    env = np.minimum(1, x / attack) * np.minimum(1, (seconds - x) / attack)
    tone = sum(np.sin(2 * np.pi * freq * k * x + k) / k ** 2 for k in (1, 2, 3))
    return tone * env


def flute(freq, seconds, rng):
    x = t(seconds)
    vibrato = 1 + 0.006 * np.sin(2 * np.pi * 5 * x) * np.minimum(1, x * 2)
    phase = 2 * np.pi * np.cumsum(freq * vibrato) / RATE
    breath = rng.uniform(-1, 1, x.size) * 0.03
    env = np.minimum(1, x / 0.15) * np.minimum(1, (seconds - x) / 0.3)
    return (np.sin(phase) + 0.2 * np.sin(2 * phase) + breath) * env


def drum(seconds, rng, pitch=70):
    x = t(seconds)
    body = np.sin(2 * np.pi * pitch * x * np.exp(-x * 1.5)) * np.exp(-x * 9)
    return body + rng.uniform(-1, 1, x.size) * np.exp(-x * 60) * 0.3


def bell(freq, seconds, decay=2.0):
    x = t(seconds)
    return sum(np.sin(2 * np.pi * freq * r * x) * np.exp(-x * decay * (1 + i)) / (1 + i)
               for i, r in enumerate((1, 2.76, 5.4, 8.9)))


def add(track, sound, at, gain):
    start = int(at * RATE)
    end = min(track.size, start + sound.size)
    if end > start:
        track[start:end] += sound[:end - start] * gain


def music(seconds, seed, beat, drums=False, melody_flute=True):
    rng = np.random.default_rng(seed)
    track = np.zeros(int(seconds * RATE))
    bar = beat * 8
    for i in range(int(seconds / bar)):
        root = SCALE[[0, 3, 4, 1][i % 4]] / 2
        add(track, pad(root, bar), i * bar, 0.16)
        add(track, pad(root * 1.5, bar), i * bar, 0.10)
    note = 5
    for i in range(int(seconds / beat) - 4):
        if i % 8 in (0, 2, 3, 5, 6) and rng.random() < 0.85:
            note = int(np.clip(note + rng.integers(-2, 3), 2, len(SCALE) - 1))
            add(track, pluck(SCALE[note], 2.2, rng), i * beat, 0.30)
        if drums and i % 2 == 0:
            add(track, drum(0.5, rng, 62 if i % 8 == 0 else 95), i * beat, 0.55 if i % 8 == 0 else 0.3)
        if melody_flute and i % 16 == 8:
            add(track, flute(SCALE[int(rng.integers(5, 10))], beat * 5, rng), i * beat, 0.11)
    # gema sederhana
    delay = int(0.31 * RATE)
    for _ in range(2):
        track[delay:] += track[:-delay] * 0.25
    fade = np.minimum(1, np.minimum(t(seconds) / 2, (seconds - t(seconds)) / 3))
    return track[:fade.size] * fade


def effects():
    rng = np.random.default_rng(9)
    chime = np.zeros(int(1.2 * RATE))
    for i, f in enumerate((587.33, 880.0, 1174.66)):
        add(chime, bell(f, 1.0, 4), i * 0.09, 0.5)
    meditate = np.zeros(int(3 * RATE))
    add(meditate, pad(220, 3, 0.8), 0, 0.5)
    add(meditate, bell(440, 3, 1.0), 0, 0.4)
    breakthrough = np.zeros(int(3.5 * RATE))
    for i, f in enumerate((293.66, 369.99, 440.0, 587.33, 739.99)):
        add(breakthrough, pluck(f, 2.5, rng, 0.998), i * 0.14, 0.45)
    add(breakthrough, bell(587.33, 2.5, 1.2), 0.75, 0.6)
    x = t(1.4)
    noise = np.convolve(rng.uniform(-1, 1, x.size), np.ones(24) / 24, mode="same")
    flight = noise * np.sin(np.pi * x / 1.4) ** 2 * 3 + np.sin(2 * np.pi * (300 + 250 * x) * x) * np.sin(np.pi * x / 1.4) * 0.15
    gong = bell(98, 4, 0.8) + bell(147, 4, 1.1) * 0.6 + drum(4, rng, 80)
    return {"chime": chime, "meditate": meditate, "breakthrough": breakthrough, "flight": flight, "gong": gong}


def save(name, data):
    path = OUT / (name + ".ogg")
    path.parent.mkdir(parents=True, exist_ok=True)
    data = data / max(1e-6, np.max(np.abs(data))) * 0.8
    with tempfile.TemporaryDirectory() as tmp:
        wav = pathlib.Path(tmp) / "a.wav"
        with wave.open(str(wav), "wb") as w:
            w.setnchannels(1)
            w.setsampwidth(2)
            w.setframerate(RATE)
            w.writeframes((data * 32767).astype("<i2").tobytes())
        subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-i", str(wav), "-c:a", "libvorbis", "-q:a", "2",
                        "-fflags", "+bitexact", "-flags:a", "+bitexact", str(path)], check=True)
    print(name, round(data.size / RATE, 1), "detik", path.stat().st_size // 1024, "KB")


def definitions():
    ours = {name: {"sounds": [f"jalandao:{name}"], "subtitle": f"subtitles.jalandao.{name}"}
            for name in ("meditate", "breakthrough", "flight", "gong", "chime")}
    tracks = {"music.menu": ["menu"], "music.world": ["dunia_a", "dunia_b"], "music.arena": ["arena"]}
    for event, files in tracks.items():
        ours[event] = {"sounds": [{"name": f"jalandao:music/{f}", "stream": True} for f in files]}
    (ASSETS / "jalandao/sounds.json").write_text(json.dumps(ours, indent=2) + "\n")

    # musik dan klik bawaan diganti
    def replace(files, stream=True):
        return {"replace": True, "sounds": [{"name": f"jalandao:{f}", "stream": stream} for f in files]}

    vanilla = {"music.menu": replace(["music/menu"]), "ui.button.click": replace(["klik"], False)}
    world = ["music/dunia_a", "music/dunia_b"]
    for event in ["music.game", "music.creative", "music.under_water"] + ["music.overworld." + b for b in (
            "badlands", "bamboo_jungle", "cherry_grove", "deep_dark", "desert", "dripstone_caves", "flower_forest",
            "forest", "frozen_peaks", "grove", "jagged_peaks", "jungle", "lush_caves", "meadow", "old_growth_taiga",
            "snowy_slopes", "sparse_jungle", "stony_peaks", "swamp")]:
        vanilla[event] = replace(world)
    (ASSETS / "minecraft").mkdir(parents=True, exist_ok=True)
    (ASSETS / "minecraft/sounds.json").write_text(json.dumps(vanilla, indent=2) + "\n")


def main():
    for name, data in effects().items():
        save(name, data)
    rng = np.random.default_rng(3)
    save("klik", pluck(587.33, 0.25, rng, 0.98))
    save("music/menu", music(56, 1, 0.5))
    save("music/dunia_a", music(72, 2, 0.6))
    save("music/dunia_b", music(64, 7, 0.55, melody_flute=False))
    save("music/arena", music(48, 4, 0.3, drums=True, melody_flute=False))
    definitions()


if __name__ == "__main__":
    main()
