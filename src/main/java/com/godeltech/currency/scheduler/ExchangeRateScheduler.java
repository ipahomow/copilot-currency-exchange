package com.godeltech.currency.scheduler;

import com.godeltech.currency.service.ExchangeRateService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Scheduler for automatic exchange rate updates.
 */
@Component
public class ExchangeRateScheduler {

    private static final Logger log = LoggerFactory.getLogger(ExchangeRateScheduler.class);

    private final ExchangeRateService exchangeRateService;

    public ExchangeRateScheduler(ExchangeRateService exchangeRateService) {
        this.exchangeRateService = exchangeRateService;
    }

    /**
     * Update rates when application starts.
     */
    @EventListener(ApplicationReadyEvent.class)
    public void updateRatesOnStartup() {
        log.info("Application started - updating exchange rates");
        try {
            exchangeRateService.updateAllRates();
            log.info("Initial exchange rates update completed");
        } catch (Exception e) {
            log.error("Failed to update exchange rates on startup: {}", e.getMessage());
        }
    }

    /**
     * Update rates every hour (cron: 0 minutes, 0 seconds, every hour).
     */
    @Scheduled(cron = "${exchange.rates.update.cron:0 0 * * * *}")
    public void updateRatesScheduled() {
        log.info("Scheduled exchange rates update triggered");
        try {
            exchangeRateService.updateAllRates();
            log.info("Scheduled exchange rates update completed");
        } catch (Exception e) {
            log.error("Failed to update exchange rates in scheduled task: {}", e.getMessage());
        }
    }
}
