package model;

public class LinearDistribution implements TargetDistribution {
    @Override
    public String name() {
        return "Actividad Estándar";
    }

    @Override
    public String formulaLabel() {
        return "f(x) = 2x";
    }

    @Override
    public double constantM() {
        return 2.0;
    }

    @Override
    public double pdf(double x) {
        return 2.0 * x;
    }
}