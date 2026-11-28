package model;

public record Scenario(
        int n,
        double baseLambda,
        double[] lambdas,
        long seed,
        long lcgA,
        long lcgC,
        long lcgM
) {
    public Scenario() {
        this(10_000, 0.5, new double[]{0.5, 1.0, 2.0}, 12345L, 1664525L, 1013904223L, 1L << 32);
    }
}