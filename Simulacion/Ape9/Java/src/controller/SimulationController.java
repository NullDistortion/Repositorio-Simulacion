package controller;

import java.util.ArrayList;
import java.util.List;
import model.ExperimentReport;
import model.RunResult;
import model.Scenario;
import model.TargetDistribution;
import service.LCGGenerator;
import service.RejectionSamplingService;
import view.ConsoleView;
import view.PlotView;

public class SimulationController {
    private final Scenario scenario;
    private final List<TargetDistribution> distributions;
    private final LCGGenerator generator;
    private final RejectionSamplingService rejectionService;
    private final ConsoleView consoleView;
    private final PlotView plotView;

    public SimulationController(
            Scenario scenario,
            List<TargetDistribution> distributions,
            LCGGenerator generator,
            RejectionSamplingService rejectionService,
            ConsoleView consoleView,
            PlotView plotView
    ) {
        this.scenario = scenario;
        this.distributions = distributions;
        this.generator = generator;
        this.rejectionService = rejectionService;
        this.consoleView = consoleView;
        this.plotView = plotView;
    }

    public List<ExperimentReport> run() {
        List<ExperimentReport> reports = new ArrayList<>();

        for (TargetDistribution dist : distributions) {
            List<RunResult> runs = new ArrayList<>();
            for (int n : scenario.candidateCounts()) {
                generator.reset();
                runs.add(rejectionService.run(dist, n));
            }
            reports.add(new ExperimentReport(dist, runs));
        }

        consoleView.render(reports);
        plotView.renderAll(reports);
        return reports;
    }
}