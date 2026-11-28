from dataclasses import dataclass


@dataclass(frozen=True)
class Scenario:
    n: int = 10_000
    base_lambda: float = 0.5
    lambdas: tuple[float, ...] = (0.5, 1.0, 2.0)
    seed: int = 12345
    lcg_a: int = 1664525
    lcg_c: int = 1013904223
    lcg_m: int = 2**32