package top.nanianjinxiu.naturananianjinxiu.block.mushroom;

import java.util.Locale;

public enum GlowshroomPart {
    NORTH_WEST, NORTH, NORTH_EAST,
    WEST, CENTER, EAST,
    SOUTH_WEST, SOUTH, SOUTH_EAST,
    STEM, ALL_INSIDE, ALL_OUTSIDE, ALL_STEM;

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static GlowshroomPart cap(int x, int z, int radius) {
        int column = Integer.compare(x, 0) + 1;
        int row = Integer.compare(z, 0) + 1;
        if (Math.abs(x) < radius) {
            column = 1;
        }
        if (Math.abs(z) < radius) {
            row = 1;
        }
        return values()[row * 3 + column];
    }
}
