package domain;

import java.math.BigInteger;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public final class Histogram {
    private final Map<BigInteger, Long> counts = new HashMap<>();

    public void increment(BigInteger key) { counts.merge(key, 1L, Long::sum); }
    public long count(BigInteger key){ return counts.getOrDefault(key, 0L); }

    public Set<Map.Entry<BigInteger, Long>> entries() {
        return counts.entrySet();
    }
}
