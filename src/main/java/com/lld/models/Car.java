package com.lld.models;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class Car {
    private String id;
    private String make;
    private String model;
    private int year;
    private String plateNumber;
    private double pricePerDate;
    private CarType carType;
    private Status status;
}
