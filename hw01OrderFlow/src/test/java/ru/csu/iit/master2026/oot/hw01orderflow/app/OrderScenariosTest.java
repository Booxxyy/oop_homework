package ru.csu.iit.master2026.oot.hw01orderflow.app;

import org.junit.jupiter.api.Test;
import ru.csu.iit.master2026.oot.hw01orderflow.domain.CourierDelivery;
import ru.csu.iit.master2026.oot.hw01orderflow.domain.Customer;
import ru.csu.iit.master2026.oot.hw01orderflow.domain.CustomerId;
import ru.csu.iit.master2026.oot.hw01orderflow.domain.Email;
import ru.csu.iit.master2026.oot.hw01orderflow.domain.ExpressDelivery;
import ru.csu.iit.master2026.oot.hw01orderflow.domain.Order;
import ru.csu.iit.master2026.oot.hw01orderflow.domain.OrderItem;
import ru.csu.iit.master2026.oot.hw01orderflow.domain.OrderStatus;
import ru.csu.iit.master2026.oot.hw01orderflow.infra.InMemoryOrderRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static ru.csu.iit.master2026.oot.hw01orderflow.domain.Money.rubles;

class OrderScenariosTest {

    private final Customer anna = new Customer(new CustomerId("c-1"), "Анна",
            new Email("anna@example.ru"), "+79000000001");
    private final List<OrderItem> laptop = List.of(new OrderItem("Ноутбук", 1, rubles(64990)));

    private final InMemoryOrderRepository repository = new InMemoryOrderRepository();
    private final RecordingNotifier notifier = new RecordingNotifier();
    private final PlaceOrder placeOrder = new PlaceOrder(repository, notifier);
    private final PayOrder payOrder = new PayOrder(repository, notifier);
    private final CancelOrder cancelOrder = new CancelOrder(repository, notifier);

    // 2. сценарий отправки для тестов возврата
    private final ShipOrder shipOrder = new ShipOrder(repository, notifier);

    @Test
    void заказ_сохранён_и_клиент_уведомлён() {
        Order order = placeOrder.place(
                Order.builder().customer(anna).items(laptop).delivery(new ExpressDelivery()));

        assertThat(repository.find(order.id())).contains(order);
        assertThat(notifier.events).containsExactly("placed ORD-1");
    }

    @Test
    void оплата_не_по_чеку_отклоняется() {
        Order order = placeOrder.place(
                Order.builder().customer(anna).items(laptop).delivery(new CourierDelivery()));

        assertThatThrownBy(() -> payOrder.pay(order.id(), rubles(1)))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(order.status()).isEqualTo(OrderStatus.NEW);
    }

    @Test
    void отмена_оплаченного_возвращает_деньги() {
        Order order = placeOrder.place(
                Order.builder().customer(anna).items(laptop).delivery(new CourierDelivery()));
        payOrder.pay(order.id(), rubles(64990));

        cancelOrder.cancel(order.id());

        assertThat(notifier.events).containsExactly(
                "placed ORD-1", "paid ORD-1", "cancelled ORD-1 refund 64990.00 руб.");
    }

    // Задача 2 (Часть Б)
    // 2. тест успешного возврата из SHIPPED
    @Test
    void возврат_заказа_из_статуса_SHIPPED() {
        // Arrange
        Order order = createAndShipOrder();

        // Act
        order.returnOrder();

        // Assert
        assertThat(order.status()).isEqualTo(OrderStatus.RETURNED);
        assertThat(order.status().paid()).isFalse();
    }

    // 2. тест запрета возврата из NEW и PAID
    @Test
    void запрет_возврата_из_других_статусов() {
        Order newOrder = createNewOrder();
        assertThatThrownBy(() -> newOrder.returnOrder())
                .isInstanceOf(IllegalStateException.class);

        Order paidOrder = createPaidOrder();
        assertThatThrownBy(() -> paidOrder.returnOrder())
                .isInstanceOf(IllegalStateException.class);
    }

    // вспомогательные методы для построения заказов
    private Order createNewOrder() {
        return placeOrder.place(
                Order.builder().customer(anna).items(laptop).delivery(new ExpressDelivery()));
    }

    private Order createPaidOrder() {
        Order order = createNewOrder();
        payOrder.pay(order.id(), order.total()); // Оплачиваем точной суммой
        return order;
    }

    private Order createAndShipOrder() {
        Order order = createPaidOrder();
        shipOrder.ship(order.id()); // Меняем статус на SHIPPED
        return order;
    }
}