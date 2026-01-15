package com.evandersondev.jbank.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.evandersondev.jbank.controller.dto.TransferMoneyDto;
import com.evandersondev.jbank.entities.Transfer;
import com.evandersondev.jbank.entities.Wallet;
import com.evandersondev.jbank.exception.TransferException;
import com.evandersondev.jbank.exception.WalletNotFoundException;
import com.evandersondev.jbank.repository.TransferRepository;
import com.evandersondev.jbank.repository.WalletRepository;

@Service
public class TransferService {

    private final TransferRepository transferRepository;
    private final WalletRepository walletRepository;

    public TransferService(TransferRepository transferRepository, WalletRepository walletRepository) {
        this.transferRepository = transferRepository;
        this.walletRepository = walletRepository;
    }

    @Transactional
    public void transferMoney(TransferMoneyDto dto) {
        var sender = this.walletRepository.findById(dto.sender())
                .orElseThrow(() -> new WalletNotFoundException("Sender does not exist"));
        var receiver = this.walletRepository.findById(dto.receiver())
                .orElseThrow(() -> new WalletNotFoundException("Receiver does not exist"));

        if (sender.getBalance().compareTo(dto.value()) == -1) {
            throw new TransferException("Insufficient balance. you current balance is $" + sender.getBalance());
        }

        persistTransfer(dto, sender, receiver);
        updateWallets(dto, sender, receiver);
    }

    private void updateWallets(TransferMoneyDto dto, Wallet sender, Wallet receiver) {
        sender.setBalance(sender.getBalance().subtract(dto.value()));
        receiver.setBalance(receiver.getBalance().add(dto.value()));

        this.walletRepository.save(sender);
        this.walletRepository.save(receiver);
    }

    private void persistTransfer(TransferMoneyDto dto, Wallet sender, Wallet receiver) {
        var transfer = new Transfer();
        transfer.setSender(sender);
        transfer.setReceiver(receiver);
        transfer.setTransferValue(dto.value());
        transfer.setTransferDateTime(LocalDateTime.now());

        this.transferRepository.save(transfer);
    }

}
