package ru.csu.iit.master2026.oot.hw01bank;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Примеры, с которых можно начать. */
class BankExampleTest {

    private final Account anna = Account.debit(new AccountId("40817-001"));
    private final Account boris = Account.credit(new AccountId("40817-002"), Amount.rubles(1000));
    private final Ledger ledger = new Ledger();

    @Test
    void перевод_и_его_отмена() {
        ledger.run(new Deposit(anna, Amount.rubles(500)));
        ledger.run(new Transfer(anna, boris, Amount.rubles(200)));

        assertThat(anna.balance()).isEqualTo(30_000);
        assertThat(boris.balance()).isEqualTo(20_000);

        ledger.undoLast();

        assertThat(anna.balance()).isEqualTo(50_000);
        assertThat(boris.balance()).isZero();
    }

    @Test
    void дебетовый_счёт_не_уходит_в_минус() {
        assertThatThrownBy(() -> anna.withdraw(Amount.rubles(1)))
                .isInstanceOf(IllegalStateException.class);
        assertThat(anna.balance()).isZero();
    }

    @Test
    void кредитный_счёт_уходит_в_минус_до_лимита() {
        boris.withdraw(Amount.rubles(1000));

        assertThat(boris.balance()).isEqualTo(-100_000);
        assertThat(boris.available()).isEqualTo(Amount.ZERO);
    }


    @Test
    void amount_запрет_отрицательных() {
        assertThatThrownBy(() -> new Amount(-1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void amount_арифметика() {
        Amount a = Amount.rubles(100);
        Amount b = Amount.rubles(50);
        assertThat(a.plus(b)).isEqualTo(Amount.rubles(150));
        assertThat(a.minus(b)).isEqualTo(Amount.rubles(50));
        assertThat(a.isAtLeast(b)).isTrue();
    }

    @Test
    void amount_minus_бросает_при_отрицательном_результате() {
        assertThatThrownBy(() -> Amount.rubles(10).minus(Amount.rubles(20)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void счёт_равенство_по_номеру() {
        Account a1 = Account.debit(new AccountId("X"));
        Account a2 = Account.debit(new AccountId("X"));
        assertThat(a1).isEqualTo(a2);
        assertThat(a1.hashCode()).isEqualTo(a2.hashCode());
    }

    @Test
    void transfer_запрет_перевода_на_себя() {
        Account acc = Account.debit(new AccountId("self"));
        assertThatThrownBy(() -> new Transfer(acc, acc, Amount.rubles(1)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void transfer_атомарность_при_ошибке_получателя() {
        Account sender = Account.debit(new AccountId("s"));
        Account receiver = Account.debit(new AccountId("r"));
        assertThatThrownBy(() -> new Transfer(sender, receiver, Amount.rubles(100)).execute())
                .isInstanceOf(IllegalStateException.class);
        assertThat(sender.balance()).isZero();
        assertThat(receiver.balance()).isZero();
    }

    @Test
    void ledger_не_запоминает_упавшую_команду() {
        Account acc = Account.debit(new AccountId("acc"));
        Ledger ledger = new Ledger();
        assertThatThrownBy(() -> ledger.run(new Withdraw(acc, Amount.rubles(1))))
                .isInstanceOf(IllegalStateException.class);
        assertThat(ledger.size()).isZero();
    }

    @Test
    void ledger_undoLast_пустой_журнал() {
        Ledger ledger = new Ledger();
        assertThatThrownBy(ledger::undoLast)
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void deposit_undo_когда_деньги_уже_потрачены() {
        Account acc = Account.debit(new AccountId("acc"));
        Ledger ledger = new Ledger();

        ledger.run(new Deposit(acc, Amount.rubles(100)));
        acc.withdraw(Amount.rubles(100));
        assertThatThrownBy(ledger::undoLast).isInstanceOf(IllegalStateException.class);
        assertThat(ledger.size()).isEqualTo(1);
    }
}