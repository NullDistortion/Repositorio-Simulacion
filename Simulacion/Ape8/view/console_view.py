from model.simulation_result import SimulationReport


class ConsoleView:
    def render(self, report: SimulationReport) -> None:
        u = report.uniform
        base = report.base_exponential

        print("=== 1. VARIABLES ALEATORIAS UNIFORMES U(0, 1) (LCG) ===")
        print(f"Cantidad de datos generados: {u.samples.size}")
        print(
            f"Media    -> Experimental: {u.experimental_mean:.6f} | "
            f"Teórica: {u.theoretical_mean:.6f}"
        )
        print(
            f"Varianza -> Experimental: {u.experimental_variance:.6f} | "
            f"Teórica: {u.theoretical_variance:.6f}"
        )

        print(f"\n=== 2. TRANSFORMADA INVERSA EXPONENCIAL (lambda = {base.lam}) ===")
        print(f"Cantidad de datos generados: {base.samples.size}")
        print("Primeros 10 valores:")
        for idx, val in enumerate(base.samples[:10], start=1):
            print(f"  X[{idx:2d}] = {val:.6f}")

        print(f"\n=== 3. COMPARACIÓN DE ESTADÍSTICAS (lambda = {base.lam}) ===")
        print(
            f"Media    -> Experimental: {base.experimental_mean:.6f} | "
            f"Teórica: {base.theoretical_mean:.6f} | "
            f"Error %: {base.mean_error_pct:.4f}%"
        )
        print(
            f"Varianza -> Experimental: {base.experimental_variance:.6f} | "
            f"Teórica: {base.theoretical_variance:.6f} | "
            f"Error %: {base.variance_error_pct:.4f}%"
        )

        print("\n=== 4. TABLA COMPARATIVA PARA DISTINTOS VALORES DE LAMBDA ===")
        self._print_comparison_table(report)

    @staticmethod
    def _print_comparison_table(report: SimulationReport) -> None:
        columns = [
            ("λ", 5),
            ("Media teo.", 10),
            ("Media exp.", 10),
            ("Err. media", 10),
            ("Var. teo.", 10),
            ("Var. exp.", 10),
            ("Err. var.", 10),
        ]

        border = "+" + "+".join("-" * (width + 2) for _, width in columns) + "+"
        header = "|" + "|".join(f" {title:^{width}} " for title, width in columns) + "|"

        print(border)
        print(header)
        print(border)

        for exp in report.lambda_experiments:
            row = (
                f"| {exp.lam:^5.1f} "
                f"| {exp.theoretical_mean:>10.2f} "
                f"| {exp.experimental_mean:>10.4f} "
                f"| {exp.mean_error_pct:>9.4f}% "
                f"| {exp.theoretical_variance:>10.2f} "
                f"| {exp.experimental_variance:>10.4f} "
                f"| {exp.variance_error_pct:>9.4f}% |"
            )
            print(row)

        print(border)