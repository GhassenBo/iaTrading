package com.ghassen.cryptoai.onchain.domain;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TrackedWalletRepository extends JpaRepository<TrackedWallet, Long> {

    List<TrackedWallet> findByActiveTrue();

    List<TrackedWallet> findByChainAndActiveTrue(String chain);

    Optional<TrackedWallet> findByAddressAndChain(String address, String chain);
}
