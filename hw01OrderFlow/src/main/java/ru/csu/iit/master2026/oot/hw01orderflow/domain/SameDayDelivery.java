package ru.csu.iit.master2026.oot.hw01orderflow.domain;

public record SameDayDelivery() implements DeliveryTariff {

    private static final Money PRICE = Money.rubles(900);

    @Override
    public Money cost(Money goods) {
        return PRICE;
    }

    @Override
    public int days() {
        return 0;
    }

    // считается экспрессом
    @Override
    public boolean isExpress() {
        return true;
    }

    // текст для уведомления
    @Override
    public String notificationSuffix() {
        return "Доставка в день заказа: привезём сегодня.";
    }
}