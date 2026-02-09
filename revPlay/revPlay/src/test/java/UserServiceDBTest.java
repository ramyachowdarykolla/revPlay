
import com.revplay.model.User;
import com.revplay.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class UserServiceDBTest {

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService();
    }

    @Test
    void testLoginSuccess() {
        // Replace with a real user from your DB
        String email = "i@gmail.com";
        String password = "i";

        User user = userService.login(email, password);

        assertNotNull(user, "User should be found");
        assertEquals(email, user.getEmail());
        System.out.println("Login successful: " + user);
    }

    @Test
    void testLoginFailure() {
        String email = "wrong@gmail.com";
        String password = "wrong";

        User user = userService.login(email, password);

        assertNull(user, "No user should be returned for wrong credentials");
        System.out.println("Login failed as expected for invalid credentials");
    }
}
