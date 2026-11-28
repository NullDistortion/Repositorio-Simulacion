from controller.simulation_controller import SimulationController
from model.distributions import LinearDistribution, QuadraticDistribution
from model.scenario import Scenario
from service.lcg_generator import LCGGenerator
from service.rejection_service import RejectionSamplingService
from view.console_view import ConsoleView
from view.plot_view import PlotView


def main() -> None:
    scenario = Scenario()
    distributions = [
        LinearDistribution(),
        QuadraticDistribution(),
    ]
    generator = LCGGenerator(
        seed=scenario.seed,
        a=scenario.lcg_a,
        c=scenario.lcg_c,
        m=scenario.lcg_m,
    )
    rejection_service = RejectionSamplingService(generator)
    console_view = ConsoleView()
    plot_view = PlotView()

    controller = SimulationController(
        scenario=scenario,
        distributions=distributions,
        generator=generator,
        rejection_service=rejection_service,
        console_view=console_view,
        plot_view=plot_view,
    )
    controller.run()


if __name__ == "__main__":
    main()