package com.serverscope.server.repository;

import com.serverscope.server.domain.SsServerSpec;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ServerSpecRepository extends JpaRepository<SsServerSpec, Long> {

    List<SsServerSpec> findByServerIdAndCaptureId(Long serverId, Long captureId);
}
