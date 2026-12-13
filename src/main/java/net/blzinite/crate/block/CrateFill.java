package net.blzinite.crate.block;

public final class CrateFill {
    public static final int CAPACITY = 512;
    public static final int WALL = 2;
    public static final int FLOOR = 2;
    public static final int MAX_LEVEL = 15 - FLOOR;

    private CrateFill() {}

    public static int level(int count) {
        if (count <= 0) return 0;
        return Math.max(1, Math.round(Math.min(count, CAPACITY) * MAX_LEVEL / (float) CAPACITY));
    }

    public static int surface(int level) {
        return FLOOR + level;
    }
}
