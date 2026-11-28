package view;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.Stroke;
import java.awt.geom.Path2D;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import model.ExperimentReport;
import model.RunResult;
import model.TargetDistribution;

public class PlotView {
    public void renderAll(List<ExperimentReport> reports) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Práctica 09 - Método de Aceptación-Rechazo de Von Neumann");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            JTabbedPane tabs = new JTabbedPane();
            for (ExperimentReport report : reports) {
                TargetDistribution dist = report.distribution();
                RunResult maxRun = report.runs().stream()
                        .max(Comparator.comparingInt(RunResult::nCandidates))
                        .orElseThrow();

                JPanel container = new JPanel(new BorderLayout(8, 8));
                container.setBackground(Color.WHITE);

                String summary = String.format(
                        Locale.US,
                        "%s — %s (N = %,d, E = %.2f%% vs E_T = %.2f%%)",
                        dist.name(),
                        dist.formulaLabel(),
                        maxRun.nCandidates(),
                        maxRun.efficiencyPct(),
                        dist.theoreticalEfficiency()
                );
                JLabel titleLabel = new JLabel(summary, SwingConstants.CENTER);
                titleLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
                titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 8, 2, 8));

                JPanel chartsRow = new JPanel(new GridLayout(1, 2, 10, 0));
                chartsRow.setBackground(Color.WHITE);
                chartsRow.add(new ScatterPanel(dist, maxRun));
                chartsRow.add(new HistogramPanel(dist, maxRun));

                container.add(titleLabel, BorderLayout.NORTH);
                container.add(chartsRow, BorderLayout.CENTER);
                tabs.addTab(dist.name() + " (" + dist.formulaLabel() + ")", container);
            }

            frame.add(tabs);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }

    private abstract static class BaseChartPanel extends JPanel {
        protected static final int PAD_LEFT = 65;
        protected static final int PAD_RIGHT = 25;
        protected static final int PAD_TOP = 40;
        protected static final int PAD_BOTTOM = 50;

        protected BaseChartPanel() {
            setPreferredSize(new Dimension(560, 460));
            setBackground(Color.WHITE);
        }

        protected void drawAxesAndGrid(
                Graphics2D g2, String title, String xLabel, String yLabel,
                double xMin, double xMax, double yMax
        ) {
            int plotW = getWidth() - PAD_LEFT - PAD_RIGHT;
            int plotH = getHeight() - PAD_TOP - PAD_BOTTOM;

            g2.setFont(new Font("SansSerif", Font.BOLD, 14));
            g2.setColor(Color.BLACK);
            int titleW = g2.getFontMetrics().stringWidth(title);
            g2.drawString(title, (getWidth() - titleW) / 2, 24);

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
                g2.drawString(xTick, x - g2.getFontMetrics().stringWidth(xTick) / 2, PAD_TOP + plotH + 17);

                String yTick = String.format(Locale.US, "%.2f", frac * yMax);
                g2.drawString(yTick, PAD_LEFT - g2.getFontMetrics().stringWidth(yTick) - 8, y + 4);
            }

            g2.setColor(Color.BLACK);
            g2.drawRect(PAD_LEFT, PAD_TOP, plotW, plotH);

            g2.setFont(new Font("SansSerif", Font.BOLD, 12));
            g2.drawString(xLabel, PAD_LEFT + plotW / 2 - 10, getHeight() - 12);
            g2.drawString(yLabel, 10, PAD_TOP + plotH / 2);
        }

        protected void drawPdfCurve(Graphics2D g2, TargetDistribution dist, double yMax, Color color) {
            int plotW = getWidth() - PAD_LEFT - PAD_RIGHT;
            int plotH = getHeight() - PAD_TOP - PAD_BOTTOM;
            Path2D path = new Path2D.Double();
            int points = 300;

            for (int i = 0; i <= points; i++) {
                double x = (double) i / points;
                double y = dist.pdf(x);
                double px = PAD_LEFT + x * plotW;
                double py = PAD_TOP + plotH - (y / yMax) * plotH;
                if (i == 0) {
                    path.moveTo(px, py);
                } else {
                    path.lineTo(px, py);
                }
            }

            Stroke prev = g2.getStroke();
            g2.setColor(color);
            g2.setStroke(new BasicStroke(2.2f));
            g2.draw(path);
            g2.setStroke(prev);
        }

        protected void drawLegendTopLeft(Graphics2D g2, String[] labels, Color[] colors) {
            g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
            int maxW = 0;
            for (String label : labels) {
                maxW = Math.max(maxW, g2.getFontMetrics().stringWidth(label));
            }
            int boxW = maxW + 34;
            int boxH = labels.length * 18 + 10;
            int bx = PAD_LEFT + 10;
            int by = PAD_TOP + 10;

            g2.setColor(new Color(255, 255, 255, 225));
            g2.fillRect(bx, by, boxW, boxH);
            g2.setColor(Color.GRAY);
            g2.drawRect(bx, by, boxW, boxH);

            for (int i = 0; i < labels.length; i++) {
                int ly = by + 16 + i * 18;
                g2.setColor(colors[i]);
                g2.fillRect(bx + 8, ly - 8, 12, 9);
                g2.setColor(Color.BLACK);
                g2.drawString(labels[i], bx + 26, ly);
            }
        }
    }

    private static class ScatterPanel extends BaseChartPanel {
        private final TargetDistribution dist;
        private final RunResult run;

        ScatterPanel(TargetDistribution dist, RunResult run) {
            this.dist = dist;
            this.run = run;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            double m = dist.constantM();
            double yMax = m * 1.05;
            drawAxesAndGrid(g2, "Aceptados vs Rechazados", "x", "M · U", 0.0, 1.0, yMax);

            int plotW = getWidth() - PAD_LEFT - PAD_RIGHT;
            int plotH = getHeight() - PAD_TOP - PAD_BOTTOM;

            g2.setColor(new Color(214, 39, 40, 85));
            drawPoints(g2, run.rejectedX(), run.rejectedU(), m, yMax, plotW, plotH);

            g2.setColor(new Color(44, 160, 44, 110));
            drawPoints(g2, run.acceptedX(), run.acceptedU(), m, yMax, plotW, plotH);

            drawPdfCurve(g2, dist, yMax, Color.BLACK);

            int yM = PAD_TOP + plotH - (int) Math.round((m / yMax) * plotH);
            Stroke prev = g2.getStroke();
            g2.setColor(new Color(31, 119, 180));
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{7, 5}, 0));
            g2.drawLine(PAD_LEFT, yM, PAD_LEFT + plotW, yM);
            g2.setStroke(prev);

            drawLegendTopLeft(
                    g2,
                    new String[]{
                            String.format(Locale.US, "Rechazados (%,d)", run.rejectedCount()),
                            String.format(Locale.US, "Aceptados (%,d)", run.acceptedCount()),
                            dist.formulaLabel(),
                            String.format(Locale.US, "M·g(x) = %.0f", m)
                    },
                    new Color[]{
                            new Color(214, 39, 40),
                            new Color(44, 160, 44),
                            Color.BLACK,
                            new Color(31, 119, 180)
                    }
            );
        }

        private void drawPoints(
                Graphics2D g2, double[] xs, double[] us, double m, double yMax, int plotW, int plotH
        ) {
            for (int i = 0; i < xs.length; i++) {
                int px = PAD_LEFT + (int) Math.round(xs[i] * plotW);
                int py = PAD_TOP + plotH - (int) Math.round(((us[i] * m) / yMax) * plotH);
                g2.fillOval(px - 1, py - 1, 3, 3);
            }
        }
    }

    private static class HistogramPanel extends BaseChartPanel {
        private final TargetDistribution dist;
        private final RunResult run;

        HistogramPanel(TargetDistribution dist, RunResult run) {
            this.dist = dist;
            this.run = run;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int bins = 30;
            double[] densities = computeDensityHistogram(run.acceptedX(), bins);
            double yMax = dist.constantM();
            for (double d : densities) {
                yMax = Math.max(yMax, d);
            }
            yMax *= 1.1;

            drawAxesAndGrid(g2, "Distribución Empírica vs Teórica", "x", "Densidad", 0.0, 1.0, yMax);

            int plotW = getWidth() - PAD_LEFT - PAD_RIGHT;
            int plotH = getHeight() - PAD_TOP - PAD_BOTTOM;
            double barW = (double) plotW / bins;

            for (int i = 0; i < bins; i++) {
                int x0 = PAD_LEFT + (int) Math.round(i * barW);
                int x1 = PAD_LEFT + (int) Math.round((i + 1) * barW);
                int h = (int) Math.round((densities[i] / yMax) * plotH);
                int y0 = PAD_TOP + plotH - h;

                g2.setColor(new Color(31, 119, 180, 165));
                g2.fillRect(x0, y0, Math.max(1, x1 - x0), h);
                g2.setColor(Color.BLACK);
                g2.drawRect(x0, y0, Math.max(1, x1 - x0), h);
            }

            drawPdfCurve(g2, dist, yMax, Color.RED);

            drawLegendTopLeft(
                    g2,
                    new String[]{
                            "Histograma empírico (aceptados)",
                            "Curva teórica " + dist.formulaLabel()
                    },
                    new Color[]{new Color(31, 119, 180), Color.RED}
            );
        }

        private double[] computeDensityHistogram(double[] samples, int bins) {
            double[] counts = new double[bins];
            if (samples.length == 0) {
                return counts;
            }
            double binWidth = 1.0 / bins;
            for (double v : samples) {
                if (v >= 0.0 && v <= 1.0) {
                    int idx = (int) Math.floor(v / binWidth);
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
    }
}