package org.example.finstreamultra.repository;

import org.example.finstreamultra.entity.ScheduledPayment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ScheduledRepository extends JpaRepository<ScheduledPayment, Long> {
}
