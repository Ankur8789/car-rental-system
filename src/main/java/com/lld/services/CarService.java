package com.lld.services;

import java.time.LocalDateTime;
import java.util.List;

import com.lld.models.*;

public interface CarService {
    public Reservation makeReservation(Car car, LocalDateTime startDate, LocalDateTime enDate, Account ac,
            PaymentType type);

    public void modifyReservation(Reservation reservation, Car car, LocalDateTime startDate, LocalDateTime enDate,
            PaymentType type);

    public void cancelReservation(Reservation reservation);

    public List<Car> search(String make, String model, LocalDateTime startDate, LocalDateTime enDate);
}
