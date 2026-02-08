package com.godeltech.currency.controller;

import com.godeltech.currency.dto.ExchangeRatesResponse;
import com.godeltech.currency.service.ExchangeRateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for exchange rates.
 */
@RestController
@RequestMapping("/api/rates")
@Tag(name = "Exchange Rates", description = "APIs for fetching and updating currency exchange rates")
public class ExchangeRateController {

    private final ExchangeRateService exchangeRateService;

    public ExchangeRateController(ExchangeRateService exchangeRateService) {
        this.exchangeRateService = exchangeRateService;
    }

    /**
     * Get exchange rates for a specific base currency.
     *
     * @param base base currency code (default: USD)
     * @return exchange rates response
     */
    @Operation(summary = "Get exchange rates", description = "Retrieve exchange rates for a specific base currency. Returns detailed information including timestamps and all available currency pairs.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved exchange rates"),
            @ApiResponse(responseCode = "404", description = "No exchange rates found for the specified base currency", content = @Content)
    })
    @GetMapping
    public ResponseEntity<ExchangeRatesResponse> getRates(
            @Parameter(description = "Base currency code (ISO 4217)", example = "USD")
            @RequestParam(defaultValue = "USD") String base) {
        ExchangeRatesResponse response = exchangeRateService.getRatesByBaseCurrency(base);
        return ResponseEntity.ok(response);
    }

    /**
     * Manually trigger rate update for a specific base currency.
     *
     * @param base base currency code
     * @return no content
     */
    @Operation(summary = "Manually update rates", description = "Manually trigger an exchange rate update for a specific base currency. Normally rates are updated automatically on startup and hourly.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Exchange rates updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid or unsupported base currency", content = @Content)
    })
    @PostMapping("/update")
    public ResponseEntity<Void> updateRates(
            @Parameter(description = "Base currency code (ISO 4217)", example = "USD", required = true)
            @RequestParam String base) {
        exchangeRateService.updateRatesForBaseCurrency(base);
        return ResponseEntity.noContent().build();
    }
}
