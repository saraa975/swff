package com.mycompany.softwareproject;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
public class ReservationTest {
     @Test
    void testCreateReservation() {
        Reservation reservation =
                new Reservation("Sara", "Train 1");

        assertEquals("Sara", reservation.name);
        assertEquals("Train 1", reservation.train);
    }
    @Test
    void testReservationPassengerName() {
        Reservation reservation =
                new Reservation("Ahmed", "Train 2");
        assertNotNull(reservation.name);
        assertEquals("Ahmed", reservation.name);
    }
    @Test
    void testReservationTrain() {
        Reservation reservation =
                new Reservation("Khalid", "Train 3");
        assertNotNull(reservation.train);
        assertEquals("Train 3", reservation.train);
    }
}
