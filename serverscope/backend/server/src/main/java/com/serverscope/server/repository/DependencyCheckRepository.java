package com.serverscope.server.repository;

import com.serverscope.server.domain.SsDependencyCheck;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DependencyCheckRepository extends JpaRepository<SsDependencyCheck, Long> {

    List<SsDependencyCheck> findByServerIdAndCaptureId(Long serverId, Long captureId);
}
