package com.acciojobs.bookmyshow.repository;

import com.acciojobs.bookmyshow.entity.BmsCustomer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BmsCustomerRepository extends JpaRepository<BmsCustomer, Long> {
    boolean existsByEmail(String email);

    List<BmsCustomer> findAllByEmailIgnoreCase(String email);
}
// john --> john123@gmail.com | JOHN123@gmail.com | John123@gmail.com | JOhn123@gmail.com
