package com.acciojobs.bookmyshow.repository;

import com.acciojobs.bookmyshow.entity.BmsAccount;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BmsAccountRepository extends JpaRepository<BmsAccount, Long> {
}
