package shortlink.service;

import org.example.shortlink.repository.UserRepository;
import org.example.shortlink.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class UserServiceTest {
    private UserService userService;
    private UUID userId;

    @BeforeEach
    void setUp() {
        UserRepository userRepo = new UserRepository();
        userService = new UserService(userRepo);
        userId = UUID.randomUUID();
    }

    @Test
    void generateUserId_returnsUUID() {
        UUID id = userService.generateUserId();
        assertNotNull(id);
    }

    @Test
    void getOrCreateUser_createsNew() {
        assertNotNull(userService.getOrCreateUser(userId));
    }

    @Test
    void getOrCreateUser_returnsExisting() {
        userService.getOrCreateUser(userId);
        assertSame(userService.getOrCreateUser(userId), userService.findUser(userId));
    }

    @Test
    void findUser_returnsNullIfNotExists() {
        assertNull(userService.findUser(UUID.randomUUID()));
    }
}