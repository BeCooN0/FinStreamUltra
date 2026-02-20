package org.example.finstreamultra.service;

import lombok.RequiredArgsConstructor;
import org.example.finstreamultra.dto.ScheduledPaymentRequestDto;
import org.example.finstreamultra.dto.ScheduledPaymentResponseDto;
import org.example.finstreamultra.entity.ScheduledPayment;
import org.example.finstreamultra.mapper.ScheduledPaymentMapper;
import org.example.finstreamultra.repository.ScheduledRepository;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ScheduledPaymentService {
    private final ScheduledRepository scheduledRepository;
    private final ScheduledPaymentMapper scheduledPaymentMapper;

    public ScheduledPaymentResponseDto scheduledPayment(ScheduledPaymentRequestDto dto) {
        ScheduledPayment scheduledPayment = scheduledPaymentMapper.toScheduledPayment(dto);

        scheduledPayment.setActive(true);

        ScheduledPayment saved = scheduledRepository.save(scheduledPayment);

        return scheduledPaymentMapper.toDto(saved);
    }
}
