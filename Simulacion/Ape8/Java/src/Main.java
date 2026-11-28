import controller.SimulationController;
import model.Scenario;
import service.InverseTransformService;
import service.LCGGenerator;
import service.StatisticsService;
import view.ConsoleView;
import view.PlotView;

public class Main {
    public static void main(String[] args) {
        Scenario scenario = new Scenario();
        LCGGenerator generator = new LCGGenerator(
                scenario.seed(),
                scenario.lcgA(),
                scenario.lcgC(),
                scenario.lcgM()
        );
        InverseTransformService transformService = new InverseTransformService();
        StatisticsService statsService = new StatisticsService();
        ConsoleView consoleView = new ConsoleView();
        PlotView plotView = new PlotView();

        SimulationController controller = new SimulationController(
                scenario,
                generator,
                transformService,
                statsService,
                consoleView,
                plotView
        );
        controller.run();
    }
}