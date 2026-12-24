package com.miser.moneyTracker.synthetic;

/**
 * Seeded random numbers, the same sequence as Kotlin's {@code kotlin.random.Random(seed)}
 * (Marsaglia's xorwow, as in the Kotlin standard library). The synthetic ledger and the
 * forecasting tests were first written against that generator; keeping its exact output
 * keeps their data, and the statements {@code ./gradlew syntheticStatements} writes, unchanged.
 */
public final class XorWowRandom {

    private int x;
    private int y;
    private int z;
    private int w;
    private int v;
    private int addend;

    /** Same as Kotlin's {@code Random(seed: Long)}. */
    public XorWowRandom(long seed) {
        this((int) seed, (int) (seed >> 32));
    }

    /** Same as Kotlin's {@code Random(seed: Int)}. */
    public static XorWowRandom ofInt(int seed) {
        return new XorWowRandom(seed, seed >> 31);
    }

    private XorWowRandom(int seed1, int seed2) {
        x = seed1;
        y = seed2;
        z = 0;
        w = 0;
        v = ~seed1;
        addend = (seed1 << 10) ^ (seed2 >>> 4);
        if ((x | y | z | w | v) == 0) throw new IllegalArgumentException("Initial state must have at least one non-zero element.");
        // Some trivial seeds give several values with zeroes in the upper bits, so the first 64 are discarded.
        for (int i = 0; i < 64; i++) nextInt();
    }

    public int nextInt() {
        int t = x;
        t = t ^ (t >>> 2);
        x = y;
        y = z;
        z = w;
        int v0 = v;
        w = v0;
        t = (t ^ (t << 1)) ^ v0 ^ (v0 << 4);
        v = t;
        addend += 362437;
        return t + addend;
    }

    private int nextBits(int bitCount) {
        return (nextInt() >>> (32 - bitCount)) & ((-bitCount) >> 31);
    }

    /** A value in {@code [0, until)}. */
    public int nextInt(int until) {
        return nextInt(0, until);
    }

    public int nextInt(int from, int until) {
        checkRange(from, until);
        int n = until - from;
        if (n > 0 || n == Integer.MIN_VALUE) {
            int rnd;
            if ((n & -n) == n) {
                rnd = nextBits(fastLog2(n));
            } else {
                int bits;
                int value;
                do {
                    bits = nextInt() >>> 1;
                    value = bits % n;
                } while (bits - value + (n - 1) < 0);
                rnd = value;
            }
            return from + rnd;
        }
        while (true) {
            int rnd = nextInt();
            if (rnd >= from && rnd < until) return rnd;
        }
    }

    public long nextLong() {
        return ((long) nextInt() << 32) + nextInt();
    }

    /** A value in {@code [from, until)}. */
    public long nextLong(long from, long until) {
        if (from >= until) throw new IllegalArgumentException("Random range is empty: [" + from + ", " + until + ").");
        long n = until - from;
        if (n > 0) {
            long rnd;
            if ((n & -n) == n) {
                int nLow = (int) n;
                int nHigh = (int) (n >>> 32);
                if (nLow != 0) {
                    rnd = nextBits(fastLog2(nLow)) & 0xFFFF_FFFFL;
                } else if (nHigh == 1) {
                    rnd = nextInt() & 0xFFFF_FFFFL;
                } else {
                    rnd = ((long) nextBits(fastLog2(nHigh)) << 32) + (nextInt() & 0xFFFF_FFFFL);
                }
            } else {
                long bits;
                long value;
                do {
                    bits = nextLong() >>> 1;
                    value = bits % n;
                } while (bits - value + (n - 1) < 0);
                rnd = value;
            }
            return from + rnd;
        }
        while (true) {
            long rnd = nextLong();
            if (rnd >= from && rnd < until) return rnd;
        }
    }

    /** A value in {@code [0, 1)}. */
    public double nextDouble() {
        long hi26 = nextBits(26);
        long low27 = nextBits(27);
        return ((hi26 << 27) + low27) / (double) (1L << 53);
    }

    /** A value in {@code [from, until)}. */
    public double nextDouble(double from, double until) {
        if (!(until > from)) throw new IllegalArgumentException("Random range is empty: [" + from + ", " + until + ").");
        double size = until - from;
        double r;
        if (Double.isInfinite(size) && Double.isFinite(from) && Double.isFinite(until)) {
            double r1 = nextDouble() * (until / 2 - from / 2);
            r = from + r1 + r1;
        } else {
            r = from + nextDouble() * size;
        }
        return r >= until ? Math.nextDown(until) : r;
    }

    private static void checkRange(int from, int until) {
        if (from >= until) throw new IllegalArgumentException("Random range is empty: [" + from + ", " + until + ").");
    }

    private static int fastLog2(int value) {
        return 31 - Integer.numberOfLeadingZeros(value);
    }
}
