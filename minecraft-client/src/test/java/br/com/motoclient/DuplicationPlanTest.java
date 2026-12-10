package br.com.motoclient;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DuplicationPlanTest {
    @Test void doublesStacksWithinLimit() {
        for (int count : new int[]{1, 2, 4, 8, 16, 32}) {
            DuplicationPlan plan = DuplicationPlan.forStack(count, 64);
            assertEquals(count * 2, count + plan.addedToHand());
            assertEquals(0, plan.overflow());
        }
    }
    @Test void preservesTheWholeCopyWhenStackIsFullOrNonStackable() {
        assertEquals(new DuplicationPlan(4, 56), DuplicationPlan.forStack(60, 64));
        assertEquals(new DuplicationPlan(0, 64), DuplicationPlan.forStack(64, 64));
        assertEquals(new DuplicationPlan(0, 1), DuplicationPlan.forStack(1, 1));
    }
    @Test void rejectsInvalidStackCounts() {
        assertThrows(IllegalArgumentException.class, () -> DuplicationPlan.forStack(0, 64));
        assertThrows(IllegalArgumentException.class, () -> DuplicationPlan.forStack(65, 64));
    }
}
