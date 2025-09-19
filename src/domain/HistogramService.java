package domain;

import java.util.List;

public final class HistogramService {
    private final RandomSumSampler sampler;
    private final List<BinningStrategy> strategies;

    public HistogramService(RandomSumSampler sampler, List<BinningStrategy> strategies) {
        this.sampler = sampler;
        this.strategies = strategies;
    }

    public BarFrequencies gerar(SumRequest req) {
        Histogram h = sampler.sample(req);
        SumRange range = req.range();
        BinningStrategy s = strategies.stream()
                .filter(st -> st.canHandle(range, h))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Nenhuma estratégia aplicável"));
        return s.toBars(h, range);
    }
}
