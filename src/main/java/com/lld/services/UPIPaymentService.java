package com.lld.services;

public class UPIPaymentService implements PaymentService {

    @Override
    public void pay(double amount) {
        System.out.println("payment done through UPI");
    }

}
