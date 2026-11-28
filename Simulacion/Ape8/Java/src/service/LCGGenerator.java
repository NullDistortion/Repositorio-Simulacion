package service; 

public class LCGGenerator {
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
        this.state = seed;
        this.a = a;
        this.c = c;
        this.m = m;
    }

    public double nextUniform() {
        while (true) {
            state = (a * state + c) % m;
            if (state != 0L) {
                return (double) state / (double) m;
            }
        }
    }

    public double[] generateUniforms(int n) {
        if (n <= 0) {
            throw new IllegalArgumentException("La cantidad de muestras N debe ser mayor que 0.");
        }
        double[] u = new double[n];
        for (int i = 0; i < n; i++) {
            u[i] = nextUniform();
        }
        return u;
    }
}