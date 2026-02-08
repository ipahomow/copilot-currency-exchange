package com.godeltech.currency.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "exchange_rates", 
       uniqueConstraints = {
           @UniqueConstraint(columnNames = {"currency_code", "base_currency"})
       },
       indexes = {
           @Index(name = "idx_currency_code", columnList = "currency_code"),
           @Index(name = "idx_base_currency", columnList = "base_currency"),
           @Index(name = "idx_last_updated", columnList = "last_updated")
       })
public class ExchangeRate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Currency code is required")
    @Pattern(regexp = "^[A-Z]{3}$", message = "Currency code must be 3 uppercase letters")
    @Column(name = "currency_code", nullable = false, length = 3)
    private String currencyCode;

    @NotNull(message = "Exchange rate is required")
    @Positive(message = "Exchange rate must be positive")
    @Column(nullable = false, precision = 19, scale = 6)
    private BigDecimal rate;

    @NotBlank(message = "Base currency is required")
    @Pattern(regexp = "^[A-Z]{3}$", message = "Base currency must be 3 uppercase letters")
    @Column(name = "base_currency", nullable = false, length = 3)
    private String baseCurrency;

    @NotNull(message = "Last updated timestamp is required")
    @Column(name = "last_updated", nullable = false)
    private LocalDateTime lastUpdated = LocalDateTime.now();

    public ExchangeRate() {
    }

    public ExchangeRate(Long id, String currencyCode, BigDecimal rate, String baseCurrency, LocalDateTime lastUpdated) {
        this.id = id;
        this.currencyCode = currencyCode;
        this.rate = rate;
        this.baseCurrency = baseCurrency;
        this.lastUpdated = lastUpdated;
    }

    @PrePersist
    @PreUpdate
    protected void onUpdate() {
        if (lastUpdated == null) {
            lastUpdated = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ExchangeRate that = (ExchangeRate) o;
        return Objects.equals(id, that.id) && Objects.equals(currencyCode, that.currencyCode) && Objects.equals(baseCurrency, that.baseCurrency);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, currencyCode, baseCurrency);
    }
}
