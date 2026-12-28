package io.github.yoderman.yodervolume;

/** The settings Yoder Launcher offers, in the order Toyota lists them. */
enum Level {
    HIGH(28, 43, 58, 73),
    MID(33, 53, 73),
    LOW(43, 68),
    OFF;

    private final int[] upAt;

    Level(int... upAt) {
        this.upAt = upAt;
    }

    Steps defaults() {
        return Steps.at(upAt);
    }

    static Level named(String name) {
        for (Level level : values()) {
            if (level.name().equals(name)) return level;
        }
        return OFF;
    }
}
