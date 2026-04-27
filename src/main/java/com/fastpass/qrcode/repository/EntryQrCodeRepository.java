package com.fastpass.qrcode.repository;

import com.fastpass.qrcode.entity.EntryQrCode;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EntryQrCodeRepository extends JpaRepository<EntryQrCode, Long> {

    Optional<EntryQrCode> findByQrToken(String qrToken);

    Optional<EntryQrCode> findByQueueEntryId(Long queueEntryId);

    boolean existsByQrToken(String qrToken);
}
