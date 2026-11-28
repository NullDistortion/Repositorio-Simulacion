import controller.SimulationController;
import java.util.List;
import model.LinearDistribution;
import model.QuadraticDistribution;
import model.Scenario;
import model.TargetDistribution;
import service.LCGGenerator;
import service.RejectionSamplingService;
import view.ConsoleView;
import view.PlotView;

public class Main {
    public static void main(String[] args) {
        Scenario scenario = new Scenario();
        List<TargetDistribution> distributions = List.of(
                new LinearDistribution(),
                new QuadraticDistribution()
        );
        LCGGenerator generator = new LCGGenerator(
                scenario.seed(),
                scenario.lcgA(),
                scenario.lcgC(),
                scenario.lcgM()
        );
        RejectionSamplingService rejectionService = new RejectionSamplingService(generator);
        ConsoleView consoleView = new ConsoleView();
        PlotView plotView = new PlotView();

        SimulationController controller = new SimulationController(
                scenario,
                distributions,
                generator,
                rejectionService,
                consoleView,
                plotView
        );
        controller.run();
    }
}