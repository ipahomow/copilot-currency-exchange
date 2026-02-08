package com.godeltech.currency.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Mocked implementation of ExchangeRateClient for testing and development.
 * Returns realistic but randomized exchange rates.
 */
@Component
public class MockedFixerIoClient implements ExchangeRateClient {

    private static final Logger log = LoggerFactory.getLogger(MockedFixerIoClient.class);

    private static final List<String> SUPPORTED_BASE_CURRENCIES = List.of("USD", "EUR", "GBP", "JPY", "CHF", "CAD", "AUD");
    
    // Approximate real-world exchange rates (as of 2024) used as baseline
    private static final Map<String, Map<String, Double>> BASE_RATES = Map.of(
        "USD", Map.of("EUR", 0.85, "GBP", 0.75, "JPY", 110.0, "CHF", 0.88, "CAD", 1.25, "AUD", 1.35),
        "EUR", Map.of("USD", 1.18, "GBP", 0.88, "JPY", 129.5, "CHF", 1.04, "CAD", 1.47, "AUD", 1.59),
        "GBP", Map.of("USD", 1.33, "EUR", 1.14, "JPY", 147.0, "CHF", 1.18, "CAD", 1.67, "AUD", 1.80),
        "JPY", Map.of("USD", 0.0091, "EUR", 0.0077, "GBP", 0.0068, "CHF", 0.0080, "CAD", 0.0114, "AUD", 0.0123),
        "CHF", Map.of("USD", 1.14, "EUR", 0.96, "GBP", 0.85, "JPY", 125.0, "CAD", 1.42, "AUD", 1.53),
        "CAD", Map.of("USD", 0.80, "EUR", 0.68, "GBP", 0.60, "JPY", 88.0, "CHF", 0.70, "AUD", 1.08),
        "AUD", Map.of("USD", 0.74, "EUR", 0.63, "GBP", 0.56, "JPY", 81.5, "CHF", 0.65, "CAD", 0.93)
    );

    private final Random random = new Random();

    @Override
    public Map<String, BigDecimal> fetchRates(String baseCurrency) {
        if (!supportsBaseCurrency(baseCurrency)) {
            throw new IllegalArgumentException("Unsupported base currency: " + baseCurrency);
        }

        log.debug("Fetching mocked exchange rates for base currency: {}", baseCurrency);

        Map<String, BigDecimal> rates = new HashMap<>();
        
        // Always include the base currency with rate 1.0
        rates.put(baseCurrency, BigDecimal.ONE);

        // Get baseline rates and apply small random variation
        Map<String, Double> baselineRates = BASE_RATES.get(baseCurrency);
        
        for (Map.Entry<String, Double> entry : baselineRates.entrySet()) {
            String targetCurrency = entry.getKey();
            double baseRate = entry.getValue();
            
            // Add ±5% random variation to simulate market fluctuations
            double variation = 0.95 + (random.nextDouble() * 0.1); // 0.95 to 1.05
            double rate = baseRate * variation;
            
            rates.put(targetCurrency, BigDecimal.valueOf(rate).setScale(6, RoundingMode.HALF_UP));
        }

        log.info("Fetched {} exchange rates for base currency {}", rates.size(), baseCurrency);
        return rates;
    }

    @Override
    public boolean supportsBaseCurrency(String baseCurrency) {
        return SUPPORTED_BASE_CURRENCIES.contains(baseCurrency);
    }
}
