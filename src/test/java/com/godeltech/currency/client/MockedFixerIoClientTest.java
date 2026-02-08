package com.godeltech.currency.client;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;

class MockedFixerIoClientTest {

    private MockedFixerIoClient client;

    @BeforeEach
    void setUp() {
        client = new MockedFixerIoClient();
    }

    @Test
    void shouldFetchRatesForUSD() {
        // When
        Map<String, BigDecimal> rates = client.fetchRates("USD");

        // Then
        assertThat(rates).isNotEmpty();
        assertThat(rates).containsKey("USD");
        assertThat(rates).containsKey("EUR");
        assertThat(rates).containsKey("GBP");
        assertThat(rates).containsKey("JPY");
        
        // Base currency should always be 1.0
        assertThat(rates.get("USD")).isEqualByComparingTo(BigDecimal.ONE);
        
        // All rates should be positive
        rates.values().forEach(rate -> 
            assertThat(rate).isGreaterThan(BigDecimal.ZERO)
        );
    }

    @Test
    void shouldFetchRatesForEUR() {
        // When
        Map<String, BigDecimal> rates = client.fetchRates("EUR");

        // Then
        assertThat(rates).isNotEmpty();
        assertThat(rates).containsKey("EUR");
        assertThat(rates).containsKey("USD");
        assertThat(rates.get("EUR")).isEqualByComparingTo(BigDecimal.ONE);
    }

    @Test
    void shouldFetchRatesForGBP() {
        // When
        Map<String, BigDecimal> rates = client.fetchRates("GBP");

        // Then
        assertThat(rates).isNotEmpty();
        assertThat(rates).containsKey("GBP");
        assertThat(rates.get("GBP")).isEqualByComparingTo(BigDecimal.ONE);
    }

    @Test
    void shouldFetchRatesForJPY() {
        // When
        Map<String, BigDecimal> rates = client.fetchRates("JPY");

        // Then
        assertThat(rates).isNotEmpty();
        assertThat(rates).containsKey("JPY");
        assertThat(rates.get("JPY")).isEqualByComparingTo(BigDecimal.ONE);
    }

    @Test
    void shouldHaveRealisticRates() {
        // When
        Map<String, BigDecimal> rates = client.fetchRates("USD");

        // Then - EUR/USD should be roughly between 0.7 and 1.0
        BigDecimal eurRate = rates.get("EUR");
        assertThat(eurRate).isBetween(
            new BigDecimal("0.70"),
            new BigDecimal("1.00")
        );

        // GBP/USD should be roughly between 0.6 and 0.9
        BigDecimal gbpRate = rates.get("GBP");
        assertThat(gbpRate).isBetween(
            new BigDecimal("0.60"),
            new BigDecimal("0.90")
        );
    }

    @Test
    void shouldReturnDifferentRatesOnSubsequentCalls() {
        // When
        Map<String, BigDecimal> rates1 = client.fetchRates("USD");
        Map<String, BigDecimal> rates2 = client.fetchRates("USD");

        // Then - Due to random variation, at least one rate should be different
        boolean hasDifference = rates1.entrySet().stream()
            .anyMatch(entry -> {
                BigDecimal rate1 = entry.getValue();
                BigDecimal rate2 = rates2.get(entry.getKey());
                return rate1.compareTo(rate2) != 0;
            });

        assertThat(hasDifference).isTrue();
    }

    @Test
    void shouldSupportMultipleBaseCurrencies() {
        // When & Then
        assertThat(client.supportsBaseCurrency("USD")).isTrue();
        assertThat(client.supportsBaseCurrency("EUR")).isTrue();
        assertThat(client.supportsBaseCurrency("GBP")).isTrue();
        assertThat(client.supportsBaseCurrency("JPY")).isTrue();
        assertThat(client.supportsBaseCurrency("CHF")).isTrue();
        assertThat(client.supportsBaseCurrency("CAD")).isTrue();
        assertThat(client.supportsBaseCurrency("AUD")).isTrue();
    }

    @Test
    void shouldNotSupportUnsupportedCurrency() {
        // When & Then
        assertThat(client.supportsBaseCurrency("XXX")).isFalse();
        assertThat(client.supportsBaseCurrency("ZZZ")).isFalse();
        assertThat(client.supportsBaseCurrency("ABC")).isFalse();
    }

    @Test
    void shouldThrowExceptionForUnsupportedBaseCurrency() {
        // When & Then
        assertThatThrownBy(() -> client.fetchRates("XXX"))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Unsupported base currency: XXX");
    }

    @Test
    void shouldIncludeAllMajorCurrenciesInResponse() {
        // When
        Map<String, BigDecimal> rates = client.fetchRates("USD");

        // Then - Should have at least 7 currencies (USD + 6 others)
        assertThat(rates).hasSizeGreaterThanOrEqualTo(7);
    }

    @Test
    void shouldReturnRatesWithCorrectPrecision() {
        // When
        Map<String, BigDecimal> rates = client.fetchRates("USD");

        // Then - All rates should have 6 decimal places
        rates.values().forEach(rate -> {
            assertThat(rate.scale()).isLessThanOrEqualTo(6);
            assertThat(rate).isNotNull();
        });
    }

    @Test
    void shouldHandleAllSupportedBaseCurrencies() {
        // Given
        String[] supportedCurrencies = {"USD", "EUR", "GBP", "JPY", "CHF", "CAD", "AUD"};

        // When & Then
        for (String currency : supportedCurrencies) {
            Map<String, BigDecimal> rates = client.fetchRates(currency);
            
            assertThat(rates).isNotEmpty();
            assertThat(rates).containsKey(currency);
            assertThat(rates.get(currency)).isEqualByComparingTo(BigDecimal.ONE);
        }
    }
}
