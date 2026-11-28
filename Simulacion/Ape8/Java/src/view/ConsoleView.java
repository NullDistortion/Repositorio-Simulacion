package view;

import java.util.Locale;
import model.ExponentialResult;
import model.SimulationReport;
import model.UniformResult;

public class ConsoleView {
    public void render(SimulationReport report) {
        UniformResult u = report.uniform();
        ExponentialResult base = report.baseExponential();

        System.out.println("=== 1. VARIABLES ALEATORIAS UNIFORMES U(0, 1) (LCG) ===");
        System.out.printf(Locale.US, "Cantidad de datos generados: %d%n", u.samples().length);
        System.out.printf(
                Locale.US,
                "Media    -> Experimental: %.6f | Teórica: %.6f%n",
                u.experimentalMean(), u.theoreticalMean()
        );
        System.out.printf(
                Locale.US,
                "Varianza -> Experimental: %.6f | Teórica: %.6f%n",
                u.experimentalVariance(), u.theoreticalVariance()
        );

        System.out.printf(Locale.US, "%n=== 2. TRANSFORMADA INVERSA EXPONENCIAL (lambda = %.1f) ===%n", base.lambda());
        System.out.printf(Locale.US, "Cantidad de datos generados: %d%n", base.samples().length);
        System.out.println("Primeros 10 valores:");
        int limit = Math.min(10, base.samples().length);
        for (int i = 0; i < limit; i++) {
            System.out.printf(Locale.US, "  X[%2d] = %.6f%n", i + 1, base.samples()[i]);
        }

        System.out.printf(Locale.US, "%n=== 3. COMPARACIÓN DE ESTADÍSTICAS (lambda = %.1f) ===%n", base.lambda());
        System.out.printf(
                Locale.US,
                "Media    -> Experimental: %.6f | Teórica: %.6f | Error %%: %.4f%%%n",
                base.experimentalMean(), base.theoreticalMean(), base.meanErrorPct()
        );
        System.out.printf(
                Locale.US,
                "Varianza -> Experimental: %.6f | Teórica: %.6f | Error %%: %.4f%%%n",
                base.experimentalVariance(), base.theoreticalVariance(), base.varianceErrorPct()
        );

        System.out.println("\n=== 4. TABLA COMPARATIVA PARA DISTINTOS VALORES DE LAMBDA ===");
        printComparisonTable(report);
    }

    private void printComparisonTable(SimulationReport report) {
        String border = "+-------+------------+------------+------------+------------+------------+------------+";
        String header = "|   λ   | Media teo. | Media exp. | Err. media | Var. teo.  | Var. exp.  | Err. var.  |";

        System.out.println(border);
        System.out.println(header);
        System.out.println(border);

        for (ExponentialResult exp : report.lambdaExperiments()) {
            System.out.printf(
                    Locale.US,
                    "|  %3.1f  | %10.2f | %10.4f | %9.4f%% | %10.2f | %10.4f | %9.4f%% |%n",
                    exp.lambda(),
                    exp.theoreticalMean(),
                    exp.experimentalMean(),
                    exp.meanErrorPct(),
                    exp.theoreticalVariance(),
                    exp.experimentalVariance(),
                    exp.varianceErrorPct()
            );
        }

        System.out.println(border);
    }
}