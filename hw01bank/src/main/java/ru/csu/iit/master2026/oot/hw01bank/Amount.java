package ru.csu.iit.master2026.oot.hw01bank;
import java.util.Objects;

/**
 * Сумма операции в рублях, хранится в копейках.
 *
 * <p>Значимый объект: неизменяемый, равенство по значению, отрицательной суммы не бывает.
 */
public final class Amount {

    public static final Amount ZERO = new Amount(0);
    private final long kopecks;

    /** @throws IllegalArgumentException если {@code kopecks < 0} */
    public Amount(long kopecks) {
        if (kopecks < 0) {
            throw new IllegalArgumentException("Отрицательная сумма: " + kopecks);
        }
        this.kopecks = kopecks;
    }

    public static Amount rubles(long rubles) {
        return new Amount(rubles * 100);
    }

    public long kopecks() {
        return kopecks;
    }

    public Amount plus(Amount other) {
        return new Amount(this.kopecks + other.kopecks);
    }

    /** @throws IllegalArgumentException если результат меньше нуля */
    public Amount minus(Amount other) {
        long result = this.kopecks - other.kopecks;
        if (result < 0) {
            throw new IllegalArgumentException("Результат вычитания отрицательный");
        }
        return new Amount(result);
    }

    public boolean isAtLeast(Amount other) {
        return this.kopecks >= other.kopecks;
    }

    /** Например, {@code 1234.05 руб.} */
    @Override
    public String toString() {
        long rub = kopecks / 100;
        long kop = Math.abs(kopecks % 100);
        return String.format("%d.%02d руб.", rub, kop);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Amount other && kopecks == other.kopecks;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(kopecks);
    }
}