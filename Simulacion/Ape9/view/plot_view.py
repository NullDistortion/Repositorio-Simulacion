import matplotlib.pyplot as plt
import numpy as np
from model.simulation_result import ExperimentReport


class PlotView:
    def render_all(self, reports: list[ExperimentReport]) -> None:
        for report in reports:
            self._plot_experiment(report)
        plt.show()

    @staticmethod
    def _plot_experiment(report: ExperimentReport) -> None:
        dist = report.distribution
        run = max(report.runs, key=lambda r: r.n_candidates)

        x_vals = np.linspace(0.0, 1.0, 400)
        y_vals = dist.pdf(x_vals)
        m = dist.constant_m

        fig, (ax_scatter, ax_hist) = plt.subplots(1, 2, figsize=(13, 5))
        fig.suptitle(
            f"{dist.name} — {dist.formula_label} (N = {run.n_candidates:,}, "
            f"E = {run.efficiency_pct:.2f}% vs E_T = {dist.theoretical_efficiency:.2f}%)"
        )

        ax_scatter.scatter(
            run.rejected_x,
            run.rejected_u * m,
            s=4,
            alpha=0.35,
            color="tab:red",
            label=f"Rechazados ({run.rejected_count:,})",
        )
        ax_scatter.scatter(
            run.accepted_x,
            run.accepted_u * m,
            s=4,
            alpha=0.45,
            color="tab:green",
            label=f"Aceptados ({run.accepted_count:,})",
        )
        ax_scatter.plot(x_vals, y_vals, color="black", linewidth=2, label=dist.formula_label)
        ax_scatter.axhline(m, color="tab:blue", linestyle="--", linewidth=1.5, label=f"M·g(x) = {m:.0f}")
        ax_scatter.set_title("Aceptados vs Rechazados")
        ax_scatter.set_xlabel("x")
        ax_scatter.set_ylabel("M · U")
        ax_scatter.set_xlim(0.0, 1.0)
        ax_scatter.set_ylim(0.0, m * 1.05)
        ax_scatter.legend(loc="upper left")
        ax_scatter.grid(alpha=0.3)

        ax_hist.hist(
            run.accepted_x,
            bins=30,
            range=(0.0, 1.0),
            density=True,
            alpha=0.65,
            edgecolor="black",
            color="tab:blue",
            label="Histograma empírico (aceptados)",
        )
        ax_hist.plot(x_vals, y_vals, color="red", linewidth=2, label=f"Curva teórica {dist.formula_label}")
        ax_hist.set_title("Distribución Empírica vs Teórica")
        ax_hist.set_xlabel("x")
        ax_hist.set_ylabel("Densidad")
        ax_hist.set_xlim(0.0, 1.0)
        ax_hist.legend(loc="upper left")
        ax_hist.grid(alpha=0.3)

        fig.tight_layout()