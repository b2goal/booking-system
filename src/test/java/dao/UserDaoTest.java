package dao;

import com.jitsu.booking.dao.UserDao;
import com.jitsu.booking.model.User;
import com.jitsu.booking.util.Constants;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import util.TestDatabaseUtil;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class UserDaoTest {

    private final UserDao userDao = new UserDao();
    private final String TEST_USERNAME = "mapperTestUser";
    private User createdUser;

    @BeforeAll
    void setupAll() {
        // 1. SETUP: Create a user with known properties directly in the DB.
        this.createdUser = userDao.createUser(
                TEST_USERNAME,
                "mapperTestPass",
                Constants.AppRoles.DRIVER
        );
    }

    @AfterAll
    void tearDownAll() {
        // 4. TEARDOWN: Clean up the user from the database.
        TestDatabaseUtil.deleteUsersByNames(List.of(TEST_USERNAME));
    }

    @Test
    void findByName_shouldCorrectlyMapAllFields() {
        // 2. EXECUTE: Use the DAO method which internally uses our ResultSetMapper.
        Optional<User> foundUserOpt = userDao.findByName(TEST_USERNAME);

        // 3. ASSERT: Verify that the mapping was successful.
        assertTrue(foundUserOpt.isPresent(), "User should be found in the database.");

        User foundUser = foundUserOpt.get();
        assertNotNull(foundUser, "Found user object should not be null.");

        // Assert that every field was mapped correctly.
        assertEquals(createdUser.getId(), foundUser.getId(), "ID should be mapped correctly.");
        assertEquals(createdUser.getUsername(), foundUser.getUsername(), "Username should be mapped correctly.");
        assertEquals(createdUser.getRole(), foundUser.getRole(), "Role should be mapped correctly.");
        assertNotNull(foundUser.getPasswordHash(), "Password hash should not be null.");
    }
}