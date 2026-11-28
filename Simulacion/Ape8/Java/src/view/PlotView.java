package view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Stroke;
import java.awt.geom.Path2D;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.function.DoubleBinaryOperator;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import model.ExponentialResult;
import model.SimulationReport;
import model.UniformResult;

public class PlotView {
    public void renderAll(SimulationReport report, DoubleBinaryOperator pdfFunc) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Práctica 08 - Método de Transformada Inversa");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            JTabbedPane tabs = new JTabbedPane();
            tabs.addTab("Uniforme U(0, 1)", new UniformPanel(report.uniform()));
            tabs.addTab(
                    String.format(Locale.US, "Exponencial (λ = %.1f)", report.baseExponential().lambda()),
                    new ExponentialPanel(report.baseExponential(), pdfFunc)
            );
            tabs.addTab(
                    "Comparación λ",
                    new ComparisonPanel(report.lambdaExperiments(), pdfFunc)
            );

            frame.add(tabs);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }

    private abstract static class BaseChartPanel extends JPanel {
        protected static final int PAD_LEFT = 70;
        protected static final int PAD_RIGHT = 30;
        protected static final int PAD_TOP = 45;
        protected static final int PAD_BOTTOM = 55;

        protected BaseChartPanel() {
            setPreferredSize(new Dimension(860, 520));
            setBackground(Color.WHITE);
        }

        protected double[] computeDensityHistogram(double[] samples, int bins, double xMin, double xMax) {
            double[] counts = new double[bins];
            double binWidth = (xMax - xMin) / bins;
            for (double v : samples) {
                if (v >= xMin && v <= xMax) {
                    int idx = (int) Math.floor((v - xMin) / binWidth);
                    if (idx == bins) {
                        idx = bins - 1;
                    }
                    counts[idx]++;
                }
            }
            double scale = samples.length * binWidth;
            for (int i = 0; i < bins; i++) {
                counts[i] /= scale;
            }
            return counts;
        }

        protected double percentile(double[] samples, double p) {
            double[] copy = samples.clone();
            Arrays.sort(copy);
            int idx = Math.min(copy.length - 1, (int) Math.floor((p / 100.0) * copy.length));
            return copy[idx];
        }

        protected void drawAxesAndGrid(
                Graphics2D g2, String title, String xLabel, String yLabel,
                double xMin, double xMax, double yMax
        ) {
            int plotW = getWidth() - PAD_LEFT - PAD_RIGHT;
            int plotH = getHeight() - PAD_TOP - PAD_BOTTOM;

            g2.setFont(new Font("SansSerif", Font.BOLD, 15));
            g2.setColor(Color.BLACK);
            int titleW = g2.getFontMetrics().stringWidth(title);
            g2.drawString(title, (getWidth() - titleW) / 2, 26);

            g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
            int ticks = 5;
            for (int i = 0; i <= ticks; i++) {
                double frac = (double) i / ticks;
                int x = PAD_LEFT + (int) Math.round(frac * plotW);
                int y = PAD_TOP + plotH - (int) Math.round(frac * plotH);

                g2.setColor(new Color(230, 230, 230));
                g2.drawLine(x, PAD_TOP, x, PAD_TOP + plotH);
                g2.drawLine(PAD_LEFT, y, PAD_LEFT + plotW, y);

                g2.setColor(Color.DARK_GRAY);
                String xTick = String.format(Locale.US, "%.2f", xMin + frac * (xMax - xMin));
                g2.drawString(xTick, x - g2.getFontMetrics().stringWidth(xTick) / 2, PAD_TOP + plotH + 18);

                String yTick = String.format(Locale.US, "%.2f", frac * yMax);
                g2.drawString(yTick, PAD_LEFT - g2.getFontMetrics().stringWidth(yTick) - 8, y + 4);
            }

            g2.setColor(Color.BLACK);
            g2.drawRect(PAD_LEFT, PAD_TOP, plotW, plotH);

            g2.setFont(new Font("SansSerif", Font.BOLD, 12));
            g2.drawString(xLabel, PAD_LEFT + plotW / 2 - 15, getHeight() - 14);
            g2.drawString(yLabel, 12, PAD_TOP + plotH / 2);
        }

        protected void drawBars(
                Graphics2D g2, double[] densities, double yMax, Color fill, Color border
        ) {
            int plotW = getWidth() - PAD_LEFT - PAD_RIGHT;
            int plotH = getHeight() - PAD_TOP - PAD_BOTTOM;
            double barW = (double) plotW / densities.length;

            for (int i = 0; i < densities.length; i++) {
                int x0 = PAD_LEFT + (int) Math.round(i * barW);
                int x1 = PAD_LEFT + (int) Math.round((i + 1) * barW);
                int h = (int) Math.round((densities[i] / yMax) * plotH);
                int y0 = PAD_TOP + plotH - h;

                g2.setColor(fill);
                g2.fillRect(x0, y0, Math.max(1, x1 - x0), h);
                if (border != null) {
                    g2.setColor(border);
                    g2.drawRect(x0, y0, Math.max(1, x1 - x0), h);
                }
            }
        }

        protected void drawLegend(Graphics2D g2, String[] labels, Color[] colors) {
            g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
            int maxW = 0;
            for (String label : labels) {
                maxW = Math.max(maxW, g2.getFontMetrics().stringWidth(label));
            }
            int boxW = maxW + 40;
            int boxH = labels.length * 20 + 12;
            int bx = getWidth() - PAD_RIGHT - boxW - 10;
            int by = PAD_TOP + 10;

            g2.setColor(new Color(255, 255, 255, 225));
            g2.fillRect(bx, by, boxW, boxH);
            g2.setColor(Color.GRAY);
            g2.drawRect(bx, by, boxW, boxH);

            for (int i = 0; i < labels.length; i++) {
                int ly = by + 18 + i * 20;
                g2.setColor(colors[i]);
                g2.fillRect(bx + 10, ly - 9, 14, 10);
                g2.setColor(Color.BLACK);
                g2.drawString(labels[i], bx + 30, ly);
            }
        }
    }

    private static class UniformPanel extends BaseChartPanel {
        private final UniformResult uniform;

        UniformPanel(UniformResult uniform) {
            this.uniform = uniform;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            double[] densities = computeDensityHistogram(uniform.samples(), 30, 0.0, 1.0);
            double yMax = 1.0;
            for (double d : densities) {
                yMax = Math.max(yMax, d);
            }
            yMax *= 1.15;

            drawAxesAndGrid(g2, "Distribución Uniforme U(0, 1) generada con LCG", "u", "Densidad", 0.0, 1.0, yMax);
            drawBars(g2, densities, yMax, new Color(66, 133, 244, 170), Color.BLACK);

            int plotW = getWidth() - PAD_LEFT - PAD_RIGHT;
            int plotH = getHeight() - PAD_TOP - PAD_BOTTOM;
            int yLine = PAD_TOP + plotH - (int) Math.round((1.0 / yMax) * plotH);

            Stroke prev = g2.getStroke();
            g2.setColor(Color.RED);
            g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{8, 5}, 0));
            g2.drawLine(PAD_LEFT, yLine, PAD_LEFT + plotW, yLine);
            g2.setStroke(prev);

            drawLegend(
                    g2,
                    new String[]{"Muestra empírica U(0,1)", "Densidad teórica f(u) = 1"},
                    new Color[]{new Color(66, 133, 244), Color.RED}
            );
        }
    }

    private static class ExponentialPanel extends BaseChartPanel {
        private final ExponentialResult result;
        private final DoubleBinaryOperator pdfFunc;

        ExponentialPanel(ExponentialResult result, DoubleBinaryOperator pdfFunc) {
            this.result = result;
            this.pdfFunc = pdfFunc;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            double xMax = percentile(result.samples(), 99.5);
            double[] densities = computeDensityHistogram(result.samples(), 50, 0.0, xMax);
            double yMax = pdfFunc.applyAsDouble(0.0, result.lambda());
            for (double d : densities) {
                yMax = Math.max(yMax, d);
            }
            yMax *= 1.1;

            String title = String.format(
                    Locale.US,
                    "Distribución Exponencial: Empírica vs Teórica (λ = %.1f)",
                    result.lambda()
            );
            drawAxesAndGrid(g2, title, "x", "Densidad", 0.0, xMax, yMax);
            drawBars(g2, densities, yMax, new Color(66, 133, 244, 155), Color.BLACK);

            drawCurve(g2, xMax, yMax, result.lambda(), Color.RED, false);
            drawLegend(
                    g2,
                    new String[]{
                            String.format(Locale.US, "Histograma empírico (λ = %.1f)", result.lambda()),
                            String.format(Locale.US, "Densidad teórica f(x) = %.1fe^(-%.1fx)", result.lambda(), result.lambda())
                    },
                    new Color[]{new Color(66, 133, 244), Color.RED}
            );
        }

        private void drawCurve(Graphics2D g2, double xMax, double yMax, double lambda, Color color, boolean dashed) {
            int plotW = getWidth() - PAD_LEFT - PAD_RIGHT;
            int plotH = getHeight() - PAD_TOP - PAD_BOTTOM;
            Path2D path = new Path2D.Double();
            int points = 300;
            for (int i = 0; i <= points; i++) {
                double x = xMax * i / points;
                double y = pdfFunc.applyAsDouble(x, lambda);
                double px = PAD_LEFT + (x / xMax) * plotW;
                double py = PAD_TOP + plotH - (y / yMax) * plotH;
                if (i == 0) {
                    path.moveTo(px, py);
                } else {
                    path.lineTo(px, py);
                }
            }
            Stroke prev = g2.getStroke();
            g2.setColor(color);
            g2.setStroke(dashed
                    ? new BasicStroke(2.0f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{7, 5}, 0)
                    : new BasicStroke(2.2f));
            g2.draw(path);
            g2.setStroke(prev);
        }
    }

    private static class ComparisonPanel extends BaseChartPanel {
        private final List<ExponentialResult> experiments;
        private final DoubleBinaryOperator pdfFunc;

        ComparisonPanel(List<ExponentialResult> experiments, DoubleBinaryOperator pdfFunc) {
            this.experiments = experiments;
            this.pdfFunc = pdfFunc;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            double xMax = 0.0;
            for (ExponentialResult exp : experiments) {
                xMax = Math.max(xMax, percentile(exp.samples(), 99.5));
            }

            double yMax = 0.0;
            double[][] allDensities = new double[experiments.size()][];
            for (int i = 0; i < experiments.size(); i++) {
                ExponentialResult exp = experiments.get(i);
                allDensities[i] = computeDensityHistogram(exp.samples(), 50, 0.0, xMax);
                yMax = Math.max(yMax, pdfFunc.applyAsDouble(0.0, exp.lambda()));
                for (double d : allDensities[i]) {
                    yMax = Math.max(yMax, d);
                }
            }
            yMax *= 1.1;

            drawAxesAndGrid(g2, "Comparación de Distribuciones Exponenciales según λ", "x", "Densidad", 0.0, xMax, yMax);

            Color[] palette = {
                    new Color(31, 119, 180),
                    new Color(255, 127, 14),
                    new Color(44, 160, 44),
                    new Color(214, 39, 40)
            };

            String[] labels = new String[experiments.size()];
            Color[] legendColors = new Color[experiments.size()];

            int plotW = getWidth() - PAD_LEFT - PAD_RIGHT;
            int plotH = getHeight() - PAD_TOP - PAD_BOTTOM;

            for (int i = 0; i < experiments.size(); i++) {
                ExponentialResult exp = experiments.get(i);
                Color base = palette[i % palette.length];
                Color fill = new Color(base.getRed(), base.getGreen(), base.getBlue(), 80);

                drawBars(g2, allDensities[i], yMax, fill, null);

                Path2D path = new Path2D.Double();
                int points = 300;
                for (int p = 0; p <= points; p++) {
                    double x = xMax * p / points;
                    double y = pdfFunc.applyAsDouble(x, exp.lambda());
                    double px = PAD_LEFT + (x / xMax) * plotW;
                    double py = PAD_TOP + plotH - (y / yMax) * plotH;
                    if (p == 0) {
                        path.moveTo(px, py);
                    } else {
                        path.lineTo(px, py);
                    }
                }
                Stroke prev = g2.getStroke();
                g2.setColor(base);
                g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{7, 5}, 0));
                g2.draw(path);
                g2.setStroke(prev);

                labels[i] = String.format(Locale.US, "λ = %.1f (empírica y teórica)", exp.lambda());
                legendColors[i] = base;
            }

            drawLegend(g2, labels, legendColors);
        }
    }
}