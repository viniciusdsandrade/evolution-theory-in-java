package domain;

import java.math.BigInteger;
import java.util.Map;

public final class RangeBinning implements BinningStrategy {
    private final int numBins;

    public RangeBinning(int numBins) {
        if (numBins <= 0) throw new IllegalArgumentException("numBins <= 0");
        this.numBins = numBins;
    }

    @Override
    public boolean canHandle(SumRange range, Histogram h) {
        return true;
    }

    @Override
    public BarFrequencies toBars(Histogram h, SumRange range) {
        long[] bars = new long[numBins];
        BigInteger somaMin = range.somaMin();
        BigInteger suporte = range.suporte();

        for (Map.Entry<BigInteger, Long> e : h.entries()) {
            BigInteger pos = e.getKey().subtract(somaMin);
            int bin = pos.multiply(BigInteger.valueOf(numBins))
                    .divide(suporte)
                    .intValue();
            if (bin >= numBins) bin = numBins - 1;
            bars[bin] += e.getValue();
        }
        return new BarFrequencies(bars, true);
    }
}
