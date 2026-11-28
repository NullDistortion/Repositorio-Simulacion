from typing import Callable
import matplotlib.pyplot as plt
import numpy as np
from model.simulation_result import ExponentialResult, SimulationReport, UniformResult


class PlotView:
    def render_all(
        self,
        report: SimulationReport,
        pdf_func: Callable[[np.ndarray, float], np.ndarray],
    ) -> None:
        self._plot_uniform_histogram(report.uniform)
        self._plot_exponential_vs_theoretical(report.base_exponential, pdf_func)
        self._plot_lambda_comparison(report.lambda_experiments, pdf_func)
        plt.show()

    @staticmethod
    def _plot_uniform_histogram(uniform: UniformResult) -> None:
        fig, ax = plt.subplots(figsize=(8, 5))
        ax.hist(
            uniform.samples,
            bins=30,
            density=True,
            alpha=0.7,
            edgecolor="black",
            label="Muestra empírica U(0,1)",
        )
        ax.axhline(1.0, color="red", linestyle="--", linewidth=2, label="Densidad teórica f(u) = 1")
        ax.set_title("Distribución Uniforme U(0, 1) generada con LCG")
        ax.set_xlabel("u")
        ax.set_ylabel("Densidad")
        ax.set_xlim(0.0, 1.0)
        ax.legend()
        ax.grid(alpha=0.3)
        fig.tight_layout()

    @staticmethod
    def _plot_exponential_vs_theoretical(
        exp_result: ExponentialResult,
        pdf_func: Callable[[np.ndarray, float], np.ndarray],
    ) -> None:
        fig, ax = plt.subplots(figsize=(8, 5))
        x_max = float(np.percentile(exp_result.samples, 99.5))
        x_vals = np.linspace(0.0, x_max, 400)
        y_theoretical = pdf_func(x_vals, exp_result.lam)

        ax.hist(
            exp_result.samples,
            bins=50,
            range=(0.0, x_max),
            density=True,
            alpha=0.65,
            edgecolor="black",
            label=f"Histograma empírico (λ = {exp_result.lam})",
        )
        ax.plot(
            x_vals,
            y_theoretical,
            color="red",
            linewidth=2,
            label=f"Densidad teórica f(x) = {exp_result.lam}e^(-{exp_result.lam}x)",
        )
        ax.set_title(f"Distribución Exponencial: Empírica vs Teórica (λ = {exp_result.lam})")
        ax.set_xlabel("x")
        ax.set_ylabel("Densidad")
        ax.legend()
        ax.grid(alpha=0.3)
        fig.tight_layout()

    @staticmethod
    def _plot_lambda_comparison(
        experiments: list[ExponentialResult],
        pdf_func: Callable[[np.ndarray, float], np.ndarray],
    ) -> None:
        fig, ax = plt.subplots(figsize=(9, 5))
        x_max = max(float(np.percentile(exp.samples, 99.5)) for exp in experiments)
        x_vals = np.linspace(0.0, x_max, 400)
        colors = ["tab:blue", "tab:orange", "tab:green", "tab:red", "tab:purple"]

        for idx, exp in enumerate(experiments):
            color = colors[idx % len(colors)]
            ax.hist(
                exp.samples,
                bins=50,
                range=(0.0, x_max),
                density=True,
                alpha=0.35,
                color=color,
                label=f"Empírica λ = {exp.lam}",
            )
            ax.plot(
                x_vals,
                pdf_func(x_vals, exp.lam),
                color=color,
                linewidth=2,
                linestyle="--",
                label=f"Teórica λ = {exp.lam}",
            )

        ax.set_title("Comparación de Distribuciones Exponenciales según λ")
        ax.set_xlabel("x")
        ax.set_ylabel("Densidad")
        ax.set_xlim(0.0, x_max)
        ax.legend()
        ax.grid(alpha=0.3)
        fig.tight_layout()