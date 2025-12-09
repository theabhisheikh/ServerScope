package com.serverscope.server.repository;

import com.serverscope.server.domain.SsCustomer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CustomerRepository extends JpaRepository<SsCustomer, Long> {

    Optional<SsCustomer> findByCode(String code);

    Optional<SsCustomer> findByName(String name);

    List<SsCustomer> findAllByOrderByNameAsc();
}
