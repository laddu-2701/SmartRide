package com.carpooling.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.carpooling.model.Booking;
import com.carpooling.model.PaymentRecord;
import com.carpooling.repository.PaymentRecordRepository;

@Service
@Transactional
public class PaymentService {

    private final PaymentRecordRepository paymentRecordRepository;

    public PaymentService(PaymentRecordRepository paymentRecordRepository) {
        this.paymentRecordRepository = paymentRecordRepository;
    }

    public PaymentRecord recordPayment(Booking booking, BigDecimal amount) {
        PaymentRecord record = new PaymentRecord();
        record.setBookingId(booking.getId());
        record.setAmount(amount);
        record.setPaymentMethod(booking.getPaymentMethod());
        record.setPaymentStatus("PAID");
        record.setPaymentReference("PAY-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        record.setPaidAt(LocalDateTime.now());
        return paymentRecordRepository.save(record);
    }

    public List<PaymentRecord> findAll() {
        return paymentRecordRepository.findAll();
    }
}
