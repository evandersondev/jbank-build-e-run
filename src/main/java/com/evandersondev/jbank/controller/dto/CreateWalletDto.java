package com.evandersondev.jbank.controller.dto;

import org.hibernate.validator.constraints.br.CPF;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CreateWalletDto(
                @CPF @NotBlank String cpf,
                @Email @NotBlank String email,
                @NotBlank String name) {
}
