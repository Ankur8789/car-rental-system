package com.lld.models;

import java.time.LocalDateTime;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
@Builder
public class Reservation {
    private String id;
    private Car car;
    private Account account;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private double totalFair;
    private ReservationStatus reservationStatus;
}
