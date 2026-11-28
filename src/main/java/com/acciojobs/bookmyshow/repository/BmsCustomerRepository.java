package com.acciojobs.bookmyshow.repository;

import com.acciojobs.bookmyshow.entity.BmsCustomer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BmsCustomerRepository extends JpaRepository<BmsCustomer, Long> {
    boolean existsByEmail(String email);
}
