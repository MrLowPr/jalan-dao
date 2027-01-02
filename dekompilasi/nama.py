#!/usr/bin/env python3
"""Mengganti nama SRG (m_123_, f_123_) di kode hasil dekompilasi dengan nama resmi."""
import pathlib
import re
import sys

SRG = re.compile(r"\b[mf]_\d+_\b")


def main(mapping, *folders):
    names = {}
    for line in open(mapping):
        parts = line.split()
        if not parts or parts[0] not in ("MD:", "FD:"):
            continue
        # FD: kelas/f_1_ kelas/nama   |   MD: kelas/m_1_ (desc) kelas/nama (desc)
        old = parts[1].rsplit("/", 1)[-1]
        new = parts[2 if parts[0] == "FD:" else 3].rsplit("/", 1)[-1]
        if SRG.fullmatch(old):
            names[old] = new
    if not names:
        sys.exit("peta nama kosong: format berbeda dari perkiraan")
    for folder in folders:
        left = 0
        for path in pathlib.Path(folder).rglob("*.java"):
            text = SRG.sub(lambda m: names.get(m.group(), m.group()), path.read_text())
            left += len(SRG.findall(text))
            path.write_text(text)
        print(folder, "nama SRG tersisa:", left)
    print("isi peta:", len(names))


if __name__ == "__main__":
    main(*sys.argv[1:])
