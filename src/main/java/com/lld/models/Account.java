package com.lld.models;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class Account {
    private String id;
    private String name;
    private String email;
    private String phoneNumber;
    private String drivingLicenseNumber;
}
