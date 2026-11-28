package model;

import java.util.List;

public record SimulationReport(
        UniformResult uniform,
        ExponentialResult baseExponential,
        List<ExponentialResult> lambdaExperiments
) {
}