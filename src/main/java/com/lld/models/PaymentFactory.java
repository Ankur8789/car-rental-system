package com.lld.models;

import java.util.HashMap;

import com.lld.services.CCPaymentService;
import com.lld.services.PaymentService;
import com.lld.services.UPIPaymentService;

public class PaymentFactory {
    private static final HashMap<PaymentType, PaymentService> payMap = new HashMap<>();

    static {
        payMap.put(PaymentType.CC, new CCPaymentService());
        payMap.put(PaymentType.UPI, new UPIPaymentService());
    }

    public static PaymentService getInstance(PaymentType type) {
        return payMap.get(type);
    }
}
