package ru.csu.iit.master2026.oot.hw02orderflow.config;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.csu.iit.master2026.oot.hw02orderflow.app.*;
import ru.csu.iit.master2026.oot.hw02orderflow.infra.*;
import java.time.Clock;

// 2 задание
@Configuration
public class OrderFlowConfig {

    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }

    @Bean
    public OrderRepository orderRepository() {
        return new InMemoryOrderRepository();
    }

    // 5 задание, часть А6 - декоратор ThrottlingNotifier
    @Bean
    public Notifier notifier(Clock clock) {
        return new ThrottlingNotifier(new ConsoleNotifier(), clock, 10);
    }

    @Bean
    public PlaceOrder placeOrder(OrderRepository orders, Notifier notifier, Clock clock) {
        return new PlaceOrder(orders, notifier, clock);
    }

    @Bean
    public PayOrder payOrder(OrderRepository orders, OrderEvents events) {
        return new PayOrder(orders, events);
    }

    // 5 задание, часть Б2 - изменён ShipOrder
    @Bean
    public ShipOrder shipOrder(OrderRepository orders, OrderEvents events) {
        return new ShipOrder(orders, events);
    }

    @Bean
    public CancelOrder cancelOrder(OrderRepository orders, Notifier notifier) {
        return new CancelOrder(orders, notifier);
    }

    @Bean
    public SalesReport textSalesReport(OrderRepository orders) {
        return new TextSalesReport(orders);
    }

    @Bean
    public SalesReport csvSalesReport(OrderRepository orders) {
        return new CsvSalesReport(orders);
    }

    // 3 задание
    @Bean
    public OrderEvents orderEvents(ApplicationEventPublisher publisher) {
        return new SpringOrderEvents(publisher);
    }

    // 5 задание, часть Б2 - подписчик для начисления баллов
    @Bean
    public LoyaltyPoints loyaltyPoints(Clock clock) {
        return new LoyaltyPoints(clock);
    }
}