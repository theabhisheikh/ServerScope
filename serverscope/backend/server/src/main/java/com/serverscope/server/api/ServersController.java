package com.serverscope.server.api;

import com.serverscope.server.api.dto.CustomerDto;
import com.serverscope.server.api.dto.ServerDto;
import com.serverscope.server.api.error.ApiNotFoundException;
import com.serverscope.server.domain.SsCustomer;
import com.serverscope.server.domain.SsServer;
import com.serverscope.server.repository.CustomerRepository;
import com.serverscope.server.repository.ServerRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
public class ServersController {

    private final CustomerRepository customerRepository;
    private final ServerRepository serverRepository;

    public ServersController(CustomerRepository customerRepository,
                             ServerRepository serverRepository) {
        this.customerRepository = customerRepository;
        this.serverRepository = serverRepository;
    }

    @GetMapping("/api/customers")
    public List<CustomerDto> getCustomers() {
        return customerRepository.findAllByOrderByNameAsc()
                .stream()
                .map(this::toCustomerDto)
                .collect(Collectors.toList());
    }

    @GetMapping("/api/servers")
    public List<ServerDto> getServers(@RequestParam("customer_code") String customerCode) {
        SsCustomer customer = customerRepository.findByCode(customerCode)
                .orElseThrow(() -> new ApiNotFoundException("Customer not found: " + customerCode));

        List<SsServer> servers = serverRepository.findByCustomerIdOrderByHostnameAsc(customer.getId());
        return servers.stream().map(this::toServerDto).collect(Collectors.toList());
    }

    private CustomerDto toCustomerDto(SsCustomer c) {
        return new CustomerDto(c.getId(), c.getCode(), c.getName(), c.getDescription());
    }

    private ServerDto toServerDto(SsServer s) {
        return new ServerDto(
                s.getId(),
                s.getCode(),
                s.getHostname(),
                s.getIpAddressPrivate(),
                s.getIpAddressPublic()
        );
    }
}
