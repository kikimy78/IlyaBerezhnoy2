package org.example.shortlink.scheduler;

import org.example.shortlink.service.LinkService;
import org.example.shortlink.util.ConfigLoader;

import java.util.Timer;
import java.util.TimerTask;

public class CleanupScheduler {
    private final Timer timer = new Timer(true);

    public CleanupScheduler(LinkService linkService) {
        int interval = ConfigLoader.getCleanupIntervalMinutes() * 60 * 1000;
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                linkService.cleanupExpiredLinks();
            }
        }, interval, interval);
    }
}