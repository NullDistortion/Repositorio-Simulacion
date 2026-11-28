class LCGGenerator:
    """Generador Congruencial Lineal: X_{n+1} = (a * X_n + c) mod m."""

    def __init__(self, seed: int, a: int, c: int, m: int) -> None:
        if m <= 1:
            raise ValueError("El módulo m debe ser mayor que 1.")
        if not (0 <= seed < m):
            raise ValueError("La semilla debe estar en [0, m - 1].")
        if not (0 < a < m):
            raise ValueError("El multiplicador a debe estar en (0, m).")
        if not (0 <= c < m):
            raise ValueError("El incremento c debe estar en [0, m - 1].")

        self._initial_seed = seed
        self._state = seed
        self._a = a
        self._c = c
        self._m = m

    def reset(self) -> None:
        self._state = self._initial_seed

    def next_uniform(self) -> float:
        self._state = (self._a * self._state + self._c) % self._m
        return self._state / self._m