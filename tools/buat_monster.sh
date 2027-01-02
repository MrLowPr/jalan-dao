#!/usr/bin/env sh
# Melukis ulang tekstur monster setelah BeastShape diubah.
set -e
out=$(mktemp -d)
javac -d "$out" src/main/java/com/mrlowpr/jalandao/beast/BeastKind.java src/main/java/com/mrlowpr/jalandao/beast/Skill.java \
    src/main/java/com/mrlowpr/jalandao/beast/BeastShape.java tools/buat_monster.java
java -cp "$out" buat_monster
rm -rf "$out"
