package ru.csu.iit.master2026.oot.hw02legacy;

import java.util.List;

// 6 задание
/** Адаптер RentalDatabase к порту RentalSource */
public final class DatabaseRentalSource implements RentalSource {

    @Override
    public List<Rental> findActive() {
        return RentalDatabase.getInstance().findActive();
    }
}