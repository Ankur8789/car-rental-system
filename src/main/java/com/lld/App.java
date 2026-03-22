package com.lld;

import java.time.LocalDateTime;
import java.util.List;

import com.lld.models.Account;
import com.lld.models.Car;
import com.lld.models.CarRentalDemo;
import com.lld.models.CarType;
import com.lld.models.PaymentType;
import com.lld.models.Reservation;
import com.lld.models.Status;

/**
 * Hello world!
 *
 */
public class App {
    public static void main(String[] args) {
        System.out.println("--- INITIALIZING CAR RENTAL SYSTEM ---");
        CarRentalDemo system = CarRentalDemo.getInstance();

        // 1. Create Dummy Accounts
        Account user1 = Account.builder()
                .id("U1").name("Alice").email("alice@email.com").drivingLicenseNumber("DL-123")
                .build();
        Account user2 = Account.builder()
                .id("U2").name("Bob").email("bob@email.com").drivingLicenseNumber("DL-456")
                .build();

        system.addAccount(user1);
        system.addAccount(user2);

        // 2. Create Dummy Cars
        Car car1 = Car.builder()
                .id("C1").make("Honda").model("City").year(2023).plateNumber("KA-01-1234")
                .pricePerDate(10.0).carType(CarType.SEDAN).status(Status.AVAILABLE)
                .build();
        Car car2 = Car.builder()
                .id("C2").make("Toyota").model("Fortuner").year(2022).plateNumber("MH-12-9876")
                .pricePerDate(20.0).carType(CarType.SUV).status(Status.AVAILABLE)
                .build();

        system.addCar(car1);
        system.addCar(car2);

        System.out.println("System loaded with cars and users.\n");

        // 3. Search for a Car
        LocalDateTime startDate = LocalDateTime.now().plusDays(1);
        LocalDateTime endDate = LocalDateTime.now().plusDays(3); // 48 hours later

        System.out.println("--- SEARCHING FOR HONDA CITY ---");
        List<Car> searchResults = system.search("Honda", "City", startDate, endDate);
        System.out.println("Found " + searchResults.size() + " available car(s).");

        // 4. Make a Reservation (Success)
        System.out.println("\n--- ALICE BOOKS THE CAR ---");
        Reservation aliceReservation = null;
        if (!searchResults.isEmpty()) {
            Car selectedCar = searchResults.get(0);
            aliceReservation = system.makeReservation(selectedCar, startDate, endDate, user1, PaymentType.CC);
            System.out.println("Alice's Reservation Status: " + aliceReservation.getReservationStatus());
        }

        // 5. Concurrent/Conflict Booking Test (Should Fail)
        System.out.println("\n--- BOB TRIES TO BOOK THE SAME CAR FOR THE SAME DATES ---");
        Reservation bobReservation = system.makeReservation(car1, startDate, endDate, user2, PaymentType.UPI);
        if (bobReservation == null) {
            System.out.println("Correct behavior: Bob was blocked from booking an already reserved car.");
        }

        // 6. Modify Reservation (Extend by 1 day)
        System.out.println("\n--- ALICE EXTENDS HER RESERVATION ---");
        LocalDateTime newEndDate = endDate.plusDays(1); // Extending by 24 hours
        system.modifyReservation(aliceReservation, car1, startDate, newEndDate, PaymentType.CC);
        System.out.println("Reservation updated. New Total Fare: $" + aliceReservation.getTotalFair());

        // 7. Cancel Reservation
        System.out.println("\n--- ALICE CANCELS HER RESERVATION ---");
        system.cancelReservation(aliceReservation);
        System.out.println("Reservation canceled.");

        // 8. Verify the car is available again
        System.out.println("\n--- BOB TRIES AGAIN AFTER CANCELLATION ---");
        Reservation bobRetry = system.makeReservation(car1, startDate, endDate, user2, PaymentType.UPI);
        if (bobRetry != null) {
            System.out.println("Bob's Reservation Status: " + bobRetry.getReservationStatus());
            System.out.println("Correct behavior: Bob successfully booked the car after Alice canceled.");
        }
    }
}
