package service;

public class InverseTransformService {
    public double[] exponential(double[] u, double lambda) {
        if (lambda <= 0.0) {
            throw new IllegalArgumentException("El parámetro lambda debe ser mayor que 0.");
        }
        if (u == null || u.length == 0) {
            throw new IllegalArgumentException("El vector de muestras uniformes está vacío.");
        }

        double[] x = new double[u.length];
        for (int i = 0; i < u.length; i++) {
            if (u[i] <= 0.0 || u[i] >= 1.0) {
                throw new IllegalArgumentException("Todos los valores de U deben estar en (0, 1).");
            }
            x[i] = -Math.log(1.0 - u[i]) / lambda;
        }
        return x;
    }
}