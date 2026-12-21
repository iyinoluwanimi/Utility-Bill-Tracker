import com.friendlyNeighbours.*;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.*;

public class TestUtiltyBillTrackingSystem {
    @Test
    public void testThatAdminUserCanBeCreated() {
        User user = new User(
                "Admin",
                "admin@gmail.com",
                "passwordHash",
                UserRole.ADMIN
        );
        assertNotNull(user);
    }


    @Test
    public void testThatNeighbourUserCanBeCreated() {
        User user = new User(
                "John",
                "john@gmail.com",
                "passwordHash",
                UserRole.NEIGHBOUR
        );
        assertNotNull(user);
    }


    @Test
    public void testThatNullUserDetailsThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            new User(null, "admin@gmail.com", "passwordHash", UserRole.ADMIN);
        });
    }

    @Test
    public void testThatNeighbourDetailsCanBeUpdated() {
        Neighbour neighbour = new Neighbour("A01", true);
        neighbour.update("B02", false);
        assertEquals("B02", neighbour.getFlatNumber());
        assertFalse(neighbour.isActive());
    }

    @Test
    public void testThatEmptyFlatNumberThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Neighbour("", true);
        });
    }

    @Test
    public void testThatInvalidNeighbourUpdateThrowsException() {
        Neighbour neighbour = new Neighbour("A01", true);
        assertThrows(IllegalArgumentException.class, () -> {
            neighbour.update("", false);
        });
    }

    @Test
    public void testThatElectricityBillCalculatesTotalCorrectly() {
        ElectricityBill bill = new ElectricityBill(
                YearMonth.of(2026, 12),
                100,
                50
        );
        assertEquals(5000, bill.total(), 0.01);
    }

    @Test
    public void testThatNegativeElectricityBillUnitsThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            new ElectricityBill(YearMonth.of(2026, 12), -10, 50);
        });
    }

    @Test
    public void testThatNegativeElectricityCostThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            new ElectricityBill(YearMonth.of(2026, 12), 100, -50);
        });
    }

    @Test
    public void testThatUsageRecordCanBeCreated() {
        UsageRecord record = new UsageRecord(150);
        assertNotNull(record);
    }

    @Test
    public void testThatNegativeUsageRecordUnitsThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            new UsageRecord(-20);
        });
    }

    @Test
    public void testThatPaymentStartsAsPending() {
        Payment payment = new Payment(5000, LocalDateTime.now());
        assertEquals(PaymentStatus.PENDING, payment.getStatus());
    }

    @Test
    public void testThatPaymentCanBeConfirmed() {
        Payment payment = new Payment(5000, LocalDateTime.now());
        payment.confirm();
        assertEquals(PaymentStatus.CONFIRMED, payment.getStatus());
    }

    @Test
    public void testThatPaymentCanBeRejected() {
        Payment payment = new Payment(5000, LocalDateTime.now());
        payment.reject();
        assertEquals(PaymentStatus.REJECTED, payment.getStatus());
    }

    @Test
    public void testThatNegativePaymentThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Payment(-500, LocalDateTime.now());
        });
    }

    @Test
    public void testThatZeroPaymentThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Payment(0, LocalDateTime.now());
        });
    }

    @Test
    public void testThatNullPaymentDateThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Payment(5000, null);
        });
    }

}
