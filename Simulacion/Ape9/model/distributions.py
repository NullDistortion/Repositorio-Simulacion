from abc import ABC, abstractmethod
import numpy as np


class TargetDistribution(ABC):

    @property
    @abstractmethod
    def name(self) -> str:
        pass

    @property
    @abstractmethod
    def formula_label(self) -> str:
        pass

    @property
    @abstractmethod
    def constant_m(self) -> float:
        pass

    @property
    def theoretical_efficiency(self) -> float:
        return (1.0 / self.constant_m) * 100.0

    @abstractmethod
    def pdf(self, x: np.ndarray | float) -> np.ndarray | float:
        pass

    @staticmethod
    def proposal_pdf(x: np.ndarray | float) -> np.ndarray | float:
        if isinstance(x, np.ndarray):
            return np.ones_like(x, dtype=np.float64)
        return 1.0


class LinearDistribution(TargetDistribution):

    @property
    def name(self) -> str:
        return "Actividad Estándar"

    @property
    def formula_label(self) -> str:
        return "f(x) = 2x"

    @property
    def constant_m(self) -> float:
        return 2.0

    def pdf(self, x: np.ndarray | float) -> np.ndarray | float:
        return 2.0 * x


class QuadraticDistribution(TargetDistribution):

    @property
    def name(self) -> str:
        return "Actividad Complementaria"

    @property
    def formula_label(self) -> str:
        return "f(x) = 3x²"

    @property
    def constant_m(self) -> float:
        return 3.0

    def pdf(self, x: np.ndarray | float) -> np.ndarray | float:
        return 3.0 * (x ** 2)