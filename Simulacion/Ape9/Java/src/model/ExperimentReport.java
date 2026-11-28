package model;

import java.util.List;

public record ExperimentReport(
        TargetDistribution distribution,
        List<RunResult> runs
) {
}