package ru.csu.iit.master2026.oot.hw02legacy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(FixedClockExtension.class)
class ReturnReminderTest {

    @Test
    @FixedClock("2026-12-15T10:00:00+03:00")
    void завтра_последний_день(Clock clock) {
        Rental rental = new Rental("Палатка", "test@example.com",
                LocalDate.of(2026, 12, 16), 15000, 50000);
        RentalSource rentals = () -> List.of(rental);
        Mailer mailer = mock(Mailer.class);

        int sent = new ReturnReminder(clock, rentals, mailer).run();

        assertThat(sent).isEqualTo(1);
        verify(mailer).send("test@example.com",
                "Завтра последний день: верните «Палатка» до 16.12.2026.");
    }

    @Test
    @FixedClock("2026-12-15T10:00:00+03:00")
    void сегодня_последний_день(Clock clock) {
        Rental rental = new Rental("Палатка", "test@example.com",
                LocalDate.of(2026, 12, 15), 15000, 50000);
        RentalSource rentals = () -> List.of(rental);
        Mailer mailer = mock(Mailer.class);

        int sent = new ReturnReminder(clock, rentals, mailer).run();

        assertThat(sent).isEqualTo(1);
        verify(mailer).send("test@example.com",
                "Сегодня последний день: верните «Палатка».");
    }

    @Test
    @FixedClock("2026-12-18T10:00:00+03:00")
    void штраф_не_больше_залога(Clock clock) {
        Rental rental = new Rental("Палатка", "test@example.com",
                LocalDate.of(2026, 12, 15), 15000, 40000);
        RentalSource rentals = () -> List.of(rental);
        List<String> sentEmails = new java.util.ArrayList<>();
        Mailer spyMailer = (to, text) -> sentEmails.add(to + ": " + text);

        int sent = new ReturnReminder(clock, rentals, spyMailer).run();

        assertThat(sent).isEqualTo(1);
        assertThat(sentEmails).containsExactly(
                "test@example.com: Просрочка 3 дн. по «Палатка»: штраф 400.00 руб. Залог удержан полностью.");
    }

    @Test
    @FixedClock("2026-12-18T10:00:00+03:00")
    void частичный_штраф(Clock clock) {
        Rental rental = new Rental("Палатка", "test@example.com",
                LocalDate.of(2026, 12, 16), 15000, 100000);
        RentalSource rentals = () -> List.of(rental);
        Mailer mailer = mock(Mailer.class);

        new ReturnReminder(clock, rentals, mailer).run();

        verify(mailer).send("test@example.com",
                "Просрочка 2 дн. по «Палатка»: штраф 300.00 руб.");
    }

    @Test
    @FixedClock("2026-12-10T10:00:00+03:00")
    void до_срока_больше_дня_писем_нет(Clock clock) {
        Rental rental = new Rental("Палатка", "test@example.com",
                LocalDate.of(2026, 12, 15), 15000, 50000);
        RentalSource stubRentals = () -> List.of(rental);
        Mailer mailer = mock(Mailer.class);

        int sent = new ReturnReminder(clock, stubRentals, mailer).run();

        assertThat(sent).isZero();
        verifyNoInteractions(mailer);
    }

    @Test
    @FixedClock("2026-12-15T10:00:00+03:00")
    void несколько_вещей_два_напоминания(Clock clock) {
        Rental r1 = new Rental("Палатка", "a@example.com",
                LocalDate.of(2026, 12, 16), 15000, 50000);
        Rental r2 = new Rental("Спальник", "b@example.com",
                LocalDate.of(2026, 12, 15), 10000, 30000);
        RentalSource rentals = () -> List.of(r1, r2);
        Mailer mailer = mock(Mailer.class);

        int sent = new ReturnReminder(clock, rentals, mailer).run();

        assertThat(sent).isEqualTo(2);
        verify(mailer, times(2)).send(anyString(), anyString());
    }
}