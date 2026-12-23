package ru.csu.iit.master2026.oot.hw02orderflow.infra;

import ru.csu.iit.master2026.oot.hw02orderflow.app.NotificationFailedException;
import ru.csu.iit.master2026.oot.hw02orderflow.app.Notifier;
import ru.csu.iit.master2026.oot.hw02orderflow.domain.Money;
import ru.csu.iit.master2026.oot.hw02orderflow.domain.Order;
import ru.csu.iit.master2026.oot.hw02orderflow.vendor.sms.GatewayTimeoutException;
import ru.csu.iit.master2026.oot.hw02orderflow.vendor.sms.SmsGatewayClient;
import ru.csu.iit.master2026.oot.hw02orderflow.vendor.sms.SmsMessage;

// задание 1
/**
 * Адаптер SMS-шлюза под интерфейс Notifier.
 *
 * Адаптирует:
 * - номер телефона: +79000000001 → 79000000001 (11 цифр без +)
 * - текст: обрезается до 157 символов + "..." если длиннее 160
 * - исключение: GatewayTimeoutException → NotificationFailedException
 */
public final class SmsNotifier implements Notifier {

    private final SmsGatewayClient gateway;

    public SmsNotifier(SmsGatewayClient gateway) {
        this.gateway = gateway;
    }

    @Override
    public void orderPlaced(Order order) {
        String text = order.customer().name() + ", заказ " + order.id()
                + " принят. Сумма: " + order.total();
        send(order.customer().phone(), text);
    }

    @Override
    public void orderPaid(Order order) {
        send(order.customer().phone(), "Заказ " + order.id() + " оплачен");
    }

    @Override
    public void orderShipped(Order order) {
        send(order.customer().phone(), "Заказ " + order.id() + " передан в доставку, срок "
                + order.delivery().days() + " дн.");
    }

    @Override
    public void orderCancelled(Order order, Money refund) {
        send(order.customer().phone(), "Заказ " + order.id() + " отменён");
    }

    private void send(String phone, String text) {
        // вырезаем + из номера
        String msisdn = phone.startsWith("+") ? phone.substring(1) : phone;

        // обрез  до 157 символов + "..." если длиннее 160
        String body = text.length() > SmsMessage.MAX_LENGTH
                ? text.substring(0, SmsMessage.MAX_LENGTH - 3) + "..."
                : text;

        try {
            gateway.submit(new SmsMessage(msisdn, body));
        } catch (GatewayTimeoutException e) {
            throw new NotificationFailedException("SMS не доставлено: " + e.getMessage(), e);
        }
    }
}