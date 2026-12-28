package io.github.yoderman.yodervolume;

import java.util.Arrays;

/**
 * The speeds, in mph, of one setting. Each step is added at {@code up[i]} and taken back below
 * {@code down[i]}. Never changes: an edit makes a new one.
 */
final class Steps {
    static final int MOST = 4;
    static final int GAP = 10; // Between up and down, unless tuned otherwise.
    private static final int FASTEST = 120;

    private final int[] up;
    private final int[] down;

    private Steps(int[] up, int[] down) {
        this.up = up;
        this.down = down;
    }

    static Steps at(int... up) {
        int[] down = new int[up.length];
        for (int i = 0; i < up.length; i++) down[i] = up[i] - GAP;
        return new Steps(up.clone(), down);
    }

    int count() {
        return up.length;
    }

    int up(int step) {
        return up[step];
    }

    int down(int step) {
        return down[step];
    }

    /** Moves a "louder at" speed, keeping it between its neighbours and above its own "quieter". */
    Steps withUp(int step, int mph) {
        int lowest = Math.max(down[step] + 1, step > 0 ? up[step - 1] + 1 : 2);
        int highest = step + 1 < up.length ? up[step + 1] - 1 : FASTEST;
        int[] changed = up.clone();
        changed[step] = Math.max(lowest, Math.min(highest, mph));
        return new Steps(changed, down);
    }

    Steps withDown(int step, int mph) {
        int lowest = step > 0 ? down[step - 1] + 1 : 1;
        int highest = Math.min(up[step] - 1, step + 1 < down.length ? down[step + 1] - 1 : FASTEST);
        int[] changed = down.clone();
        changed[step] = Math.max(lowest, Math.min(highest, mph));
        return new Steps(up, changed);
    }

    Steps added() {
        if (up.length >= MOST) return this;
        int last = up.length > 0 ? up[up.length - 1] : 13;
        int[] moreUp = Arrays.copyOf(up, up.length + 1);
        int[] moreDown = Arrays.copyOf(down, down.length + 1);
        moreUp[up.length] = last + 20;
        moreDown[up.length] = last + 20 - GAP;
        return new Steps(moreUp, moreDown);
    }

    Steps removed() {
        if (up.length <= 1) return this;
        return new Steps(Arrays.copyOf(up, up.length - 1), Arrays.copyOf(down, down.length - 1));
    }

    /** As saved: "33-23,53-43". */
    @Override public String toString() {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < up.length; i++) {
            if (i > 0) text.append(',');
            text.append(up[i]).append('-').append(down[i]);
        }
        return text.toString();
    }

    static Steps parse(String text, Steps fallback) {
        if (text == null || text.isEmpty()) return fallback;
        String[] parts = text.split(",");
        int[] up = new int[parts.length];
        int[] down = new int[parts.length];
        try {
            for (int i = 0; i < parts.length; i++) {
                int dash = parts[i].indexOf('-');
                up[i] = Integer.parseInt(parts[i].substring(0, dash));
                down[i] = Integer.parseInt(parts[i].substring(dash + 1));
            }
        } catch (NumberFormatException | IndexOutOfBoundsException damaged) {
            return fallback;
        }
        return new Steps(up, down);
    }

    @Override public boolean equals(Object other) {
        return other instanceof Steps
                && Arrays.equals(up, ((Steps) other).up) && Arrays.equals(down, ((Steps) other).down);
    }

    @Override public int hashCode() {
        return 31 * Arrays.hashCode(up) + Arrays.hashCode(down);
    }
}
