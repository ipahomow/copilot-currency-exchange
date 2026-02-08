package com.godeltech.currency.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO for exchange rate information.
 */
@Schema(description = "Exchange rate for a specific currency pair")
public class ExchangeRateDto {

    @Schema(description = "Target currency code (ISO 4217)", example = "EUR")
    private String currencyCode;
    
    @Schema(description = "Exchange rate from base currency to target currency", example = "0.85")
    private BigDecimal rate;
    
    @Schema(description = "Base currency code (ISO 4217)", example = "USD")
    private String baseCurrency;
    
    @Schema(description = "Timestamp when the rate was last updated", example = "2026-02-08T12:00:00")
    private LocalDateTime lastUpdated;

    public ExchangeRateDto() {
    }

    public String getCurrencyCode() {
        return currencyCode;
    }

    public void setCurrencyCode(String currencyCode) {
        this.currencyCode = currencyCode;
    }

    public BigDecimal getRate() {
        return rate;
    }

    public void setRate(BigDecimal rate) {
        this.rate = rate;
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
}
