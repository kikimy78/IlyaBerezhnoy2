package shortlink.integration;

import org.example.shortlink.model.Link;
import org.example.shortlink.model.User;
import org.example.shortlink.repository.LinkRepository;
import org.example.shortlink.repository.UserRepository;
import org.example.shortlink.service.LinkService;
import org.example.shortlink.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class AppIntegrationTest {

    private LinkService linkService;
    private UserService userService;
    private LinkRepository linkRepository;
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        userRepository = new UserRepository();
        linkRepository = new LinkRepository();
        userService = new UserService(userRepository);
        linkService = new LinkService(linkRepository, userService);
    }

    @Test
    void createUserAndLink() {
        UUID userId = userService.generateUserId();
        User user = userService.getOrCreateUser(userId);

        String shortCode = linkService.createShortLink("https://example.com", userId, 5);
        Link link = linkRepository.findByShortCode(shortCode).orElseThrow();

        assertEquals(userId, link.getUserId());
        assertEquals("https://example.com", link.getOriginalUrl());
        assertEquals(5, link.getMaxClicks());
        assertEquals(0, link.getCurrentClicks());
    }

    @Test
    void multipleUsersUniqueLinks() {
        UUID user1 = userService.generateUserId();
        UUID user2 = userService.generateUserId();

        String code1 = linkService.createShortLink("https://example.com", user1, 5);
        String code2 = linkService.createShortLink("https://example.com", user2, 5);

        assertNotEquals(code1, code2);
        assertTrue(linkRepository.findByShortCode(code1).isPresent());
        assertTrue(linkRepository.findByShortCode(code2).isPresent());
    }

    @Test
    void redirectAndClickLimit() throws Exception {
        UUID userId = userService.generateUserId();
        String shortCode = linkService.createShortLink("https://example.com", userId, 1);

        Link link = linkRepository.findByShortCode(shortCode).orElseThrow();
        assertFalse(link.isClickLimitReached());

        linkService.redirect(shortCode, userId);
        assertEquals(1, link.getCurrentClicks());
        assertTrue(link.isClickLimitReached());


        linkService.redirect(shortCode, userId);
        assertEquals(1, link.getCurrentClicks());
    }

    @Test
    void editMaxClicks() {
        UUID userId = userService.generateUserId();
        String shortCode = linkService.createShortLink("https://example.com", userId, 5);

        linkService.editMaxClicks(shortCode, userId, 10);
        Link link = linkRepository.findByShortCode(shortCode).orElseThrow();
        assertEquals(10, link.getMaxClicks());
    }

    @Test
    void deleteLink() {
        UUID userId = userService.generateUserId();
        String shortCode = linkService.createShortLink("https://example.com", userId, 5);

        linkService.deleteLink(shortCode, userId);
        assertFalse(linkRepository.findByShortCode(shortCode).isPresent());
    }

    @Test
    void ttlExpiration() throws Exception {
        UUID userId = userService.generateUserId();
        String shortCode = linkService.createShortLink("https://example.com", userId, 5);

        Link link = linkRepository.findByShortCode(shortCode).orElseThrow();


        setPrivateField(link, "ttlSeconds", 1L);
        setPrivateField(link, "createdAt", Instant.now().minusSeconds(2));

        linkService.cleanupExpiredLinks();
        assertFalse(linkRepository.findByShortCode(shortCode).isPresent());
    }

    @Test
    void accessDeniedForWrongUser() {
        UUID user1 = userService.generateUserId();
        UUID user2 = userService.generateUserId();

        String shortCode = linkService.createShortLink("https://example.com", user1, 5);

        // Попытка редактирования другим пользователем
        Exception ex1 = assertThrows(SecurityException.class,
                () -> linkService.editMaxClicks(shortCode, user2, 10));
        assertTrue(ex1.getMessage().contains("Access denied"));

        // Попытка удаления другим пользователем
        Exception ex2 = assertThrows(SecurityException.class,
                () -> linkService.deleteLink(shortCode, user2));
        assertTrue(ex2.getMessage().contains("Access denied"));

        // Попытка редиректа другим пользователем
        Exception ex3 = assertThrows(SecurityException.class,
                () -> linkService.redirect(shortCode, user2));
        assertTrue(ex3.getMessage().contains("Access denied"));
    }

    @Test
    void getUserLinks() {
        UUID userId = userService.generateUserId();
        linkService.createShortLink("https://example1.com", userId, 5);
        linkService.createShortLink("https://example2.com", userId, 5);

        List<Link> links = linkService.getUserLinks(userId);
        assertEquals(2, links.size());
    }

    // Utility
    private void setPrivateField(Object obj, String fieldName, Object value) throws Exception {
        Field field = obj.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(obj, value);
    }
}
