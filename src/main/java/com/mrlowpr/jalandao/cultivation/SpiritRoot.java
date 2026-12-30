package com.mrlowpr.jalandao.cultivation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** Akar spiritual disimpan sebagai bitmask elemen. */
public record SpiritRoot(int mask) {

    public static SpiritRoot roll(Random random) {
        int r = random.nextInt(100);
        if (r < 4) return of(Element.LIGHTNING);
        if (r < 8) return of(Element.ICE);
        int count = r < 18 ? 1 : r < 42 ? 2 : r < 68 ? 3 : r < 86 ? 4 : 5;
        List<Element> five = new ArrayList<>(List.of(Element.METAL, Element.WOOD, Element.WATER, Element.FIRE, Element.EARTH));
        Collections.shuffle(five, random);
        int mask = 0;
        for (int i = 0; i < count; i++) mask |= 1 << five.get(i).ordinal();
        return new SpiritRoot(mask);
    }

    public static SpiritRoot of(Element... elements) {
        int mask = 0;
        for (Element e : elements) mask |= 1 << e.ordinal();
        return new SpiritRoot(mask);
    }

    public boolean has(Element e) {
        return (mask & (1 << e.ordinal())) != 0;
    }

    public List<Element> elements() {
        List<Element> out = new ArrayList<>();
        for (Element e : Element.values()) if (has(e)) out.add(e);
        return out;
    }

    public boolean mutated() {
        return has(Element.LIGHTNING) || has(Element.ICE);
    }

    public String gradeKey() {
        if (mutated()) return "root.jalandao.mutated";
        return "root.jalandao.grade" + Math.max(1, Integer.bitCount(mask));
    }

    /** Pengali kecepatan kultivasi. */
    public double speed() {
        if (mutated()) return 2.2;
        return switch (Integer.bitCount(mask)) {
            case 1 -> 2.0;
            case 2 -> 1.5;
            case 3 -> 1.2;
            case 4 -> 1.0;
            default -> 0.8;
        };
    }

    /** Tambahan peluang terobosan. */
    public double breakthroughBonus() {
        if (mutated()) return 0.12;
        return switch (Integer.bitCount(mask)) {
            case 1 -> 0.15;
            case 2 -> 0.08;
            case 3 -> 0.04;
            default -> 0.0;
        };
    }
}
