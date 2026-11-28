package model;

public interface TargetDistribution {
    String name();

    String formulaLabel();

    double constantM();

    double pdf(double x);

    default double proposalPdf(double x) {
        return 1.0;
    }

    default double theoreticalEfficiency() {
        return (1.0 / constantM()) * 100.0;
    }
}