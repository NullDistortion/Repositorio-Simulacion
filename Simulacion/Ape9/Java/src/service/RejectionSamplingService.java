package service;

import java.util.Arrays;
import model.RunResult;
import model.TargetDistribution;

public class RejectionSamplingService {
    private final LCGGenerator generator;

    public RejectionSamplingService(LCGGenerator generator) {
        this.generator = generator;
    }

    public RunResult run(TargetDistribution distribution, int nCandidates) {
        if (nCandidates <= 0) {
            throw new IllegalArgumentException("El número de candidatos N debe ser mayor que 0.");
        }

        double[] accX = new double[nCandidates];
        double[] accU = new double[nCandidates];
        double[] rejX = new double[nCandidates];
        double[] rejU = new double[nCandidates];
        int accCount = 0;
        int rejCount = 0;

        double m = distribution.constantM();

        for (int i = 0; i < nCandidates; i++) {
            double x = generator.nextUniform();
            double u = generator.nextUniform();

            double fx = distribution.pdf(x);
            double gx = distribution.proposalPdf(x);
            double r = fx / (m * gx);

            if (u <= r) {
                accX[accCount] = x;
                accU[accCount] = u;
                accCount++;
            } else {
                rejX[rejCount] = x;
                rejU[rejCount] = u;
                rejCount++;
            }
        }

        double efficiencyPct = ((double) accCount / nCandidates) * 100.0;

        return new RunResult(
                nCandidates,
                Arrays.copyOf(accX, accCount),
                Arrays.copyOf(accU, accCount),
                Arrays.copyOf(rejX, rejCount),
                Arrays.copyOf(rejU, rejCount),
                efficiencyPct
        );
    }
}