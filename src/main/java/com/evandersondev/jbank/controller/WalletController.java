package com.evandersondev.jbank.controller;

import java.net.URI;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.evandersondev.jbank.controller.dto.CreateWalletDto;
import com.evandersondev.jbank.controller.dto.DepositMoneyDto;
import com.evandersondev.jbank.controller.dto.StatementDto;
import com.evandersondev.jbank.service.WalletService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/wallets")
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    @PostMapping
    public ResponseEntity<Void> createWallet(@RequestBody @Valid CreateWalletDto dto) {
        var wallet = this.walletService.createWallet(dto);

        return ResponseEntity.created(URI.create("/wallets/" + wallet.getWalletId().toString())).build();
    }

    @DeleteMapping("/{walletId}")
    public ResponseEntity<Void> deleteWallet(@PathVariable("walletId") UUID walletId) {
        var walletDeleted = this.walletService.deleteWallet(walletId);

        return walletDeleted
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @PostMapping("/{walletId}/deposits")
    public ResponseEntity<Void> depositMoney(
            @PathVariable("walletId") UUID walletId,
            @RequestBody @Valid DepositMoneyDto dto,
            HttpServletRequest request) {
        this.walletService.depositMoney(
                walletId, dto, request.getAttribute("x-user-ip").toString());

        return ResponseEntity.ok().build();
    }

    @GetMapping("/{walletId}/statements")
    public ResponseEntity<StatementDto> getStatements(
            @PathVariable("walletId") UUID walletId,
            @RequestParam(value = "page", defaultValue = "0") Integer page,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        var statement = this.walletService.getStatements(walletId, page, pageSize);

        return ResponseEntity.ok(statement);
    }

}
