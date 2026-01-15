package com.evandersondev.jbank.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.evandersondev.jbank.entities.Deposit;

public interface DepositRepository extends JpaRepository<Deposit, UUID> {
}
