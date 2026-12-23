package ru.csu.iit.master2026.oot.hw02legacy;

// 6 задание
/** Адаптер SmtpMailer к порту Mailer */
public final class SmtpMailerAdapter implements Mailer {

    private final SmtpMailer smtpMailer;

    public SmtpMailerAdapter() {
        this(new SmtpMailer("smtp.rental.example", 25));
    }

    public SmtpMailerAdapter(SmtpMailer smtpMailer) {
        this.smtpMailer = smtpMailer;
    }

    @Override
    public void send(String to, String text) {
        smtpMailer.send(to, text);
    }
}