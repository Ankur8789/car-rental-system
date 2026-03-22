package com.lld.models;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

import com.lld.services.CarService;
import com.lld.services.PaymentService;

public class CarRentalDemo implements CarService {
    // instance
    private static CarRentalDemo carRentalDemo;

    // storage
    private final HashMap<String, Account> accountMap;
    private final HashMap<String, Car> carMap;
    private final HashMap<String, Reservation> reservationMap;

    // payment

    // private final PaymentFactory paymentFactory;

    private CarRentalDemo() {
        this.accountMap = new HashMap<>();
        this.carMap = new HashMap<>();
        this.reservationMap = new HashMap<>();
    }

    public static CarRentalDemo getInstance() {
        if (carRentalDemo == null) {
            carRentalDemo = new CarRentalDemo();
        }
        return carRentalDemo;
    }

    @Override
    public Reservation makeReservation(Car car, LocalDateTime startDate, LocalDateTime enDate, Account ac,
            PaymentType type) {
        double amount = Duration.between(startDate, enDate).toHours() * car.getPricePerDate();
        Reservation reservation = Reservation.builder()
                .id(UUID.randomUUID().toString())
                .account(ac)
                .car(car)
                .startDate(startDate)
                .endDate(enDate)
                .totalFair(amount)
                .reservationStatus(ReservationStatus.INPROGRESS)
                .build();
        synchronized (car) {
            if (!isAva(car, startDate, enDate)) {
                System.out.println("Cant book , Car is already booked in that time");
                return null;
            }

            try {
                PaymentService paymentService = PaymentFactory.getInstance(type);
                paymentService.pay(amount);
                reservation.setReservationStatus(ReservationStatus.BOOKED);
                this.reservationMap.put(reservation.getId(), reservation);
            } catch (Exception e) {
                reservation.setReservationStatus(ReservationStatus.CANCELLED);
            }

        }
        return reservation;

    }

    @Override
    public void modifyReservation(Reservation reservation, Car car, LocalDateTime startDate, LocalDateTime enDate,
            PaymentType type) {
        synchronized (car) {
            if (!isAvaForModification(car, startDate, enDate, reservation.getId())) {
                System.out.println("Cant book , Car is already booked in that time");
                return;
            }
            double extraAmount = Math.max(
                    Duration.between(startDate, enDate).toHours() * car.getPricePerDate() - reservation.getTotalFair(),
                    0.0);
            try {
                if (extraAmount > 0.0) {
                    PaymentService paymentService = PaymentFactory.getInstance(type);
                    paymentService.pay(extraAmount);
                }
                reservation.setEndDate(enDate);
                reservation.setStartDate(startDate);
                reservation.setTotalFair(reservation.getTotalFair() + extraAmount);
                reservation.setCar(car);
            } catch (Exception e) {
                // cant change anything
                System.out.println("Error Modifying your reservation !!!!");
            }
        }
    }

    @Override
    public void cancelReservation(Reservation reservation) {
        synchronized (reservation) {
            if (this.reservationMap.containsKey(reservation.getId()))
                this.reservationMap.remove(reservation);
            reservation.setReservationStatus(ReservationStatus.CANCELLED);
        }
    }

    @Override
    public List<Car> search(String make, String model, LocalDateTime startDate, LocalDateTime enDate) {
        List<Car> availCars = new ArrayList<>();
        for (Car car : this.carMap.values()) {
            if (car.getMake().equals(make) && car.getModel().equals(model)
                    && !car.getStatus().equals(Status.MAINTAINENCE)) {
                if (isAva(car, startDate, enDate)) {
                    availCars.add(car);
                }
            }
        }
        return availCars;
    }

    boolean isAva(Car car, LocalDateTime startDate, LocalDateTime endDate) {
        for (Reservation res : this.reservationMap.values()) {
            if (res.getCar().equals(car)) {
                if (startDate.isBefore(res.getEndDate()) && endDate.isAfter(res.getStartDate())
                        && res.getReservationStatus().equals(ReservationStatus.BOOKED)) {
                    return false;
                }
            }
        }
        return true;
    }

    private boolean isAvaForModification(Car car, LocalDateTime startDate, LocalDateTime endDate,
            String excludeReservationId) {
        for (Reservation res : this.reservationMap.values()) {
            // Only check overlapping dates if it's the same car AND it's NOT the
            // reservation we are currently modifying
            if (res.getCar().getId().equals(car.getId()) && !res.getId().equals(excludeReservationId)) {
                if (startDate.isBefore(res.getEndDate()) && endDate.isAfter(res.getStartDate())) {
                    return false;
                }
            }
        }
        return true;
    }

    public void addCar(Car car) {
        this.carMap.put(car.getId(), car);
    }

    public void addAccount(Account account) {
        this.accountMap.put(account.getId(), account);
    }

}
