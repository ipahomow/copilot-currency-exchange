package com.godeltech.currency.client;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Interface for fetching exchange rates from external providers.
 */
public interface ExchangeRateClient {

    /**
     * Fetch exchange rates for a given base currency.
     *
     * @param baseCurrency the base currency code (e.g., "USD")
     * @return map of currency codes to their exchange rates relative to the base currency
     */
    Map<String, BigDecimal> fetchRates(String baseCurrency);

    /**
     * Check if the client supports a given base currency.
     *
     * @param baseCurrency the base currency code to check
     * @return true if supported, false otherwise
     */
    boolean supportsBaseCurrency(String baseCurrency);
}
