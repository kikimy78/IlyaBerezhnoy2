package org.example.shortlink;

import org.example.shortlink.repository.LinkRepository;
import org.example.shortlink.repository.UserRepository;
import org.example.shortlink.scheduler.CleanupScheduler;
import org.example.shortlink.service.LinkService;
import org.example.shortlink.service.UserService;


import java.util.Scanner;
import java.util.Scanner;
import java.util.UUID;

public class Main {
    private static UUID currentUserId = null;
    private static LinkService linkService;
    private static UserService userService;

    public static void main(String[] args) {
        UserRepository userRepo = new UserRepository();
        LinkRepository linkRepo = new LinkRepository();
        userService = new UserService(userRepo);
        linkService = new LinkService(linkRepo, userService);
        new CleanupScheduler(linkService);

        Scanner scanner = new Scanner(System.in);
        System.out.println("=== Добро пожаловать в Short Link Service ===");
        System.out.println("Введите help для списка команд");

        while (true) {
            System.out.print("> ");
            String input = scanner.nextLine().trim();
            String[] parts = input.split(" ");

            try {
                switch (parts[0].toLowerCase()) {
                    case "new_user":
                        currentUserId = userService.generateUserId();
                        System.out.println("New user created with ID: " + currentUserId);
                        break;
                    case "switch_user":
                        currentUserId = UUID.fromString(parts[1]);
                        if (userService.findUser(currentUserId) == null) {
                            System.out.println("User not found. Creating new one.");
                            userService.getOrCreateUser(currentUserId);
                        }
                        System.out.println("Switched to user: " + currentUserId);
                        break;
                    case "create":
                        ensureUserId();
                        String url = parts[1];
                        int maxClicks = Integer.parseInt(parts[2]);
                        String shortCode = linkService.createShortLink(url, currentUserId, maxClicks);
                        System.out.println("Short code: " + shortCode);
                        break;
                    case "redirect":
                        ensureUserId();
                        linkService.redirect(parts[1], currentUserId);
                        break;
                    case "edit":
                        ensureUserId();
                        linkService.editMaxClicks(parts[1], currentUserId, Integer.parseInt(parts[2]));
                        System.out.println("Updated.");
                        break;
                    case "delete":
                        ensureUserId();
                        linkService.deleteLink(parts[1], currentUserId);
                        System.out.println("Deleted.");
                        break;
                    case "list":
                        ensureUserId();
                        linkService.getUserLinks(currentUserId).forEach(link ->
                                System.out.println(link.getShortCode() + " -> " + link.getOriginalUrl() + " (clicks: " + link.getCurrentClicks() + "/" + link.getMaxClicks() + ")")
                        );
                        break;
                    case "help":
                        printHelp();
                        break;
                    case "exit":
                        System.exit(0);
                    default:
                        System.out.println("Unknown command. Type 'help' for info.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static void ensureUserId() {
        if (currentUserId == null) {
            currentUserId = userService.generateUserId();
            System.out.println("Generated new user ID: " + currentUserId);
        }
    }

    private static void printHelp() {
        System.out.println("\nКоманды:");
        System.out.println(" new_user — создать нового пользователя");
        System.out.println(" switch_user <uuid> — переключить пользователя");
        System.out.println(" create <url> <max_clicks> — создать короткую ссылку");
        System.out.println(" redirect <short_code> — открыть короткую ссылку");
        System.out.println(" edit <short_code> <new_max> — редактировать короткую ссылку");
        System.out.println(" delete <short_code> — удалить ссылку");
        System.out.println(" list — список ссылок");
        System.out.println(" help — справка");
        System.out.println(" exit — выход");
    }
}