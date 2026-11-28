import numpy as np


class StatisticsService:
    @staticmethod
    def sample_mean(data: np.ndarray) -> float:
        return float(np.mean(data))

    @staticmethod
    def sample_variance(data: np.ndarray) -> float:
        return float(np.var(data, ddof=1))

    @staticmethod
    def uniform_theoretical_mean() -> float:
        return 0.5

    @staticmethod
    def uniform_theoretical_variance() -> float:
        return 1.0 / 12.0

    @staticmethod
    def exponential_theoretical_mean(lam: float) -> float:
        if lam <= 0:
            raise ValueError("El parámetro lambda debe ser mayor que 0.")
        return 1.0 / lam

    @staticmethod
    def exponential_theoretical_variance(lam: float) -> float:
        if lam <= 0:
            raise ValueError("El parámetro lambda debe ser mayor que 0.")
        return 1.0 / (lam ** 2)

    @staticmethod
    def percentage_error(experimental: float, theoretical: float) -> float:
        if theoretical == 0:
            raise ValueError("El valor teórico no puede ser cero.")
        return abs(experimental - theoretical) / abs(theoretical) * 100.0

    @staticmethod
    def exponential_pdf(x: np.ndarray, lam: float) -> np.ndarray:
        if lam <= 0:
            raise ValueError("El parámetro lambda debe ser mayor que 0.")
        return lam * np.exp(-lam * x)