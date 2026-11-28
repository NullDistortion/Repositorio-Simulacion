import numpy as np
from model.distributions import TargetDistribution
from model.simulation_result import RunResult
from service.lcg_generator import LCGGenerator


class RejectionSamplingService:

    def __init__(self, generator: LCGGenerator) -> None:
        self._generator = generator

    def run(self, distribution: TargetDistribution, n_candidates: int) -> RunResult:
        if n_candidates <= 0:
            raise ValueError("El número de candidatos N debe ser mayor que 0.")

        accepted_x: list[float] = []
        accepted_u: list[float] = []
        rejected_x: list[float] = []
        rejected_u: list[float] = []

        m = distribution.constant_m

        for _ in range(n_candidates):
            x = self._generator.next_uniform()
            u = self._generator.next_uniform()

            fx = float(distribution.pdf(x))
            gx = float(distribution.proposal_pdf(x))
            r = fx / (m * gx)

            if u <= r:
                accepted_x.append(x)
                accepted_u.append(u)
            else:
                rejected_x.append(x)
                rejected_u.append(u)

        efficiency_pct = (len(accepted_x) / n_candidates) * 100.0

        return RunResult(
            n_candidates=n_candidates,
            accepted_x=np.array(accepted_x, dtype=np.float64),
            accepted_u=np.array(accepted_u, dtype=np.float64),
            rejected_x=np.array(rejected_x, dtype=np.float64),
            rejected_u=np.array(rejected_u, dtype=np.float64),
            efficiency_pct=efficiency_pct,
        )