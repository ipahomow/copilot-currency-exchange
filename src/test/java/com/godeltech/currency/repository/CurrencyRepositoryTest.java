package com.godeltech.currency.repository;

import com.godeltech.currency.model.Currency;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@Testcontainers
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class CurrencyRepositoryTest {

    @Autowired
    private CurrencyRepository currencyRepository;

    @Test
    void shouldSaveCurrency() {
        // Given
        Currency currency = new Currency();
        currency.setCode("USD");
        currency.setName("US Dollar");
        currency.setEnabled(true);

        // When
        Currency saved = currencyRepository.save(currency);

        // Then
        assertThat(saved).isNotNull();
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCode()).isEqualTo("USD");
        assertThat(saved.getName()).isEqualTo("US Dollar");
        assertThat(saved.getEnabled()).isTrue();
        assertThat(saved.getCreatedAt()).isNotNull();
    }

    @Test
    void shouldFindByCode() {
        // Given
        Currency currency = new Currency();
        currency.setCode("EUR");
        currency.setName("Euro");
        currencyRepository.save(currency);

        // When
        Optional<Currency> found = currencyRepository.findByCode("EUR");

        // Then
        assertThat(found).isPresent();
        assertThat(found.get().getCode()).isEqualTo("EUR");
        assertThat(found.get().getName()).isEqualTo("Euro");
    }

    @Test
    void shouldReturnEmptyWhenCodeNotFound() {
        // When
        Optional<Currency> found = currencyRepository.findByCode("XXX");

        // Then
        assertThat(found).isEmpty();
    }

    @Test
    void shouldCheckIfCodeExists() {
        // Given
        Currency currency = new Currency();
        currency.setCode("GBP");
        currency.setName("British Pound");
        currencyRepository.save(currency);

        // When & Then
        assertThat(currencyRepository.existsByCode("GBP")).isTrue();
        assertThat(currencyRepository.existsByCode("XXX")).isFalse();
    }

    @Test
    void shouldFindOnlyEnabledCurrencies() {
        // Given
        Currency enabled1 = new Currency();
        enabled1.setCode("USD");
        enabled1.setName("US Dollar");
        enabled1.setEnabled(true);
        
        Currency enabled2 = new Currency();
        enabled2.setCode("EUR");
        enabled2.setName("Euro");
        enabled2.setEnabled(true);
        
        Currency disabled = new Currency();
        disabled.setCode("GBP");
        disabled.setName("British Pound");
        disabled.setEnabled(false);

        currencyRepository.saveAll(List.of(enabled1, enabled2, disabled));

        // When
        List<Currency> enabledCurrencies = currencyRepository.findByEnabledTrue();

        // Then
        assertThat(enabledCurrencies).hasSize(2);
        assertThat(enabledCurrencies)
                .extracting(Currency::getCode)
                .containsExactlyInAnyOrder("USD", "EUR");
    }

    @Test
    void shouldPreventDuplicateCodes() {
        // Given
        Currency currency1 = new Currency();
        currency1.setCode("USD");
        currency1.setName("US Dollar");
        currencyRepository.save(currency1);

        Currency currency2 = new Currency();
        currency2.setCode("USD");
        currency2.setName("United States Dollar");

        // When & Then
        assertThatThrownBy(() -> {
            currencyRepository.save(currency2);
            currencyRepository.flush();
        }).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldDeleteByCode() {
        // Given
        Currency currency = new Currency();
        currency.setCode("JPY");
        currency.setName("Japanese Yen");
        currencyRepository.save(currency);

        // When
        currencyRepository.deleteByCode("JPY");
        currencyRepository.flush();

        // Then
        assertThat(currencyRepository.findByCode("JPY")).isEmpty();
    }

    @Test
    void shouldSetCreatedAtAutomatically() {
        // Given
        Currency currency = new Currency();
        currency.setCode("CAD");
        currency.setName("Canadian Dollar");

        // When
        Currency saved = currencyRepository.save(currency);

        // Then
        assertThat(saved.getCreatedAt()).isNotNull();
    }

    @Test
    void shouldSetEnabledToTrueByDefault() {
        // Given
        Currency currency = new Currency();
        currency.setCode("AUD");
        currency.setName("Australian Dollar");

        // When
        Currency saved = currencyRepository.save(currency);

        // Then
        assertThat(saved.getEnabled()).isTrue();
    }
}
