package io.github.yoderman.yodervolume;

/**
 * Puts the leveler's steps into a volume, leaving alone what was set by hand. {@code added} is how
 * many steps of the volume are its own, which is less than asked for when the volume is at its top.
 */
final class Boost {
    private int added;
    private int applied; // The step last dealt with.

    Boost(int added) {
        this.added = added;
        this.applied = added;
    }

    int added() {
        return added;
    }

    /** The volume to set for {@code step}, or -1 to leave it. */
    int volumeFor(int step, int volume, int max) {
        // Muted, or turned all the way down: nothing moves until it is up again.
        if (step == applied || volume <= 0) return -1;
        int next;
        if (step > applied) {
            next = Math.min(max, volume + step - applied);
            added += next - volume;
        } else {
            int keep = Math.min(added, step);
            next = Math.max(1, volume - (added - keep)); // Never down to silence.
            added = keep;
        }
        applied = step;
        return next == volume ? -1 : next;
    }
}
