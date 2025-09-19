package domain;

import java.math.BigInteger;

public final class RandomSumSampler {
    private final RandomIntGenerator rng;
    public RandomSumSampler(RandomIntGenerator rng) { this.rng = rng; }

    public Histogram sample(SumRequest req) {
        Histogram h = new Histogram();
        for (int i = 0; i < req.repeticoes(); i++) {
            BigInteger soma = BigInteger.ZERO;
            for (int g = 0; g < req.k(); g++) {
                soma = soma.add(BigInteger.valueOf(rng.nextIntInclusive(req.min(), req.max())));
            }
            h.increment(soma);
        }
        return h;
    }
}