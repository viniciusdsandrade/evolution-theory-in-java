package infra;

import domain.RandomIntGenerator;

import java.util.SplittableRandom;

public final class SplittableRandomGenerator implements RandomIntGenerator {
    private final SplittableRandom rng = new SplittableRandom();

    public int nextIntInclusive(int min, int max) {
        return min + rng.nextInt((max - min) + 1);
    }
}
