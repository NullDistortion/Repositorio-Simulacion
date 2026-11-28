package service;

public class LCGGenerator {
    private final long initialSeed;
    private long state;
    private final long a;
    private final long c;
    private final long m;

    public LCGGenerator(long seed, long a, long c, long m) {
        if (m <= 1) {
            throw new IllegalArgumentException("El módulo m debe ser mayor que 1.");
        }
        if (seed < 0 || seed >= m) {
            throw new IllegalArgumentException("La semilla debe estar en [0, m - 1].");
        }
        if (a <= 0 || a >= m) {
            throw new IllegalArgumentException("El multiplicador a debe estar en (0, m).");
        }
        if (c < 0 || c >= m) {
            throw new IllegalArgumentException("El incremento c debe estar en [0, m - 1].");
        }
        this.initialSeed = seed;
        this.state = seed;
        this.a = a;
        this.c = c;
        this.m = m;
    }

    public void reset() {
        this.state = this.initialSeed;
    }

    public double nextUniform() {
        state = (a * state + c) % m;
        return (double) state / (double) m;
    }
}