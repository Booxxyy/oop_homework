package ru.csu.iit.master2026.oot.hw01orderflow.app;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.csu.iit.master2026.oot.hw01orderflow.domain.Customer;
import ru.csu.iit.master2026.oot.hw01orderflow.domain.CustomerId;
import ru.csu.iit.master2026.oot.hw01orderflow.domain.Email;
import ru.csu.iit.master2026.oot.hw01orderflow.domain.ExpressDelivery;
import ru.csu.iit.master2026.oot.hw01orderflow.domain.Order;
import ru.csu.iit.master2026.oot.hw01orderflow.infra.InMemoryOrderRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static ru.csu.iit.master2026.oot.hw01orderflow.domain.Money.rubles;

class PaidOnlySalesReportTest {

    private InMemoryOrderRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryOrderRepository();
        Customer anna = new Customer(new CustomerId("c-1"), "Анна",
                new Email("anna@example.ru"), "+79000000001");
        PlaceOrder placeOrder = new PlaceOrder(repository, new RecordingNotifier());

        // 1 Создаем и оплачиваем заказ (будет ORD-1)
        Order paid = placeOrder.place(Order.builder()
                .customer(anna)
                .item("Ноутбук", 1, rubles(50000))
                .delivery(new ExpressDelivery()));
        paid.pay();

        // 2 Создаем неоплаченный заказ (будет ORD-2)
        placeOrder.place(Order.builder()
                .customer(anna)
                .item("Кружка", 1, rubles(350))
                .delivery(new ExpressDelivery()));
    }

    @Test
    void показывает_только_оплаченные() {
        // Генерируем отчет
        String report = new PaidOnlySalesReport(repository).render();

        // Проверяем, что оплаченный заказ попал в отчет
        assertThat(report).contains("ORD-1");

        // Проверяем, что неоплаченный заказ НЕ попал в отчет
        assertThat(report).doesNotContain("ORD-2");

        // Проверяем, что итоги посчитаны только по отфильтрованным заказам
        assertThat(report).contains("Оплаченных заказов: 1");
    }
}