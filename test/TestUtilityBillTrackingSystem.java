import com.friendlyNeighbours.data.models.*;
import com.friendlyNeighbours.data.repositories.AllocationRepository;
import com.friendlyNeighbours.data.repositories.Database;
import com.friendlyNeighbours.data.repositories.NeighbourRepository;
import com.friendlyNeighbours.data.repositories.UserRepository;
import com.friendlyNeighbours.dtos.requests.RegisterRequest;
import com.friendlyNeighbours.services.BillingService;
import com.friendlyNeighbours.services.PaymentService;
import com.friendlyNeighbours.services.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class TestUtilityBillTrackingSystem {
    private UserService users;
    private BillingService billing;
    private PaymentService payments;
    private final YearMonth jan = YearMonth.of(2026, 1);

    @BeforeEach
    void setUp() {
        Database database = new Database();
        UserRepository userRepo = new UserRepository(database);
        NeighbourRepository neighbourRepo = new NeighbourRepository(database);
        AllocationRepository allocationRepo = new AllocationRepository(database);
        users = new UserService(userRepo, neighbourRepo);
        billing = new BillingService(neighbourRepo, allocationRepo);
        payments = new PaymentService(allocationRepo);
    }

    private static BigDecimal database(String string) {
        return new BigDecimal(string);
    }

    private static void assertMoney(String expected, BigDecimal actual) {
        assertEquals(0, database(expected).compareTo(actual), "expected " + expected + " but was " + actual);
    }

    private static User user(String email) {
        return new User("Test", email, "hash", UserRole.NEIGHBOUR);
    }

    private Neighbour addFlat(String email, int adults, int children) {
        users.addNeighbour(new RegisterRequest("N", email, "secret1", "F-" + email, adults, children));
        return users.neighbours().get(users.neighbours().size() - 1);
    }

    private Bill totalBill(BillType type, String total) {
        return new Bill(type, type.name(), jan, SplitMethod.TOTAL_SPLIT, database(total), null);
    }

    private BillAllocation allocation(String due) {
        return new BillAllocation(new Neighbour(user("a@x.com"), "A1", 1, 0), totalBill(BillType.WASTE, "10000"), database(due));
    }

    @Test
    public void testThatAnAdminUserCanBeCreated() {
        assertEquals(UserRole.ADMIN, new User("Admin", "admin@gmail.com", "hash", UserRole.ADMIN).getRole());
    }
    @Test
    public void testThatAUserWithoutANameIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new User(null, "a@x.com", "hash", UserRole.ADMIN));
    }

    @Test
    public void testThatABlankEmailIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new User("A", " ", "hash", UserRole.ADMIN));
    }

    @Test
    public void testThatAnEmailWithoutAtSignIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new User("A", "nope", "hash", UserRole.ADMIN));
    }

    @Test
    public void testThatAChildCountsAsHalfAnAdult() {
        assertMoney("3", new Neighbour(user("a@x.com"), "A1", 2, 2).weightedPeople());
    }
    @Test
    public void testThatANeighbourCanBeUpdated() {
        Neighbour n = new Neighbour(user("a@x.com"), "A1", 1, 0);
        n.update("B2", 2, 1, false);
        assertEquals("B2", n.getFlatNumber());
        assertFalse(n.isActive());
    }

    @Test
    public void testThatABlankFlatNumberIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Neighbour(user("a@x.com"), "", 1, 0));
    }

    @Test
    public void testThatAFlatWithZeroAdultsIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Neighbour(user("a@x.com"), "A1", 0, 2));
    }

    @Test
    public void testThatNegativeChildrenAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Neighbour(user("a@x.com"), "A1", 1, -1));
    }

    @Test
    public void testThatAnInvalidNeighbourUpdateIsRejected() {
        Neighbour n = new Neighbour(user("a@x.com"), "A1", 1, 0);
        assertThrows(IllegalArgumentException.class, () -> n.update("", 1, 0, true));
    }

    @Test
    public void testThatABillOfZeroIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> totalBill(BillType.WASTE, "0"));
    }

    @Test
    public void testThatAUsageBillNeedsACostPerUnit() {
        assertThrows(IllegalArgumentException.class, () ->
                new Bill(BillType.ELECTRICITY, "E", jan, SplitMethod.BY_USAGE, database("100"), null));
    }

    @Test
    public void testThatANewPaymentStartsAsPending() {
        assertEquals(PaymentStatus.PENDING, new Payment(database("500")).getStatus());
    }

    @Test
    public void testThatAPaymentCanBeConfirmedOrRejected() {
        Payment firstPayment = new Payment(database("500")), secondPayment = new Payment(database("500"));
        firstPayment.confirm();
        secondPayment.reject();
        assertEquals(PaymentStatus.CONFIRMED, firstPayment.getStatus());
        assertEquals(PaymentStatus.REJECTED, secondPayment.getStatus());
    }

    @Test
    public void testThatZeroOrNegativePaymentsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Payment(database("0")));
        assertThrows(IllegalArgumentException.class, () -> new Payment(database("-5")));
    }

    @Test
    public void testThatABillWithNoPaymentsIsUnpaid() {
        BillAllocation allocation = allocation("10000");
        assertMoney("10000", allocation.getBalance());
        assertEquals(BillStatus.UNPAID, allocation.getStatus());
    }

    @Test
    public void testThatAPartPaymentLeavesABalance() {
        BillAllocation allocation = allocation("10000");
        Payment payment = new Payment(database("4000"));
        allocation.getPayments().add(payment);
        payment.confirm();
        assertMoney("4000", allocation.getAmountPaid());
        assertMoney("6000", allocation.getBalance());
        assertEquals(BillStatus.PARTIALLY_PAID, allocation.getStatus());
    }

    @Test
    public void testThatAFullPaymentMarksTheBillAsPaid() {
        BillAllocation allocation = allocation("10000");
        Payment payment = new Payment(database("10000"));
        allocation.getPayments().add(payment);
        payment.confirm();
        assertEquals(BillStatus.PAID, allocation.getStatus());
    }

    @Test
    public void testThatPendingAndRejectedPaymentsDoNotCountAsPaid() {
        BillAllocation allocation = allocation("10000");
        Payment pending = new Payment(database("1000")), rejected = new Payment(database("2000"));
        allocation.getPayments().addAll(List.of(pending, rejected));
        rejected.reject();
        assertMoney("0", allocation.getAmountPaid());
    }

    @Test
    public void testThatANegativeAmountDueIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> allocation("-1"));
    }

    @Test
    public void testThatATotalBillIsSharedByFamilySize() {
        Neighbour a = addFlat("a@x.com", 2, 2);
        Neighbour b = addFlat("b@x.com", 1, 0);
        billing.createBill(totalBill(BillType.WASTE, "4000"), List.of(a, b), Map.of());
        assertMoney("3000", billing.allocationsFor(a).get(0).getAmountDue());
        assertMoney("1000", billing.allocationsFor(b).get(0).getAmountDue());
    }

    @Test
    public void testThatSharesAlwaysAddUpToTheTotal() {
        Neighbour a = addFlat("a@x.com", 1, 0), b = addFlat("b@x.com", 1, 0), c = addFlat("c@x.com", 1, 0);
        billing.createBill(totalBill(BillType.WATER, "100"), List.of(a, b, c), Map.of());
        BigDecimal sum = billing.allocations().stream().map(BillAllocation::getAmountDue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        assertMoney("100", sum);
    }

    @Test
    public void testThatAPerPersonBillSkipsExemptFlats() {
        Neighbour a = addFlat("a@x.com", 2, 2);
        Neighbour b = addFlat("b@x.com", 1, 0);
        Bill security = new Bill(BillType.SECURITY, "SECURITY", jan, SplitMethod.PER_PERSON, database("500"), null);
        billing.createBill(security, List.of(a), Map.of());
        assertMoney("1500", billing.allocationsFor(a).get(0).getAmountDue());
        assertTrue(billing.allocationsFor(b).isEmpty());
    }

    @Test
    public void testThatAUsageBillUsesEachFlatsReading() {
        Neighbour a = addFlat("a@x.com", 1, 0), b = addFlat("b@x.com", 1, 0);
        Bill e = new Bill(BillType.ELECTRICITY, "ELECTRICITY", jan, SplitMethod.BY_USAGE, database("100"), database("100"));
        billing.createBill(e, List.of(a, b), Map.of(a, database("40"), b, database("60")));
        assertMoney("4000", billing.allocationsFor(a).get(0).getAmountDue());
    }

    @Test
    public void testThatReadingsThatDoNotMatchTheTotalAreRejected() {
        Neighbour a = addFlat("a@x.com", 1, 0), b = addFlat("b@x.com", 1, 0);
        Bill e = new Bill(BillType.ELECTRICITY, "ELECTRICITY", jan, SplitMethod.BY_USAGE, database("100"), database("100"));
        assertThrows(IllegalArgumentException.class,
                () -> billing.createBill(e, List.of(a, b), Map.of(a, database("40"), b, database("30"))));
        assertTrue(billing.allocations().isEmpty());
    }

    @Test
    public void testThatTheSameBillCannotBeCreatedTwice() {
        Neighbour a = addFlat("a@x.com", 1, 0);
        billing.createBill(totalBill(BillType.WASTE, "100"), List.of(a), Map.of());
        assertThrows(IllegalArgumentException.class,
                () -> billing.createBill(totalBill(BillType.WASTE, "100"), List.of(a), Map.of()));
    }

}
