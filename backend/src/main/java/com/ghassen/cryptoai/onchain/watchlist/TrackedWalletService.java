package com.ghassen.cryptoai.onchain.watchlist;

import com.ghassen.cryptoai.onchain.domain.TrackedWallet;
import com.ghassen.cryptoai.onchain.domain.TrackedWalletRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class TrackedWalletService {

    private final TrackedWalletRepository repo;

    public List<TrackedWallet> findAll() {
        return repo.findAll();
    }

    public List<TrackedWallet> findActive() {
        return repo.findByActiveTrue();
    }

    public Optional<TrackedWallet> findByAddress(String address, String chain) {
        return repo.findByAddressAndChain(address, chain);
    }

    @Transactional
    public TrackedWallet addWallet(String address, String chain, String label, String entity, String category) {
        Optional<TrackedWallet> existing = repo.findByAddressAndChain(address, chain);
        if (existing.isPresent()) {
            TrackedWallet w = existing.get();
            w.setActive(true);
            w.setLabel(label);
            w.setEntity(entity);
            w.setCategory(category);
            return repo.save(w);
        }
        return repo.save(TrackedWallet.builder()
                .address(address)
                .chain(chain)
                .label(label)
                .entity(entity)
                .category(category)
                .active(true)
                .build());
    }

    @Transactional
    public boolean deactivate(String address, String chain) {
        Optional<TrackedWallet> opt = repo.findByAddressAndChain(address, chain);
        if (opt.isEmpty()) return false;
        TrackedWallet w = opt.get();
        w.setActive(false);
        repo.save(w);
        return true;
    }
}
