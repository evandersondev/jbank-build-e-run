package com.evandersondev.jbank.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.evandersondev.jbank.controller.dto.CreateWalletDto;
import com.evandersondev.jbank.controller.dto.DepositMoneyDto;
import com.evandersondev.jbank.controller.dto.PaginationDto;
import com.evandersondev.jbank.controller.dto.StatementDto;
import com.evandersondev.jbank.controller.dto.StatementItemDto;
import com.evandersondev.jbank.controller.dto.StatementOperation;
import com.evandersondev.jbank.controller.dto.WalletDto;
import com.evandersondev.jbank.entities.Deposit;
import com.evandersondev.jbank.entities.Wallet;
import com.evandersondev.jbank.exception.DeleteWalletException;
import com.evandersondev.jbank.exception.StatementException;
import com.evandersondev.jbank.exception.WalletDataAlreadyExistsException;
import com.evandersondev.jbank.exception.WalletNotFoundException;
import com.evandersondev.jbank.repository.DepositRepository;
import com.evandersondev.jbank.repository.WalletRepository;
import com.evandersondev.jbank.repository.dto.StatementView;

@Service
public class WalletService {

    private final WalletRepository walletRepository;
    private final DepositRepository depositRepository;

    public WalletService(WalletRepository walletRepository, DepositRepository depositRepository) {
        this.walletRepository = walletRepository;
        this.depositRepository = depositRepository;
    }

    public Wallet createWallet(CreateWalletDto dto) {
        var walletDb = this.walletRepository.findByCpfOrEmail(dto.cpf(), dto.email());

        if (walletDb.isPresent()) {
            throw new WalletDataAlreadyExistsException("Cpf or email already exists");
        }

        var wallet = new Wallet();
        wallet.setCpf(dto.cpf());
        wallet.setEmail(dto.email());
        wallet.setName(dto.name());
        wallet.setBalance(BigDecimal.ZERO);

        return this.walletRepository.save(wallet);

    }

    public boolean deleteWallet(UUID walletId) {
        var wallet = this.walletRepository.findById(walletId);

        if (wallet.isPresent()) {
            if (wallet.get().getBalance().compareTo(BigDecimal.ZERO) != 0) {
                throw new DeleteWalletException(
                        "The balance is not zero. The current amount is $" + wallet.get().getBalance());
            }

            this.walletRepository.delete(wallet.get());
        }

        return wallet.isPresent();
    }

    @Transactional
    public void depositMoney(UUID walletId, DepositMoneyDto dto, String ipAddress) {
        var wallet = this.walletRepository.findById(walletId)
                .orElseThrow(() -> new WalletNotFoundException("There is no wallet with id: " + walletId));

        var deposit = new Deposit();
        deposit.setWallet(wallet);
        deposit.setDepositValue(dto.value());
        deposit.setDepositDateTime(LocalDateTime.now());
        deposit.setIpAddress(ipAddress);

        this.depositRepository.save(deposit);

        wallet.setBalance(wallet.getBalance().add(dto.value()));
        this.walletRepository.save(wallet);
    }

    public StatementDto getStatements(UUID walletId, Integer page, Integer pageSize) {
        var wallet = this.walletRepository.findById(walletId)
                .orElseThrow(() -> new WalletNotFoundException("There is no wallet with id"));

        var pageRequest = PageRequest.of(
                page, pageSize, Sort.Direction.DESC, "statement_date_time");

        var statements = this.walletRepository.findStatements(walletId.toString(), pageRequest)
                .map(view -> mapToDto(walletId, view));

        return new StatementDto(
                new WalletDto(
                        wallet.getWalletId(),
                        wallet.getName(),
                        wallet.getEmail(),
                        wallet.getCpf(),
                        wallet.getBalance()),
                statements.getContent(),
                new PaginationDto(
                        statements.getNumber(),
                        statements.getSize(),
                        statements.getTotalElements(),
                        statements.getTotalPages()));
    }

    private StatementItemDto mapToDto(UUID walletId, StatementView view) {
        if (view.getType().equalsIgnoreCase("deposit")) {
            return mapToDeposit(view);
        }

        if (view.getType().equalsIgnoreCase("transfer")
                && view.getWalletSender().equalsIgnoreCase(walletId.toString())) {
            return mapWhenTransferSent(walletId, view);
        }

        if (view.getType().equalsIgnoreCase("transfer")
                && view.getWalletReceiver().equalsIgnoreCase(walletId.toString())) {
            return mapWhenTransferReceived(walletId, view);
        }

        throw new StatementException("invalid type " + view.getType());
    }

    private StatementItemDto mapWhenTransferReceived(UUID walletId, StatementView view) {
        return new StatementItemDto(
                view.getStatementId(),
                view.getType(),
                "money received from " + view.getWalletSender(),
                view.getStatementValue(),
                view.getStatementDateTime(),
                StatementOperation.CREDIT);
    }

    private StatementItemDto mapWhenTransferSent(UUID walletId, StatementView view) {
        return new StatementItemDto(
                view.getStatementId(),
                view.getType(),
                "money sent to " + view.getWalletReceiver(),
                view.getStatementValue(),
                view.getStatementDateTime(),
                StatementOperation.DEBIT);
    }

    private static final StatementItemDto mapToDeposit(StatementView view) {
        return new StatementItemDto(
                view.getStatementId(),
                view.getType(),
                "money deposit",
                view.getStatementValue(),
                view.getStatementDateTime(),
                StatementOperation.CREDIT);
    }

}
