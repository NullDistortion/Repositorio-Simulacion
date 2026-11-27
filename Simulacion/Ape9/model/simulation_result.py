from dataclasses import dataclass
import numpy as np
from model.distributions import TargetDistribution


@dataclass(frozen=True)
class RunResult:
    n_candidates: int
    accepted_x: np.ndarray
    accepted_u: np.ndarray
    rejected_x: np.ndarray
    rejected_u: np.ndarray
    efficiency_pct: float

    @property
    def accepted_count(self) -> int:
        return int(self.accepted_x.size)

    @property
    def rejected_count(self) -> int:
        return int(self.rejected_x.size)


@dataclass(frozen=True)
class ExperimentReport:
    distribution: TargetDistribution
    runs: list[RunResult]