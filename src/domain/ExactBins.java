package domain;

import java.math.BigInteger;
import java.util.Map;

public final class ExactBins implements BinningStrategy {
    private final int maxBarrasExatas;

    public ExactBins(int maxBarrasExatas) {
        if (maxBarrasExatas <= 0) throw new IllegalArgumentException("maxBarrasExatas <= 0");
        this.maxBarrasExatas = maxBarrasExatas;
    }

    @Override
    public boolean canHandle(SumRange range, Histogram h) {
        BigInteger suporte = range.suporte(); // nº de somas possíveis
        if (BigInteger.ONE.equals(suporte)) return true;
        // Cabe em int e é <= limite?
        try {
            int suporteInt = suporte.intValueExact(); // lança se não couber em int
            return suporteInt <= maxBarrasExatas;
        } catch (ArithmeticException ex) {
            return false;
        }
    }

    @Override
    public BarFrequencies toBars(Histogram h, SumRange range) {
        BigInteger suporte = range.suporte();
        int nBins = suporte.intValueExact(); // seguro pois canHandle já validou
        long[] bars = new long[nBins];

        BigInteger somaMin = range.somaMin();
        for (Map.Entry<java.math.BigInteger, Long> e : h.entries()) {
            BigInteger pos = e.getKey().subtract(somaMin);  // desloca para [0 .. suporte-1]
            int idx = pos.intValueExact();
            bars[idx] += e.getValue();
        }
        return new BarFrequencies(bars, false);
    }
}
