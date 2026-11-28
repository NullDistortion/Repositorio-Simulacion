package model;

public record Scenario(
        int[] candidateCounts,
        long seed,
        long lcgA,
        long lcgC,
        long lcgM
) {
    public Scenario() {
        this(new int[]{1_000, 5_000, 10_000}, 12345L, 1664525L, 1013904223L, 1L << 32);
    }
}