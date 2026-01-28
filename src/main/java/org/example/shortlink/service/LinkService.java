package org.example.shortlink.service;

import org.example.shortlink.model.Link;
import org.example.shortlink.model.User;
import org.example.shortlink.repository.LinkRepository;
import org.example.shortlink.util.ConfigLoader;
import org.example.shortlink.util.Shortener;
import org.example.shortlink.util.Validator;

import java.awt.*;
import java.net.URI;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class LinkService {
    private final LinkRepository linkRepository;
    private final UserService userService;

    public LinkService(LinkRepository linkRepository, UserService userService) {
        this.linkRepository = linkRepository;
        this.userService = userService;
    }

    public String createShortLink(String originalUrl, UUID userId, int maxClicks) {
        if (!Validator.isValidUrl(originalUrl)) {
            throw new IllegalArgumentException("Invalid URL");
        }
        if (!Validator.isValidMaxClicks(maxClicks)) {
            throw new IllegalArgumentException("Max clicks must be >= 0");
        }

        User user = userService.getOrCreateUser(userId);
        String shortCode = Shortener.generateShortCode(originalUrl, userId);
        while (linkRepository.findByShortCode(shortCode).isPresent()) {
            shortCode = Shortener.generateShortCode(originalUrl + System.nanoTime(), userId); // Avoid collisions
        }

        long ttl = ConfigLoader.getDefaultTtlSeconds();
        Link link = new Link(originalUrl, shortCode, userId, maxClicks, ttl);
        linkRepository.save(link);
        user.addLink(link);
        return shortCode;
    }

    public void redirect(String shortCode, UUID userId) throws Exception {
        Optional<Link> optLink = linkRepository.findByShortCode(shortCode);
        if (optLink.isEmpty()) {
            System.out.println("Notification: Link not found.");
            return;
        }
        Link link = optLink.get();

        if (!link.getUserId().equals(userId)) {
            throw new SecurityException("Access denied: Not your link.");
        }

        if (link.isExpired()) {
            System.out.println("Notification: Link has expired.");
            linkRepository.delete(shortCode);
            return;
        }
        if (link.isClickLimitReached()) {
            System.out.println("Notification: Click limit reached.");
            return;
        }

        link.incrementClicks();
        Desktop.getDesktop().browse(new URI(link.getOriginalUrl()));
    }

    public void editMaxClicks(String shortCode, UUID userId, int newMaxClicks) {
        if (!Validator.isValidMaxClicks(newMaxClicks)) {
            throw new IllegalArgumentException("Invalid max clicks");
        }
        Optional<Link> optLink = linkRepository.findByShortCode(shortCode);
        if (optLink.isEmpty() || !optLink.get().getUserId().equals(userId)) {
            throw new SecurityException("Access denied or link not found.");
        }
        optLink.get().setMaxClicks(newMaxClicks);
    }

    public void deleteLink(String shortCode, UUID userId) {
        Optional<Link> optLink = linkRepository.findByShortCode(shortCode);
        if (optLink.isEmpty() || !optLink.get().getUserId().equals(userId)) {
            throw new SecurityException("Access denied or link not found.");
        }
        linkRepository.delete(shortCode);
    }

    public List<Link> getUserLinks(UUID userId) {
        User user = userService.findUser(userId);
        if (user == null) {
            throw new IllegalArgumentException("User not found");
        }
        return user.getLinks();
    }

    public void cleanupExpiredLinks() {
        linkRepository.getAll().entrySet().removeIf(entry -> {
            if (entry.getValue().isExpired()) {
                System.out.println("Notification: Deleting expired link: " + entry.getKey());
                return true;
            }
            return false;
        });
    }
}