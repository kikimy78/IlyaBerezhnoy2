package shortlink.service;

import org.example.shortlink.model.Link;
import org.example.shortlink.repository.LinkRepository;
import org.example.shortlink.repository.UserRepository;
import org.example.shortlink.service.UserService;
import org.example.shortlink.service.LinkService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class LinkServiceTest {
    private LinkService linkService;
    private UserService userService;
    private LinkRepository linkRepository;
    private UUID userId;

    @BeforeEach
    void setUp() {
        linkRepository = new LinkRepository();
        UserRepository userRepo = new UserRepository();
        userService = new UserService(userRepo);
        linkService = new LinkService(linkRepository, userService);
        userId = UUID.randomUUID();
    }

    @Test
    void createShortLink_validUrlAndParams_createsLink() {
        String shortCode = linkService.createShortLink("https://example.com", userId, 5);
        assertNotNull(shortCode);
        assertTrue(linkRepository.findByShortCode(shortCode).isPresent());
    }

    @Test
    void createShortLink_invalidUrl_throwsException() {
        assertThrows(IllegalArgumentException.class, () ->
                linkService.createShortLink("invalid_url", userId, 5)
        );
    }

    @Test
    void createShortLink_negativeMaxClicks_throwsException() {
        assertThrows(IllegalArgumentException.class, () ->
                linkService.createShortLink("https://example.com", userId, -1)
        );
    }

    @Test
    void createShortLink_uniqueForDifferentUsers() {
        UUID userId2 = UUID.randomUUID();
        String shortCode1 = linkService.createShortLink("https://example.com", userId, 5);
        String shortCode2 = linkService.createShortLink("https://example.com", userId2, 5);
        assertNotEquals(shortCode1, shortCode2);
    }

    @Test
    void redirect_validLink_incrementsClicks() throws Exception {
        String shortCode = linkService.createShortLink("https://example.com", userId, 5);

        linkService.redirect(shortCode, userId);
        Link link = linkRepository.findByShortCode(shortCode).orElseThrow();
        assertEquals(1, link.getCurrentClicks());
        assertFalse(link.isClickLimitReached());
    }

    @Test
    void redirect_clickLimitReached_doesNotIncrement() throws Exception {
        String shortCode = linkService.createShortLink("https://example.com", userId, 1);

        // Первый клик
        linkService.redirect(shortCode, userId);
        Link link = linkRepository.findByShortCode(shortCode).orElseThrow();
        assertEquals(1, link.getCurrentClicks());
        assertTrue(link.isClickLimitReached());

        // Второй клик не увеличивает счетчик
        linkService.redirect(shortCode, userId);
        assertEquals(1, link.getCurrentClicks(), "Clicks should not exceed maxClicks");
    }

    @Test
    void redirect_wrongUser_throwsSecurityException() {
        String shortCode = linkService.createShortLink("https://example.com", userId, 5);
        UUID wrongUser = UUID.randomUUID();
        assertThrows(SecurityException.class, () -> linkService.redirect(shortCode, wrongUser));
    }

    @Test
    void editMaxClicks_valid_updatesLink() {
        String shortCode = linkService.createShortLink("https://example.com", userId, 5);
        linkService.editMaxClicks(shortCode, userId, 10);
        Link link = linkRepository.findByShortCode(shortCode).orElseThrow();
        assertEquals(10, link.getMaxClicks());
    }

    @Test
    void editMaxClicks_wrongUser_throwsSecurityException() {
        String shortCode = linkService.createShortLink("https://example.com", userId, 5);
        UUID wrongUser = UUID.randomUUID();
        assertThrows(SecurityException.class, () -> linkService.editMaxClicks(shortCode, wrongUser, 10));
    }

    @Test
    void deleteLink_valid_deletes() {
        String shortCode = linkService.createShortLink("https://example.com", userId, 5);
        linkService.deleteLink(shortCode, userId);
        assertFalse(linkRepository.findByShortCode(shortCode).isPresent());
    }

    @Test
    void deleteLink_wrongUser_throwsSecurityException() {
        String shortCode = linkService.createShortLink("https://example.com", userId, 5);
        UUID wrongUser = UUID.randomUUID();
        assertThrows(SecurityException.class, () -> linkService.deleteLink(shortCode, wrongUser));
    }

    @Test
    void getUserLinks_returnsLinks() {
        linkService.createShortLink("https://example.com", userId, 5);
        linkService.createShortLink("https://example2.com", userId, 5);
        assertEquals(2, linkService.getUserLinks(userId).size());
    }
}
