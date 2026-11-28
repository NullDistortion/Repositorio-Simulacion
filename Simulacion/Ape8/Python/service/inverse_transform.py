import numpy as np


class InverseTransformService:
    """Aplica X = F^{-1}(U) para distribuciones específicas."""

    @staticmethod
    def exponential(u: np.ndarray, lam: float) -> np.ndarray:
        if lam <= 0:
            raise ValueError("El parámetro lambda debe ser mayor que 0.")
        if u.size == 0:
            raise ValueError("El vector de muestras uniformes está vacío.")
        if np.any((u <= 0.0) | (u >= 1.0)):
            raise ValueError("Todos los valores de U deben estar en el intervalo abierto (0, 1).")

        return -np.log(1.0 - u) / lam