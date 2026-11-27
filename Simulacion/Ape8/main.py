from controller.simulation_controller import SimulationController
from model.scenario import Scenario
from service.generator_service import LCGGenerator
from service.inverse_transform import InverseTransformService
from service.statistics_service import StatisticsService
from view.console_view import ConsoleView
from view.plot_view import PlotView


def main() -> None:
    scenario = Scenario()
    generator = LCGGenerator(
        seed=scenario.seed,
        a=scenario.lcg_a,
        c=scenario.lcg_c,
        m=scenario.lcg_m,
    )
    transform_service = InverseTransformService()
    stats_service = StatisticsService()
    console_view = ConsoleView()
    plot_view = PlotView()

    controller = SimulationController(
        scenario=scenario,
        generator=generator,
        transform_service=transform_service,
        stats_service=stats_service,
        console_view=console_view,
        plot_view=plot_view,
    )
    controller.run()


if __name__ == "__main__":
    main()