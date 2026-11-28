import numpy as np


class LCGGenerator:
    """Generador Congruencial Lineal: X_{n+1} = (a * X_n + c) mod m."""

    def __init__(self, seed: int, a: int, c: int, m: int) -> None:
        if m <= 1:
            raise ValueError("El módulo m debe ser mayor que 1.")
        if not (0 <= seed < m):
            raise ValueError("La semilla debe estar en el rango [0, m - 1].")
        if not (0 < a < m):
            raise ValueError("El multiplicador a debe estar en (0, m).")
        if not (0 <= c < m):
            raise ValueError("El incremento c debe estar en [0, m - 1].")

        self._state = seed
        self._a = a
        self._c = c
        self._m = m

    def next_uniform(self) -> float:
        while True:
            self._state = (self._a * self._state + self._c) % self._m
            if self._state != 0:
                return self._state / self._m

    def generate_uniforms(self, n: int) -> np.ndarray:
        if n <= 0:
            raise ValueError("La cantidad de muestras N debe ser mayor que 0.")

        u = np.empty(n, dtype=np.float64)
        for i in range(n):
            u[i] = self.next_uniform()
        return u