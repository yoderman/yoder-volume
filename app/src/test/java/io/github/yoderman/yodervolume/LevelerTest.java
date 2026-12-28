package io.github.yoderman.yodervolume;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class LevelerTest {
    private final Leveler leveler = new Leveler();
    private long clock = 10_000;

    private int drive(Steps steps, float mph, int seconds) {
        for (int i = 0; i < seconds; i++) leveler.update(steps, mph, clock += 1000);
        return leveler.step();
    }

    @Test public void stepsUpAndDownOnlyAfterHolding() {
        Steps mid = Level.MID.defaults();
        assertEquals(0, drive(mid, 0, 1));
        assertEquals(0, drive(mid, 35, 5));
        assertEquals(1, drive(mid, 35, 1));
        assertEquals(1, drive(mid, 25, 20)); // Above 23: stays.
        assertEquals(0, drive(mid, 22, 6));
    }

    @Test public void boostLeavesHandSetVolumeAlone() {
        Boost boost = new Boost(0);
        assertEquals(15, boost.volumeFor(2, 14, 15));
        assertEquals(1, boost.added());
        assertEquals(9, boost.volumeFor(0, 10, 15));
    }

    @Test public void editsStayInOrderAndSurviveSaving() {
        Steps steps = Level.LOW.defaults().withUp(0, 200).withDown(1, 0).added().added().added();
        assertEquals(4, steps.count());
        assertEquals(67, steps.up(0));
        assertEquals(34, steps.down(1));
        assertEquals(steps, Steps.parse(steps.toString(), null));
    }
}
