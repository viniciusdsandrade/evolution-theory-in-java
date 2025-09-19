package domain;

import java.math.BigInteger;

public record SumRange(int min, int max, int k) {
    public BigInteger somaMin() { return BigInteger.valueOf(min).multiply(BigInteger.valueOf(k)); }
    public BigInteger somaMax() { return BigInteger.valueOf(max).multiply(BigInteger.valueOf(k)); }
    public BigInteger suporte() { return somaMax().subtract(somaMin()).add(BigInteger.ONE); }
}