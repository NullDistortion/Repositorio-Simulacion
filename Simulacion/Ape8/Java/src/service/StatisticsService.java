package service;

public class StatisticsService {
    public double sampleMean(double[] data) {
        if (data == null || data.length == 0) {
            throw new IllegalArgumentException("El arreglo de datos está vacío.");
        }
        double sum = 0.0;
        for (double v : data) {
            sum += v;
        }
        return sum / data.length;
    }

    public double sampleVariance(double[] data) {
        if (data == null || data.length < 2) {
            throw new IllegalArgumentException("Se requieren al menos 2 datos para la varianza muestral.");
        }
        double mean = sampleMean(data);
        double sumSq = 0.0;
        for (double v : data) {
            double diff = v - mean;
            sumSq += diff * diff;
        }
        return sumSq / (data.length - 1);
    }

    public double uniformTheoreticalMean() {
        return 0.5;
    }

    public double uniformTheoreticalVariance() {
        return 1.0 / 12.0;
    }

    public double exponentialTheoreticalMean(double lambda) {
        validateLambda(lambda);
        return 1.0 / lambda;
    }

    public double exponentialTheoreticalVariance(double lambda) {
        validateLambda(lambda);
        return 1.0 / (lambda * lambda);
    }

    public double percentageError(double experimental, double theoretical) {
        if (theoretical == 0.0) {
            throw new IllegalArgumentException("El valor teórico no puede ser cero.");
        }
        return Math.abs(experimental - theoretical) / Math.abs(theoretical) * 100.0;
    }

    public double exponentialPdf(double x, double lambda) {
        validateLambda(lambda);
        return lambda * Math.exp(-lambda * x);
    }

    private void validateLambda(double lambda) {
        if (lambda <= 0.0) {
            throw new IllegalArgumentException("El parámetro lambda debe ser mayor que 0.");
        }
    }
}