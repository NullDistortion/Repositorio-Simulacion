from model.scenario import Scenario
from model.simulation_result import (
    ExponentialResult,
    SimulationReport,
    UniformResult,
)
from service.generator_service import LCGGenerator
from service.inverse_transform import InverseTransformService
from service.statistics_service import StatisticsService
from view.console_view import ConsoleView
from view.plot_view import PlotView


class SimulationController:
    def __init__(
        self,
        scenario: Scenario,
        generator: LCGGenerator,
        transform_service: InverseTransformService,
        stats_service: StatisticsService,
        console_view: ConsoleView,
        plot_view: PlotView,
    ) -> None:
        self._scenario = scenario
        self._generator = generator
        self._transform = transform_service
        self._stats = stats_service
        self._console = console_view
        self._plots = plot_view

    def _build_exponential_result(self, u, lam: float) -> ExponentialResult:
        samples = self._transform.exponential(u, lam)
        exp_mean = self._stats.sample_mean(samples)
        exp_var = self._stats.sample_variance(samples)
        theo_mean = self._stats.exponential_theoretical_mean(lam)
        theo_var = self._stats.exponential_theoretical_variance(lam)

        return ExponentialResult(
            lam=lam,
            samples=samples,
            experimental_mean=exp_mean,
            experimental_variance=exp_var,
            theoretical_mean=theo_mean,
            theoretical_variance=theo_var,
            mean_error_pct=self._stats.percentage_error(exp_mean, theo_mean),
            variance_error_pct=self._stats.percentage_error(exp_var, theo_var),
        )

    def run(self) -> SimulationReport:
        u = self._generator.generate_uniforms(self._scenario.n)
        uniform_result = UniformResult(
            samples=u,
            experimental_mean=self._stats.sample_mean(u),
            experimental_variance=self._stats.sample_variance(u),
            theoretical_mean=self._stats.uniform_theoretical_mean(),
            theoretical_variance=self._stats.uniform_theoretical_variance(),
        )

        experiments_by_lambda: dict[float, ExponentialResult] = {}
        for lam in self._scenario.lambdas:
            experiments_by_lambda[lam] = self._build_exponential_result(u, lam)

        if self._scenario.base_lambda in experiments_by_lambda:
            base_exp = experiments_by_lambda[self._scenario.base_lambda]
        else:
            base_exp = self._build_exponential_result(u, self._scenario.base_lambda)

        report = SimulationReport(
            uniform=uniform_result,
            base_exponential=base_exp,
            lambda_experiments=list(experiments_by_lambda.values()),
        )
        
        self._console.render(report)
        self._plots.render_all(report, self._stats.exponential_pdf)
        return report