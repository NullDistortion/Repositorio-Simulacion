package model;

public record UniformResult(
        double[] samples,
        double experimentalMean,
        double experimentalVariance,
        double theoreticalMean,
        double theoreticalVariance
) {
}