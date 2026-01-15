package com.evandersondev.jbank.controller.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public record DepositMoneyDto(
        @NotNull @DecimalMin("10.00") BigDecimal value) {
}
