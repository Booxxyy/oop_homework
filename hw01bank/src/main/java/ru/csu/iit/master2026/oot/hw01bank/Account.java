package ru.csu.iit.master2026.oot.hw01bank;

/**
 * Счёт клиента — сущность: равенство по номеру, баланс меняется.
 *
 * <p>Два вида счетов реализованы через приватную стратегию {@link Rules}:
 * <ul>
 *   <li>дебетовый — баланс никогда не меньше нуля;</li>
 *   <li>кредитный с лимитом — баланс никогда не меньше {@code -limit}.</li>
 * </ul>
 */
public final class Account {

    private final AccountId id;
    private long balance;
    private final Rules rules;

    private Account(AccountId id, Rules rules) {
        this.id = id;
        this.balance = 0;
        this.rules = rules;
    }

    /** Дебетовый счёт с нулевым балансом. */
    public static Account debit(AccountId id) {
        return new Account(id, new DebitRules());
    }

    /** Кредитный счёт с нулевым балансом и лимитом {@code limit}. */
    public static Account credit(AccountId id, Amount limit) {
        return new Account(id, new CreditRules(limit.kopecks()));
    }

    public AccountId id() {
        return id;
    }

    /** Баланс в копейках; отрицательный — только у кредитного счёта. */
    public long balance() {
        return balance;
    }

    /** Сколько можно снять прямо сейчас, не нарушив инвариант счёта. */
    public Amount available() {
        return new Amount(rules.available(balance));
    }

    public void deposit(Amount amount) {
        balance += amount.kopecks();
    }

    /**
     * @throws IllegalStateException если {@code amount} больше {@link #available()};
     *                               баланс при этом не меняется
     */
    public void withdraw(Amount amount) {
        rules.validateWithdraw(balance, amount.kopecks());
        balance -= amount.kopecks();
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Account other && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }


    private interface Rules {
        void validateWithdraw(long balance, long amount);
        long available(long balance);
    }

    private static final class DebitRules implements Rules {
        @Override
        public void validateWithdraw(long balance, long amount) {
            if (amount > balance) {
                throw new IllegalStateException("Недостаточно средств на дебетовом счёте");
            }
        }

        @Override
        public long available(long balance) {
            return balance;
        }
    }

    private static final class CreditRules implements Rules {
        private final long limitKopecks;

        CreditRules(long limitKopecks) {
            this.limitKopecks = limitKopecks;
        }

        @Override
        public void validateWithdraw(long balance, long amount) {
            if (balance - amount < -limitKopecks) {
                throw new IllegalStateException("Превышен кредитный лимит");
            }
        }

        @Override
        public long available(long balance) {
            return balance + limitKopecks;
        }
    }
}