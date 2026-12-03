package com.mycompany.softwareproject;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ScheduleTest {
     @Test
    void testCreateSchedule() {
        Schedule schedule = new Schedule("Train 1", "Riyadh - Jeddah", 50);

        assertEquals("Train 1", schedule.train);
        assertEquals("Riyadh - Jeddah", schedule.route);
        assertEquals(50, schedule.seats);
    }

    @Test
    void testInitialBookedSeats() {
        Schedule schedule = new Schedule("Train 2", "Riyadh - Dammam", 30);

        assertEquals(0, schedule.booked);
    }
@Test
void testSeatCapacity() {

    Schedule schedule =
            new Schedule("Train 4", "Riyadh - Jeddah", 2);

    schedule.booked = 2;

    assertEquals(schedule.seats, schedule.booked);
    assertFalse(schedule.booked < schedule.seats);
}
@Test
void testNoSeatsAvailable() {

    Schedule schedule =
            new Schedule("Train 5", "Riyadh - Jeddah", 1);

    schedule.booked = 1;

    assertFalse(schedule.hasAvailableSeats());
}

@Test
void testSeatsAvailable() {

    Schedule schedule =
            new Schedule("Train 6", "Riyadh - Dammam", 5);

    schedule.booked = 2;

    assertTrue(schedule.hasAvailableSeats());
}
}
