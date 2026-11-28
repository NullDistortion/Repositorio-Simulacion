package controller;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import model.ExponentialResult;
import model.Scenario;
import model.SimulationReport;
import model.UniformResult;
import service.InverseTransformService;
import service.LCGGenerator;
import service.StatisticsService;
import view.ConsoleView;
import view.PlotView;

public class SimulationController {
    private final Scenario scenario;
    private final LCGGenerator generator;
    private final InverseTransformService transformService;
    private final StatisticsService statsService;
    private final ConsoleView consoleView;
    private final PlotView plotView;

    public SimulationController(
            Scenario scenario,
            LCGGenerator generator,
            InverseTransformService transformService,
            StatisticsService statsService,
            ConsoleView consoleView,
            PlotView plotView
    ) {
        this.scenario = scenario;
        this.generator = generator;
        this.transformService = transformService;
        this.statsService = statsService;
        this.consoleView = consoleView;
        this.plotView = plotView;
    }

    private ExponentialResult buildExponentialResult(double[] u, double lambda) {
        double[] samples = transformService.exponential(u, lambda);
        double expMean = statsService.sampleMean(samples);
        double expVar = statsService.sampleVariance(samples);
        double theoMean = statsService.exponentialTheoreticalMean(lambda);
        double theoVar = statsService.exponentialTheoreticalVariance(lambda);

        return new ExponentialResult(
                lambda,
                samples,
                expMean,
                expVar,
                theoMean,
                theoVar,
                statsService.percentageError(expMean, theoMean),
                statsService.percentageError(expVar, theoVar)
        );
    }

    public SimulationReport run() {
        double[] u = generator.generateUniforms(scenario.n());
        UniformResult uniformResult = new UniformResult(
                u,
                statsService.sampleMean(u),
                statsService.sampleVariance(u),
                statsService.uniformTheoreticalMean(),
                statsService.uniformTheoreticalVariance()
        );

        Map<Double, ExponentialResult> experimentsByLambda = new LinkedHashMap<>();
        for (double lam : scenario.lambdas()) {
            experimentsByLambda.put(lam, buildExponentialResult(u, lam));
        }

        ExponentialResult baseExp = experimentsByLambda.containsKey(scenario.baseLambda())
                ? experimentsByLambda.get(scenario.baseLambda())
                : buildExponentialResult(u, scenario.baseLambda());

        SimulationReport report = new SimulationReport(
                uniformResult,
                baseExp,
                new ArrayList<>(experimentsByLambda.values())
        );

        consoleView.render(report);
        plotView.renderAll(report, statsService::exponentialPdf);
        return report;
    }
}