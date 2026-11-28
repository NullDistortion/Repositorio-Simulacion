from dataclasses import dataclass


@dataclass(frozen=True)
class Scenario:
    candidate_counts: tuple[int, ...] = (1_000, 5_000, 10_000)
    seed: int = 12345
    lcg_a: int = 1664525
    lcg_c: int = 1013904223
    lcg_m: int = 2**32