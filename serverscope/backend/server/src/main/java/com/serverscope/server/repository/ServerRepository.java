package com.serverscope.server.repository;

import com.serverscope.server.domain.SsServer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ServerRepository extends JpaRepository<SsServer, Long> {

    List<SsServer> findByCustomerIdOrderByHostnameAsc(Long customerId);

    Optional<SsServer> findByCustomerIdAndCode(Long customerId, String code);
}
