import com.friendlyNeighbours.Neighbour;
import com.friendlyNeighbours.User;
import com.friendlyNeighbours.UserRole;
import org.junit.jupiter.api.Test;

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

}
