package view;

import java.util.List;
import java.util.Locale;
import model.ExperimentReport;
import model.RunResult;
import model.TargetDistribution;

public class ConsoleView {
    public void render(List<ExperimentReport> reports) {
        for (ExperimentReport report : reports) {
            TargetDistribution dist = report.distribution();
            System.out.printf(
                    Locale.US,
                    "%n=== %s | %s | M = %.0f | Eficiencia teórica = %.2f%% ===%n",
                    dist.name().toUpperCase(Locale.ROOT),
                    dist.formulaLabel(),
                    dist.constantM(),
                    dist.theoreticalEfficiency()
            );
            printTable(report);
        }
    }

    private void printTable(ExperimentReport report) {
        String border = "+----------------+------------+------------+-------------+--------------+";
        String header = "| Candidatos (N) | Aceptados  | Rechazados | Eficiencia  | Dif. vs Teo. |";

        System.out.println(border);
        System.out.println(header);
        System.out.println(border);

        double theo = report.distribution().theoreticalEfficiency();
        for (RunResult run : report.runs()) {
            double diff = Math.abs(run.efficiencyPct() - theo);
            System.out.printf(
                    Locale.US,
                    "| %,14d | %,10d | %,10d | %10.2f%% | %11.2f%% |%n",
                    run.nCandidates(),
                    run.acceptedCount(),
                    run.rejectedCount(),
                    run.efficiencyPct(),
                    diff
            );
        }

        System.out.println(border);
    }
}