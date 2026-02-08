package com.godeltech.currency.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Response containing exchange rates for a base currency.
 */
@Schema(description = "Exchange rates response for a base currency")
public class ExchangeRatesResponse {

    @Schema(description = "Base currency code (ISO 4217)", example = "USD")
    private String baseCurrency;
    
    @Schema(description = "Timestamp when rates were last updated", example = "2026-02-08T12:00:00")
    private LocalDateTime lastUpdated;
    
    @Schema(description = "List of exchange rates for all target currencies")
    private List<ExchangeRateDto> rates;

    public ExchangeRatesResponse() {
    }

    public String getBaseCurrency() {
        return baseCurrency;
    }

    public void setBaseCurrency(String baseCurrency) {
        this.baseCurrency = baseCurrency;
    }

    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public List<ExchangeRateDto> getRates() {
        return rates;
    }

    public void setRates(List<ExchangeRateDto> rates) {
        this.rates = rates;
    }
}
