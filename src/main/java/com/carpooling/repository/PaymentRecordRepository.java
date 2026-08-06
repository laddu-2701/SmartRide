package com.carpooling.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.carpooling.model.PaymentRecord;

public interface PaymentRecordRepository extends JpaRepository<PaymentRecord, Long> {
}
