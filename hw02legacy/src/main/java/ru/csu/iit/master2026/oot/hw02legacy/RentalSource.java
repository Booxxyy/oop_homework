package ru.csu.iit.master2026.oot.hw02legacy;

import java.util.List;

// 6 задание
/** Порт для получения активных аренд */
public interface RentalSource {
    List<Rental> findActive();
}