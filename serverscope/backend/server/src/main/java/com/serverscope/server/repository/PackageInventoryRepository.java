package com.serverscope.server.repository;

import com.serverscope.server.domain.SsPackageInventory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PackageInventoryRepository extends JpaRepository<SsPackageInventory, Long> {

    List<SsPackageInventory> findByServerIdAndCaptureId(Long serverId, Long captureId);
}
