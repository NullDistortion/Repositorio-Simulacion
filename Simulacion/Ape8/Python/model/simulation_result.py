from dataclasses import dataclass
import numpy as np


@dataclass(frozen=True)
class UniformResult:
    samples: np.ndarray
    experimental_mean: float
    experimental_variance: float
    theoretical_mean: float
    theoretical_variance: float


@dataclass(frozen=True)
class ExponentialResult:
    lam: float
    samples: np.ndarray
    experimental_mean: float
    experimental_variance: float
    theoretical_mean: float
    theoretical_variance: float
    mean_error_pct: float
    variance_error_pct: float


@dataclass(frozen=True)
class SimulationReport:
    uniform: UniformResult
    base_exponential: ExponentialResult
    lambda_experiments: list[ExponentialResult]