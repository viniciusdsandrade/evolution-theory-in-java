package domain;

public interface BinningStrategy {
    boolean canHandle(SumRange range, Histogram h);
    BarFrequencies toBars(Histogram h, SumRange range);
}