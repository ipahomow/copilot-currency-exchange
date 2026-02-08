package com.godeltech.currency.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDateTime;

/**
 * DTO for currency information.
 */
@Schema(description = "Currency information")
public class CurrencyDto {

    @Schema(description = "Unique identifier of the currency", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotBlank(message = "Currency code is required")
    @Pattern(regexp = "^[A-Z]{3}$", message = "Currency code must be 3 uppercase letters (ISO 4217)")
    @Schema(description = "ISO 4217 currency code (3 uppercase letters)", example = "USD", requiredMode = Schema.RequiredMode.REQUIRED)
    private String code;

    @NotBlank(message = "Currency name is required")
    @Schema(description = "Full name of the currency", example = "United States Dollar", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @Schema(description = "Whether the currency is enabled for exchange rate updates", example = "true")
    private Boolean enabled;
    
    @Schema(description = "Timestamp when the currency was created", example = "2026-02-08T12:00:00", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createdAt;

    public CurrencyDto() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Boolean getEnabled() {
        return enabled;
    }

    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
