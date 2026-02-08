package com.godeltech.currency.repository;

import com.godeltech.currency.model.ExchangeRate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ExchangeRateRepository extends JpaRepository<ExchangeRate, Long> {

    Optional<ExchangeRate> findByCurrencyCodeAndBaseCurrency(String currencyCode, String baseCurrency);

    List<ExchangeRate> findByBaseCurrency(String baseCurrency);

    List<ExchangeRate> findByCurrencyCode(String currencyCode);

    void deleteByCurrencyCode(String currencyCode);

    void deleteByBaseCurrency(String baseCurrency);
}
