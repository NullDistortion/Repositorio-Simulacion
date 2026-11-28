package model;

public record ExponentialResult(
        double lambda,
        double[] samples,
        double experimentalMean,
        double experimentalVariance,
        double theoreticalMean,
        double theoreticalVariance,
        double meanErrorPct,
        double varianceErrorPct
) {
}