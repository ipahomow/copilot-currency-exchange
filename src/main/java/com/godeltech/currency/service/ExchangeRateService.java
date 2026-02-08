package com.godeltech.currency.service;

import com.godeltech.currency.client.ExchangeRateClient;
import com.godeltech.currency.dto.ExchangeRateDto;
import com.godeltech.currency.dto.ExchangeRatesResponse;
import com.godeltech.currency.exception.CurrencyNotFoundException;
import com.godeltech.currency.model.ExchangeRate;
import com.godeltech.currency.repository.CurrencyRepository;
import com.godeltech.currency.repository.ExchangeRateRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service for managing exchange rates.
 */
@Service
@Transactional
public class ExchangeRateService {

    private static final Logger log = LoggerFactory.getLogger(ExchangeRateService.class);

    private final ExchangeRateRepository exchangeRateRepository;
    private final CurrencyRepository currencyRepository;
    private final ExchangeRateClient exchangeRateClient;

    public ExchangeRateService(ExchangeRateRepository exchangeRateRepository,
                               CurrencyRepository currencyRepository,
                               ExchangeRateClient exchangeRateClient) {
        this.exchangeRateRepository = exchangeRateRepository;
        this.currencyRepository = currencyRepository;
        this.exchangeRateClient = exchangeRateClient;
    }

    /**
     * Update exchange rates for all enabled base currencies.
     * On failure, retains the last known rates.
     */
    public void updateAllRates() {
        List<String> enabledCurrencies = currencyRepository.findByEnabledTrue().stream()
                .map(c -> c.getCode())
                .filter(exchangeRateClient::supportsBaseCurrency)
                .collect(Collectors.toList());

        log.info("Updating exchange rates for {} base currencies", enabledCurrencies.size());

        for (String baseCurrency : enabledCurrencies) {
            try {
                updateRatesForBaseCurrency(baseCurrency);
            } catch (Exception e) {
                log.error("Failed to update rates for base currency {}: {}. Keeping last known rates.",
                        baseCurrency, e.getMessage());
            }
        }
    }

    /**
     * Update exchange rates for a specific base currency.
     *
     * @param baseCurrency base currency code
     */
    public void updateRatesForBaseCurrency(String baseCurrency) {
        String upperBaseCurrency = baseCurrency.toUpperCase();

        if (!exchangeRateClient.supportsBaseCurrency(upperBaseCurrency)) {
            throw new IllegalArgumentException("Base currency " + upperBaseCurrency + " is not supported");
        }

        Map<String, BigDecimal> rates = exchangeRateClient.fetchRates(upperBaseCurrency);
        log.debug("Fetched {} rates for base currency {}", rates.size(), upperBaseCurrency);

        for (Map.Entry<String, BigDecimal> entry : rates.entrySet()) {
            String currencyCode = entry.getKey();
            BigDecimal rate = entry.getValue();

            ExchangeRate exchangeRate = exchangeRateRepository
                    .findByCurrencyCodeAndBaseCurrency(currencyCode, upperBaseCurrency)
                    .orElse(new ExchangeRate());

            exchangeRate.setCurrencyCode(currencyCode);
            exchangeRate.setBaseCurrency(upperBaseCurrency);
            exchangeRate.setRate(rate);

            exchangeRateRepository.save(exchangeRate);
        }

        log.info("Updated {} exchange rates for base currency {}", rates.size(), upperBaseCurrency);
    }

    /**
     * Get exchange rates for a specific base currency.
     *
     * @param baseCurrency base currency code
     * @return exchange rates response
     */
    @Transactional(readOnly = true)
    public ExchangeRatesResponse getRatesByBaseCurrency(String baseCurrency) {
        String upperBaseCurrency = baseCurrency.toUpperCase();

        List<ExchangeRate> rates = exchangeRateRepository.findByBaseCurrency(upperBaseCurrency);

        if (rates.isEmpty()) {
            throw new CurrencyNotFoundException("No exchange rates found for base currency " + upperBaseCurrency);
        }

        ExchangeRatesResponse response = new ExchangeRatesResponse();
        response.setBaseCurrency(upperBaseCurrency);
        response.setRates(rates.stream()
                .map(this::toDto)
                .collect(Collectors.toList()));

        // Set lastUpdated to the most recent update time
        LocalDateTime mostRecent = rates.stream()
                .map(ExchangeRate::getLastUpdated)
                .max(LocalDateTime::compareTo)
                .orElse(null);
        response.setLastUpdated(mostRecent);

        return response;
    }

    private ExchangeRateDto toDto(ExchangeRate exchangeRate) {
        ExchangeRateDto dto = new ExchangeRateDto();
        dto.setCurrencyCode(exchangeRate.getCurrencyCode());
        dto.setRate(exchangeRate.getRate());
        dto.setBaseCurrency(exchangeRate.getBaseCurrency());
        dto.setLastUpdated(exchangeRate.getLastUpdated());
        return dto;
    }
}
