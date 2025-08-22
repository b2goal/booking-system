import com.jitsu.booking.dao.UserDao;
import com.jitsu.booking.service.AuthService;
import com.jitsu.booking.util.Constants;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import util.TestDatabaseUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class AuthServiceTest {
    private final UserDao userDao = new UserDao();
    private final AuthService authService = new AuthService(userDao);

    private final List<String> createdTestUsernames = new ArrayList<>();

    @BeforeEach
    void setUp() {
        String testUsername = "testDriver-" + System.currentTimeMillis(); // Ensure unique username
        userDao.createUser(testUsername, "securePassword123", Constants.AppRoles.DRIVER);
        createdTestUsernames.add(testUsername);
    }

    @AfterEach
    void tearDown() {
        TestDatabaseUtil.deleteUsersByNames(createdTestUsernames);
        createdTestUsernames.clear();
    }

    @Test
    void login_shouldSucceed_withCorrectCredentials() {
        String testUsername = createdTestUsernames.get(0);
        Optional<String> tokenOpt = authService.login(testUsername, "securePassword123");

        assertTrue(tokenOpt.isPresent());
    }

    @Test
    void login_shouldFail_withIncorrectPassword() {
        String testUsername = createdTestUsernames.get(0);
        Optional<String> tokenOpt = authService.login(testUsername, "wrongPassword");

        assertTrue(tokenOpt.isEmpty());
    }
}
