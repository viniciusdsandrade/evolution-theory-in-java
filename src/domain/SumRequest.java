package domain;

public record SumRequest(int min, int max, int k, int repeticoes) {
    public SumRequest {
        if (min > max) throw new IllegalArgumentException("min > max");
        if (k <= 0 || repeticoes <= 0) throw new IllegalArgumentException();
    }
    public SumRange range() { return new SumRange(min, max, k); }
}
