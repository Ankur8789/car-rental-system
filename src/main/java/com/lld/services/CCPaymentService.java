package com.lld.services;

public class CCPaymentService implements PaymentService {

    @Override
    public void pay(double amount) {
        System.out.println("Payment done through Credit card");
    }

}
