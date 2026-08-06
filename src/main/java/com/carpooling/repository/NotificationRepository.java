package com.carpooling.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.carpooling.model.Notification;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
}
