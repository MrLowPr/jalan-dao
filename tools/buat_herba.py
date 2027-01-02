#!/usr/bin/env python3
"""Membuat model 3D, tekstur, blockstate, loot, resep, dan gambar pratinjau tanaman obat."""
import json
import math
import os
import random
import sys

from PIL import Image, ImageDraw

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources")
ASSETS = os.path.join(ROOT, "assets", "jalandao")
DATA = os.path.join(ROOT, "data", "jalandao")


def box(x1, y1, z1, x2, y2, z2, color):
    return (x1, y1, z1, x2, y2, z2, color)


def lingzhi():
    # tiga jamur berpayung lebar dengan pinggir keemasan
    out = []
    for x, z, h, r in ((8, 8, 7, 4), (4, 11, 4, 2), (12, 5, 3, 2)):
        out.append(box(x - 1, 0, z - 1, x + 0.5, h, z + 0.5, 1))
        out.append(box(x - r, h, z - r, x + r, h + 1, z + r, 2))
        out.append(box(x - r + 1, h + 1, z - r + 1, x + r - 1, h + 2, z + r - 1, 0))
    return out


def ginseng():
    # akar menyembul, empat daun menjari, setandan buah merah
    out = [box(6.5, 0, 6.5, 9.5, 3, 9.5, 3), box(5, 0, 8, 6.5, 1, 9, 3), box(9.5, 0, 6, 11, 1, 7, 3),
           box(7.5, 3, 7.5, 8.5, 10, 8.5, 1)]
    for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
        out.append(box(8 + dx * 2 - 1.5, 6, 8 + dz * 2 - 1.5, 8 + dx * 2 + 1.5, 7, 8 + dz * 2 + 1.5, 0))
        out.append(box(8 + dx * 4.5 - 1, 5, 8 + dz * 4.5 - 1, 8 + dx * 4.5 + 1, 6, 8 + dz * 4.5 + 1, 0))
    for x, z in ((7, 7), (9, 7), (8, 9)):
        out.append(box(x - 1, 10, z - 1, x + 0.5, 11.5, z + 0.5, 2))
    return out


def orchid():
    out = [box(5, 0, 7, 11, 1, 9, 1), box(7, 0, 5, 9, 1, 11, 1)]
    for x, z, h in ((7, 7, 11), (10, 9, 8), (5, 10, 6)):
        out.append(box(x, 1, z, x + 0.8, h, z + 0.8, 1))
        out.append(box(x - 2, h, z - 0.2, x + 3, h + 1, z + 1, 0))
        out.append(box(x - 0.2, h - 1, z - 1.5, x + 1, h + 2.5, z + 2.5, 0))
        out.append(box(x - 0.3, h + 0.5, z - 0.3, x + 1.1, h + 1.6, z + 1.1, 2))
    return out


def flame_grass():
    out = []
    for x, z, h in ((8, 8, 12), (5, 7, 8), (11, 9, 9), (7, 11, 7), (10, 5, 6), (4, 11, 5), (12, 12, 4)):
        out.append(box(x - 1, 0, z - 0.5, x + 1, h * 0.5, z + 0.5, 1))
        out.append(box(x - 0.5, h * 0.5, z - 0.5, x + 0.5, h * 0.8, z + 0.5, 0))
        out.append(box(x - 0.5, h * 0.8, z - 0.5, x + 0.3, h, z + 0.3, 2))
    return out


def snow_lotus():
    # dua lapis kelopak putih mengelilingi inti emas di atas daun
    out = [box(3, 0, 5, 13, 1, 11, 1), box(5, 0, 3, 11, 1, 13, 1), box(7, 1, 7, 9, 3, 9, 1)]
    for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
        out.append(box(8 + dx * 4 - 1.5, 3, 8 + dz * 4 - 1.5, 8 + dx * 4 + 1.5, 4.5, 8 + dz * 4 + 1.5, 0))
        out.append(box(8 + dx * 2.5 - 1.5, 4, 8 + dz * 2.5 - 1.5, 8 + dx * 2.5 + 1.5, 6, 8 + dz * 2.5 + 1.5, 3))
    for dx in (-1, 1):
        for dz in (-1, 1):
            out.append(box(8 + dx * 2 - 1, 5, 8 + dz * 2 - 1, 8 + dx * 2 + 1, 8, 8 + dz * 2 + 1, 0))
    out.append(box(6.5, 4, 6.5, 9.5, 7, 9.5, 2))
    return out


def dragon_fruit():
    # sulur bersisik yang melilit, dengan buah darah besar di puncaknya
    out = [box(7, 0, 7, 9, 4, 9, 1), box(8, 3, 7, 11, 5, 9, 1), box(9, 5, 8, 11, 8, 10, 1),
           box(6, 7, 8, 10, 9, 10, 1), box(5, 8, 6, 7, 11, 9, 1)]
    for x, y, z in ((3, 5, 7), (11, 3, 6), (10, 9, 10), (3, 10, 8)):
        out.append(box(x, y, z, x + 3, y + 1, z + 3, 3))
    out += [box(4, 11, 4, 10, 15, 10, 0), box(5, 15, 5, 9, 16, 9, 0), box(6, 12, 3.5, 8, 14, 10.5, 2),
            box(3.5, 12, 6, 10.5, 14, 8, 2)]
    return out


# warna: 0 utama, 1 batang/daun, 2 aksen, 3 tambahan
HERBS = {
    "lingzhi": ("Lingzhi Merah", "Red Lingzhi", lingzhi, ["#a3271f", "#7a5232", "#e0a83c", "#c4553a"]),
    "ginseng_seribu": ("Ginseng Seribu Tahun", "Thousand Year Ginseng", ginseng, ["#3f8a3a", "#5d7f38", "#d62f2f", "#e3c78c"]),
    "anggrek_giok": ("Anggrek Giok", "Jade Orchid", orchid, ["#8fe8c4", "#2f7c55", "#f4f0a0", "#b8f5dc"]),
    "rumput_api": ("Rumput Api", "Flame Grass", flame_grass, ["#ff7a1a", "#a3241a", "#ffd84a", "#ff4d1a"]),
    "teratai_salju": ("Teratai Salju", "Snow Lotus", snow_lotus, ["#f2f8ff", "#4f8f83", "#ffd75e", "#bfe0ff"]),
    "buah_darah_naga": ("Buah Darah Naga", "Dragon Blood Fruit", dragon_fruit, ["#b3122e", "#2f4a34", "#ff5a6e", "#3f6b3c"]),
}


def rgb(code):
    return tuple(int(code[i:i + 2], 16) for i in (1, 3, 5))


def write(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w") as f:
        json.dump(data, f, indent=2, ensure_ascii=False)
        f.write("\n")


def texture(name, colors):
    rng = random.Random(name)
    img = Image.new("RGBA", (16, 16))
    for i, code in enumerate(colors):
        ox, oy = (i % 2) * 8, (i // 2) * 8
        for x in range(8):
            for y in range(8):
                shade = rng.uniform(0.86, 1.12)
                img.putpixel((ox + x, oy + y), tuple(min(255, int(c * shade)) for c in rgb(code)) + (255,))
    path = os.path.join(ASSETS, "textures", "block", "herba_" + name + ".png")
    os.makedirs(os.path.dirname(path), exist_ok=True)
    img.save(path)


def model(name, boxes):
    elements = []
    for x1, y1, z1, x2, y2, z2, color in boxes:
        u, v = (color % 2) * 8, (color // 2) * 8
        face = {"uv": [u + 1, v + 1, u + 7, v + 7], "texture": "#all"}
        elements.append({"from": [x1, y1, z1], "to": [x2, y2, z2],
                         "faces": {d: face for d in ("north", "south", "east", "west", "up", "down")}})
    tex = "jalandao:block/herba_" + name
    write(os.path.join(ASSETS, "models", "block", name + ".json"), {
        "parent": "minecraft:block/block", "ambientocclusion": False,
        "textures": {"all": tex, "particle": tex}, "elements": elements})


def shapeless(name, ingredients, result, count=1):
    items = []
    for item, n in ingredients:
        items += [{"item": "jalandao:" + item}] * n
    write(os.path.join(DATA, "recipes", name + ".json"), {
        "type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": items,
        "result": {"item": "jalandao:" + result, "count": count}})


def preview(path):
    """Gambar isometrik sederhana untuk memeriksa bentuk tanpa menjalankan gim."""
    scale, cell = 11, 260
    img = Image.new("RGB", (cell * 3, cell * 2), (40, 44, 52))
    draw = ImageDraw.Draw(img)
    for i, (name, (title, _, shape, colors)) in enumerate(HERBS.items()):
        ox, oy = (i % 3) * cell + cell / 2, (i // 3) * cell + cell * 0.78

        def project(x, y, z):
            return (ox + (x - z) * scale * 0.87, oy + (x + z - 16) * scale * 0.5 - y * scale)

        for x1, y1, z1, x2, y2, z2, color in sorted(shape(), key=lambda b: (b[0] + b[2], b[1])):
            base = rgb(colors[color])
            faces = (([(x1, y2, z1), (x2, y2, z1), (x2, y2, z2), (x1, y2, z2)], 1.1),
                     ([(x1, y1, z2), (x2, y1, z2), (x2, y2, z2), (x1, y2, z2)], 0.85),
                     ([(x2, y1, z1), (x2, y1, z2), (x2, y2, z2), (x2, y2, z1)], 0.65))
            for points, light in faces:
                draw.polygon([project(*p) for p in points], fill=tuple(min(255, int(c * light)) for c in base))
        draw.text((ox - len(title) * 3, (i // 3) * cell + cell - 22), title, fill=(230, 230, 230))
    img.save(path)


def main():
    for name, (title_id, title_en, shape, colors) in HERBS.items():
        texture(name, colors)
        model(name, shape())
        write(os.path.join(ASSETS, "blockstates", name + ".json"), {"variants": {
            "placed=false": {"model": "jalandao:block/" + name}, "placed=true": {"model": "jalandao:block/" + name}}})
        write(os.path.join(ASSETS, "models", "item", name + ".json"), {"parent": "jalandao:block/" + name})
        write(os.path.join(DATA, "loot_tables", "blocks", name + ".json"), {"type": "minecraft:block", "pools": [{
            "rolls": 1, "entries": [{"type": "minecraft:item", "name": "jalandao:" + name}],
            "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
    for lang, index in (("id_id", 0), ("en_us", 1)):
        path = os.path.join(ASSETS, "lang", lang + ".json")
        with open(path) as f:
            entries = json.load(f)
        for name, herb in HERBS.items():
            entries["block.jalandao." + name] = herb[index]
        entries.update({key: value[index] for key, value in TEXT.items()})
        write(path, entries)
    shapeless("pil_qi_lingzhi", [("lingzhi", 2), ("spirit_stone", 1)], "qi_pill", 3)
    shapeless("pil_fondasi_ginseng", [("ginseng_seribu", 3), ("anggrek_giok", 1), ("spirit_stone", 2)], "foundation_pill")
    shapeless("pil_inti_teratai", [("teratai_salju", 2), ("rumput_api", 2), ("beast_core", 1)], "golden_core_pill")
    shapeless("pil_sumsum_naga", [("buah_darah_naga", 2), ("teratai_salju", 2), ("beast_core", 2)], "marrow_pill")
    write(os.path.join(DATA, "forge", "biome_modifier", "tanaman_obat.json"), {
        "type": "forge:add_features", "biomes": "#minecraft:is_overworld",
        "features": "jalandao:tanaman_obat", "step": "vegetal_decoration"})
    write(os.path.join(DATA, "worldgen", "configured_feature", "tanaman_obat.json"),
          {"type": "jalandao:tanaman_obat", "config": {}})
    write(os.path.join(DATA, "worldgen", "placed_feature", "tanaman_obat.json"),
          {"feature": "jalandao:tanaman_obat", "placement": []})
    if len(sys.argv) > 1:
        preview(sys.argv[1])


TEXT = {
    "contest.jalandao.panen": ("Lomba Panen Obat", "Herb Gathering Contest"),
    "contest.jalandao.berburu": ("Lomba Berburu Monster", "Beast Hunting Contest"),
    "contest.jalandao.memancing": ("Lomba Memancing", "Fishing Contest"),
    "contest.jalandao.lari": ("Lomba Ringan Tubuh", "Lightness Race"),
    "contest.jalandao.panen.goal": ("Petik tanaman obat liar di pegunungan. Tanaman yang kautanam sendiri tidak dihitung.",
                                    "Pick wild herbs in the mountains. Herbs you planted yourself do not count."),
    "contest.jalandao.berburu.goal": ("Kalahkan monster Dao. Monster yang lebih kuat bernilai lebih besar.",
                                      "Defeat Dao beasts. Stronger beasts are worth more."),
    "contest.jalandao.memancing.goal": ("Pancing sebanyak mungkin di sungai, danau, atau laut.",
                                        "Catch as much as you can in rivers, lakes or the sea."),
    "contest.jalandao.lari.goal": ("Capai pilar cahayamu secepatnya dengan berlari. Terbang dan berkendara tidak dihitung.",
                                   "Reach your pillar of light on foot. Flying and riding do not count."),
    "contest.jalandao.prize.biasa": ("Biasa", "Common"),
    "contest.jalandao.prize.bagus": ("Bagus", "Fine"),
    "contest.jalandao.prize.langka": ("Langka", "Rare"),
    "contest.jalandao.prize.fantastis": ("FANTASTIS", "FANTASTIC"),
    "contest.jalandao.bar": ("%s: %s (hadiah %s)", "%s: %s (%s prize)"),
    "contest.jalandao.score": ("Nilaimu %s, saingan terbaik %s", "Your score %s, best rival %s"),
    "contest.jalandao.target": ("Sasaran X %s Z %s, tinggal %s blok", "Target X %s Z %s, %s blocks left"),
    "contest.jalandao.time": ("Waktumu %s detik", "Your time: %s seconds"),
    "message.jalandao.contest.start": ("%s menggelar %s! Hadiah: %s. Waktu %s menit.",
                                       "%s is holding a %s! Prize: %s. Time: %s minutes."),
    "message.jalandao.contest.end": ("%s menutup %s.", "%s has closed the %s."),
    "message.jalandao.contest.rank": ("%s meraih peringkat %s.", "%s placed rank %s."),
    "message.jalandao.contest.arrived": ("Kau tiba dalam %s detik!", "You arrived in %s seconds!"),
    "message.jalandao.contest.none": ("Belum ada kompetisi. Perkiraan berikutnya sekitar %s menit lagi.",
                                      "No contest yet. The next one is in about %s minutes."),
    "message.jalandao.contest.status": ("%s, sisa %s detik", "%s, %s seconds left"),
    "message.jalandao.travelling": ("Menyiapkan tanah kelahiranmu di %s. Kau akan tiba di Balai Kota ibu kota Yuan...",
                                    "Preparing your homeland at %s. You will arrive in the City Hall of the Yuan capital..."),
    "message.jalandao.birthplace": ("Peti harta tanah kelahiranmu menunggu di X %s Y %s Z %s.",
                                    "Your homeland treasure waits at X %s Y %s Z %s."),
}


if __name__ == "__main__":
    main()
