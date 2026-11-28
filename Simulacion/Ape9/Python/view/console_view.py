from model.simulation_result import ExperimentReport


class ConsoleView:
    def render(self, reports: list[ExperimentReport]) -> None:
        for report in reports:
            dist = report.distribution
            print(
                f"\n=== {dist.name.upper()} | {dist.formula_label} | "
                f"M = {dist.constant_m:.0f} | Eficiencia teórica = {dist.theoretical_efficiency:.2f}% ==="
            )
            self._print_table(report)

    @staticmethod
    def _print_table(report: ExperimentReport) -> None:
        columns = [
            ("Candidatos (N)", 14),
            ("Aceptados", 10),
            ("Rechazados", 10),
            ("Eficiencia", 11),
            ("Dif. vs Teo.", 12),
        ]

        border = "+" + "+".join("-" * (width + 2) for _, width in columns) + "+"
        header = "|" + "|".join(f" {title:^{width}} " for title, width in columns) + "|"

        print(border)
        print(header)
        print(border)

        theo = report.distribution.theoretical_efficiency
        for run in report.runs:
            diff = abs(run.efficiency_pct - theo)
            row = (
                f"| {run.n_candidates:>14,d} "
                f"| {run.accepted_count:>10,d} "
                f"| {run.rejected_count:>10,d} "
                f"| {run.efficiency_pct:>10.2f}% "
                f"| {diff:>11.2f}% |"
            )
            print(row)

        print(border)