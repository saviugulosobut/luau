package br.com.motoclient;

/** Splits a copy of the held stack between the original stack and the inventory. */
record DuplicationPlan(int addedToHand, int overflow) {
    static DuplicationPlan forStack(int count, int maxCount) {
        if (count <= 0 || maxCount <= 0 || count > maxCount) throw new IllegalArgumentException("invalid stack");
        int added = Math.min(count, maxCount - count);
        return new DuplicationPlan(added, count - added);
    }
}
