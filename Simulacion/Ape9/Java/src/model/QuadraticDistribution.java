package model;

public class QuadraticDistribution implements TargetDistribution {
    @Override
    public String name() {
        return "Actividad Complementaria";
    }

    @Override
    public String formulaLabel() {
        return "f(x) = 3x²";
    }

    @Override
    public double constantM() {
        return 3.0;
    }

    @Override
    public double pdf(double x) {
        return 3.0 * x * x;
    }
}