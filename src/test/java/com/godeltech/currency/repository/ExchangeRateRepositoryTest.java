package com.godeltech.currency.repository;

import com.godeltech.currency.model.ExchangeRate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@Testcontainers
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ExchangeRateRepositoryTest {

    @Autowired
    private ExchangeRateRepository exchangeRateRepository;

    @Test
    void shouldSaveExchangeRate() {
        // Given
        ExchangeRate rate = new ExchangeRate();
        rate.setCurrencyCode("EUR");
        rate.setRate(new BigDecimal("0.85"));
        rate.setBaseCurrency("USD");
        rate.setLastUpdated(LocalDateTime.now());

        // When
        ExchangeRate saved = exchangeRateRepository.save(rate);

        // Then
        assertThat(saved).isNotNull();
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCurrencyCode()).isEqualTo("EUR");
        assertThat(saved.getRate()).isEqualByComparingTo(new BigDecimal("0.85"));
        assertThat(saved.getBaseCurrency()).isEqualTo("USD");
        assertThat(saved.getLastUpdated()).isNotNull();
    }

    @Test
    void shouldFindByCurrencyCodeAndBaseCurrency() {
        // Given
        ExchangeRate rate = new ExchangeRate();
        rate.setCurrencyCode("GBP");
        rate.setRate(new BigDecimal("0.75"));
        rate.setBaseCurrency("USD");
        exchangeRateRepository.save(rate);

        // When
        Optional<ExchangeRate> found = exchangeRateRepository
                .findByCurrencyCodeAndBaseCurrency("GBP", "USD");

        // Then
        assertThat(found).isPresent();
        assertThat(found.get().getCurrencyCode()).isEqualTo("GBP");
        assertThat(found.get().getBaseCurrency()).isEqualTo("USD");
        assertThat(found.get().getRate()).isEqualByComparingTo(new BigDecimal("0.75"));
    }

    @Test
    void shouldReturnEmptyWhenPairNotFound() {
        // When
        Optional<ExchangeRate> found = exchangeRateRepository
                .findByCurrencyCodeAndBaseCurrency("XXX", "YYY");

        // Then
        assertThat(found).isEmpty();
    }

    @Test
    void shouldFindAllRatesByBaseCurrency() {
        // Given
        ExchangeRate eurToUsd = new ExchangeRate();
        eurToUsd.setCurrencyCode("EUR");
        eurToUsd.setRate(new BigDecimal("0.85"));
        eurToUsd.setBaseCurrency("USD");

        ExchangeRate gbpToUsd = new ExchangeRate();
        gbpToUsd.setCurrencyCode("GBP");
        gbpToUsd.setRate(new BigDecimal("0.75"));
        gbpToUsd.setBaseCurrency("USD");

        ExchangeRate eurToGbp = new ExchangeRate();
        eurToGbp.setCurrencyCode("EUR");
        eurToGbp.setRate(new BigDecimal("1.13"));
        eurToGbp.setBaseCurrency("GBP");

        exchangeRateRepository.saveAll(List.of(eurToUsd, gbpToUsd, eurToGbp));

        // When
        List<ExchangeRate> usdRates = exchangeRateRepository.findByBaseCurrency("USD");

        // Then
        assertThat(usdRates).hasSize(2);
        assertThat(usdRates)
                .extracting(ExchangeRate::getCurrencyCode)
                .containsExactlyInAnyOrder("EUR", "GBP");
    }

    @Test
    void shouldFindAllRatesByCurrencyCode() {
        // Given
        ExchangeRate eurToUsd = new ExchangeRate();
        eurToUsd.setCurrencyCode("EUR");
        eurToUsd.setRate(new BigDecimal("0.85"));
        eurToUsd.setBaseCurrency("USD");

        ExchangeRate eurToGbp = new ExchangeRate();
        eurToGbp.setCurrencyCode("EUR");
        eurToGbp.setRate(new BigDecimal("1.13"));
        eurToGbp.setBaseCurrency("GBP");

        ExchangeRate gbpToUsd = new ExchangeRate();
        gbpToUsd.setCurrencyCode("GBP");
        gbpToUsd.setRate(new BigDecimal("0.75"));
        gbpToUsd.setBaseCurrency("USD");

        exchangeRateRepository.saveAll(List.of(eurToUsd, eurToGbp, gbpToUsd));

        // When
        List<ExchangeRate> eurRates = exchangeRateRepository.findByCurrencyCode("EUR");

        // Then
        assertThat(eurRates).hasSize(2);
        assertThat(eurRates)
                .extracting(ExchangeRate::getBaseCurrency)
                .containsExactlyInAnyOrder("USD", "GBP");
    }

    @Test
    void shouldPreventDuplicateCurrencyCodeAndBaseCurrencyPair() {
        // Given
        ExchangeRate rate1 = new ExchangeRate();
        rate1.setCurrencyCode("EUR");
        rate1.setRate(new BigDecimal("0.85"));
        rate1.setBaseCurrency("USD");
        exchangeRateRepository.save(rate1);

        ExchangeRate rate2 = new ExchangeRate();
        rate2.setCurrencyCode("EUR");
        rate2.setRate(new BigDecimal("0.86"));
        rate2.setBaseCurrency("USD");

        // When & Then
        assertThatThrownBy(() -> {
            exchangeRateRepository.save(rate2);
            exchangeRateRepository.flush();
        }).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldAllowSameCurrencyCodeWithDifferentBaseCurrency() {
        // Given
        ExchangeRate eurToUsd = new ExchangeRate();
        eurToUsd.setCurrencyCode("EUR");
        eurToUsd.setRate(new BigDecimal("0.85"));
        eurToUsd.setBaseCurrency("USD");

        ExchangeRate eurToGbp = new ExchangeRate();
        eurToGbp.setCurrencyCode("EUR");
        eurToGbp.setRate(new BigDecimal("1.13"));
        eurToGbp.setBaseCurrency("GBP");

        // When
        exchangeRateRepository.saveAll(List.of(eurToUsd, eurToGbp));
        List<ExchangeRate> saved = exchangeRateRepository.findByCurrencyCode("EUR");

        // Then
        assertThat(saved).hasSize(2);
    }

    @Test
    void shouldDeleteByCurrencyCode() {
        // Given
        ExchangeRate eurToUsd = new ExchangeRate();
        eurToUsd.setCurrencyCode("EUR");
        eurToUsd.setRate(new BigDecimal("0.85"));
        eurToUsd.setBaseCurrency("USD");

        ExchangeRate eurToGbp = new ExchangeRate();
        eurToGbp.setCurrencyCode("EUR");
        eurToGbp.setRate(new BigDecimal("1.13"));
        eurToGbp.setBaseCurrency("GBP");

        exchangeRateRepository.saveAll(List.of(eurToUsd, eurToGbp));

        // When
        exchangeRateRepository.deleteByCurrencyCode("EUR");
        exchangeRateRepository.flush();

        // Then
        assertThat(exchangeRateRepository.findByCurrencyCode("EUR")).isEmpty();
    }

    @Test
    void shouldDeleteByBaseCurrency() {
        // Given
        ExchangeRate eurToUsd = new ExchangeRate();
        eurToUsd.setCurrencyCode("EUR");
        eurToUsd.setRate(new BigDecimal("0.85"));
        eurToUsd.setBaseCurrency("USD");

        ExchangeRate gbpToUsd = new ExchangeRate();
        gbpToUsd.setCurrencyCode("GBP");
        gbpToUsd.setRate(new BigDecimal("0.75"));
        gbpToUsd.setBaseCurrency("USD");

        exchangeRateRepository.saveAll(List.of(eurToUsd, gbpToUsd));

        // When
        exchangeRateRepository.deleteByBaseCurrency("USD");
        exchangeRateRepository.flush();

        // Then
        assertThat(exchangeRateRepository.findByBaseCurrency("USD")).isEmpty();
    }

    @Test
    void shouldUpdateExistingRate() {
        // Given
        ExchangeRate rate = new ExchangeRate();
        rate.setCurrencyCode("JPY");
        rate.setRate(new BigDecimal("110.50"));
        rate.setBaseCurrency("USD");

        ExchangeRate saved = exchangeRateRepository.save(rate);

        // When
        saved.setRate(new BigDecimal("111.00"));
        ExchangeRate updated = exchangeRateRepository.save(saved);

        // Then
        assertThat(updated.getRate()).isEqualByComparingTo(new BigDecimal("111.00"));
        assertThat(updated.getId()).isEqualTo(saved.getId());
    }

    @Test
    void shouldSetLastUpdatedAutomatically() {
        // Given
        ExchangeRate rate = new ExchangeRate();
        rate.setCurrencyCode("CAD");
        rate.setRate(new BigDecimal("1.25"));
        rate.setBaseCurrency("USD");

        // When
        ExchangeRate saved = exchangeRateRepository.save(rate);

        // Then
        assertThat(saved.getLastUpdated()).isNotNull();
    }
}
