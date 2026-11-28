package model;

public record RunResult(
        int nCandidates,
        double[] acceptedX,
        double[] acceptedU,
        double[] rejectedX,
        double[] rejectedU,
        double efficiencyPct
) {
    public int acceptedCount() {
        return acceptedX.length;
    }

    public int rejectedCount() {
        return rejectedX.length;
    }
}