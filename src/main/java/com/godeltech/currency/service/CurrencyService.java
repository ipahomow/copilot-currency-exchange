package com.godeltech.currency.service;

import com.godeltech.currency.dto.CurrencyDto;
import com.godeltech.currency.exception.CurrencyAlreadyExistsException;
import com.godeltech.currency.exception.CurrencyNotFoundException;
import com.godeltech.currency.model.Currency;
import com.godeltech.currency.repository.CurrencyRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for managing currencies.
 */
@Service
@Transactional
public class CurrencyService {

    private static final Logger log = LoggerFactory.getLogger(CurrencyService.class);

    private final CurrencyRepository currencyRepository;

    public CurrencyService(CurrencyRepository currencyRepository) {
        this.currencyRepository = currencyRepository;
    }

    /**
     * Add a new currency to the system.
     *
     * @param dto currency information
     * @return created currency
     * @throws CurrencyAlreadyExistsException if currency code already exists
     */
    public CurrencyDto addCurrency(CurrencyDto dto) {
        String code = dto.getCode().toUpperCase();
        
        if (currencyRepository.existsByCode(code)) {
            throw new CurrencyAlreadyExistsException("Currency with code " + code + " already exists");
        }

        Currency currency = new Currency();
        currency.setCode(code);
        currency.setName(dto.getName());

        Currency saved = currencyRepository.save(currency);
        log.info("Added new currency: {}", code);

        return toDto(saved);
    }

    /**
     * Remove a currency from the system.
     *
     * @param code currency code
     * @throws CurrencyNotFoundException if currency not found
     */
    public void removeCurrency(String code) {
        String upperCode = code.toUpperCase();
        
        if (!currencyRepository.existsByCode(upperCode)) {
            throw new CurrencyNotFoundException("Currency with code " + upperCode + " not found");
        }

        currencyRepository.deleteByCode(upperCode);
        log.info("Removed currency: {}", upperCode);
    }

    /**
     * Get all enabled currencies.
     *
     * @return list of enabled currencies
     */
    @Transactional(readOnly = true)
    public List<CurrencyDto> getEnabledCurrencies() {
        return currencyRepository.findByEnabledTrue().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Get currency by code.
     *
     * @param code currency code
     * @return currency DTO
     * @throws CurrencyNotFoundException if currency not found
     */
    @Transactional(readOnly = true)
    public CurrencyDto getCurrency(String code) {
        String upperCode = code.toUpperCase();
        return currencyRepository.findByCode(upperCode)
                .map(this::toDto)
                .orElseThrow(() -> new CurrencyNotFoundException("Currency with code " + upperCode + " not found"));
    }

    private CurrencyDto toDto(Currency currency) {
        CurrencyDto dto = new CurrencyDto();
        dto.setId(currency.getId());
        dto.setCode(currency.getCode());
        dto.setName(currency.getName());
        dto.setEnabled(currency.getEnabled());
        dto.setCreatedAt(currency.getCreatedAt());
        return dto;
    }
}
