package ru.csu.iit.master2026.oot.hw02orderflow.infra;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import ru.csu.iit.master2026.oot.hw02orderflow.app.OrderShipped;
import ru.csu.iit.master2026.oot.hw02orderflow.domain.CustomerId;
import ru.csu.iit.master2026.oot.hw02orderflow.domain.Money;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// 5 задание, часть Б2
/** Подписчик на OrderShipped: начисляет баллы лояльности */
@Component
public final class LoyaltyPoints {

    private final Clock clock;
    private final Map<CustomerId, List<Accrual>> accruals = new HashMap<>();

    public LoyaltyPoints(Clock clock) {
        this.clock = clock;
    }

    @EventListener
    public void onOrderShipped(OrderShipped event) {
        CustomerId customerId = event.order().customer().id();
        Money points = event.order().total().percent(1);
        LocalDate date = LocalDate.now(clock);
        accruals.computeIfAbsent(customerId, k -> new ArrayList<>())
                .add(new Accrual(points, date));
    }

    /** Сумма начислений, которым меньше 365 дней */
    public Money balance(CustomerId customer) {
        List<Accrual> list = accruals.get(customer);
        if (list == null) {
            return Money.ZERO;
        }
        LocalDate today = LocalDate.now(clock);
        LocalDate yearAgo = today.minusDays(365);
        return list.stream()
                .filter(a -> !a.date().isBefore(yearAgo))
                .map(Accrual::amount)
                .reduce(Money.ZERO, Money::plus);
    }

    private record Accrual(Money amount, LocalDate date) {
    }
}