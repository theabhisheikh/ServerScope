package com.serverscope.server.repository;

import com.serverscope.server.domain.SsServerVolume;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ServerVolumeRepository extends JpaRepository<SsServerVolume, Long> {

    List<SsServerVolume> findByServerIdAndCaptureId(Long serverId, Long captureId);
}
