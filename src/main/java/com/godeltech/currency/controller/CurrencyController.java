package com.godeltech.currency.controller;

import com.godeltech.currency.dto.CurrencyDto;
import com.godeltech.currency.service.CurrencyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for currency management.
 */
@RestController
@RequestMapping("/api/currencies")
@Tag(name = "Currency Management", description = "APIs for managing base currencies")
public class CurrencyController {

    private final CurrencyService currencyService;

    public CurrencyController(CurrencyService currencyService) {
        this.currencyService = currencyService;
    }

    /**
     * Add a new currency.
     *
     * @param dto currency data
     * @return created currency
     */
    @Operation(summary = "Add a new currency", description = "Add a new base currency to the system. Currency code must be 3 uppercase letters (ISO 4217).")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Currency created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid currency data", content = @Content),
            @ApiResponse(responseCode = "409", description = "Currency already exists", content = @Content)
    })
    @PostMapping
    public ResponseEntity<CurrencyDto> addCurrency(@Valid @RequestBody CurrencyDto dto) {
        CurrencyDto created = currencyService.addCurrency(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * Get all enabled currencies.
     *
     * @return list of enabled currencies
     */
    @Operation(summary = "Get all enabled currencies", description = "Retrieve a list of all enabled base currencies in the system.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved list of currencies")
    })
    @GetMapping
    public ResponseEntity<List<CurrencyDto>> getEnabledCurrencies() {
        List<CurrencyDto> currencies = currencyService.getEnabledCurrencies();
        return ResponseEntity.ok(currencies);
    }

    /**
     * Get currency by code.
     *
     * @param code currency code
     * @return currency data
     */
    @Operation(summary = "Get currency by code", description = "Retrieve details of a specific currency by its ISO 4217 code.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved currency"),
            @ApiResponse(responseCode = "404", description = "Currency not found", content = @Content)
    })
    @GetMapping("/{code}")
    public ResponseEntity<CurrencyDto> getCurrency(@PathVariable String code) {
        CurrencyDto currency = currencyService.getCurrency(code);
        return ResponseEntity.ok(currency);
    }

    /**
     * Remove a currency.
     *
     * @param code currency code
     * @return no content
     */
    @Operation(summary = "Delete a currency", description = "Remove a currency from the system by its ISO 4217 code.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Currency deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Currency not found", content = @Content)
    })
    @DeleteMapping("/{code}")
    public ResponseEntity<Void> removeCurrency(@PathVariable String code) {
        currencyService.removeCurrency(code);
        return ResponseEntity.noContent().build();
    }
}
