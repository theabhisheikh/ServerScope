package com.serverscope.server.repository;

import com.serverscope.server.domain.SsCaptureSession;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CaptureSessionRepository extends JpaRepository<SsCaptureSession, Long> {

    Optional<SsCaptureSession> findTop1ByServerIdOrderByStartedAtDesc(Long serverId);

    List<SsCaptureSession> findByServerIdOrderByStartedAtDesc(Long serverId, Pageable pageable);

    Optional<SsCaptureSession> findByIdAndServerId(Long id, Long serverId);
}
