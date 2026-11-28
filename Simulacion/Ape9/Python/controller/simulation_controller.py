from model.distributions import TargetDistribution
from model.scenario import Scenario
from model.simulation_result import ExperimentReport
from service.lcg_generator import LCGGenerator
from service.rejection_service import RejectionSamplingService
from view.console_view import ConsoleView
from view.plot_view import PlotView


class SimulationController:
    def __init__(
        self,
        scenario: Scenario,
        distributions: list[TargetDistribution],
        generator: LCGGenerator,
        rejection_service: RejectionSamplingService,
        console_view: ConsoleView,
        plot_view: PlotView,
    ) -> None:
        self._scenario = scenario
        self._distributions = distributions
        self._generator = generator
        self._service = rejection_service
        self._console = console_view
        self._plots = plot_view

    def run(self) -> list[ExperimentReport]:
        reports: list[ExperimentReport] = []

        for dist in self._distributions:
            runs = []
            for n in self._scenario.candidate_counts:
                self._generator.reset()
                runs.append(self._service.run(dist, n))
            reports.append(ExperimentReport(distribution=dist, runs=runs))

        self._console.render(reports)
        self._plots.render_all(reports)
        return reports