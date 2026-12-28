package io.github.yoderman.yodervolume;

/**
 * How much louder to be for the speed. The speed has to stay past a point for a while, so driving
 * at about one of these speeds never moves the volume up and down. Moved here from Yoder Launcher.
 */
final class Leveler {
    static final long HOLD_MILLIS = 5_000;
    private static final long GAP_MILLIS = 3_000;
    private static final long NEVER = -1;

    /** The volume steps to add now. */
    private int step;
    private Steps chosen;
    private long upSince = NEVER;
    private long downSince = NEVER;
    private long heardAt;

    int step() {
        return step;
    }

    /** Takes a speed measured at {@code millis} on a clock that only goes forward. */
    void update(Steps steps, float mph, long millis) {
        // Time without a speed doesn't count towards staying past a point.
        if (millis - heardAt > GAP_MILLIS) {
            upSince = NEVER;
            downSince = NEVER;
        }
        heardAt = millis;
        // A setting just chosen or changed is heard at once.
        if (!steps.equals(chosen)) {
            chosen = steps;
            step = 0;
            while (step < steps.count() && mph >= steps.up(step)) step++;
            upSince = NEVER;
            downSince = NEVER;
            return;
        }
        boolean above = step < steps.count() && mph >= steps.up(step);
        upSince = !above ? NEVER : upSince == NEVER ? millis : upSince;
        boolean below = step > 0 && mph < steps.down(step - 1);
        downSince = !below ? NEVER : downSince == NEVER ? millis : downSince;
        if (upSince != NEVER && millis - upSince >= HOLD_MILLIS) {
            step++;
            upSince = NEVER;
        } else if (downSince != NEVER && millis - downSince >= HOLD_MILLIS) {
            step--;
            downSince = NEVER;
        }
    }

    /** For when there has been no speed for a long while. */
    void forget() {
        step = 0;
        upSince = NEVER;
        downSince = NEVER;
    }
}
