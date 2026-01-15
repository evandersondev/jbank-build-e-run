package com.evandersondev.jbank.controller.dto;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public record TransferMoneyDto(
        @NotNull UUID sender,
        @NotNull UUID receiver,
        @NotNull @DecimalMin("0.01") BigDecimal value) {

}
