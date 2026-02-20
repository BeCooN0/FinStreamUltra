package org.example.finstreamultra.mapper;

import org.example.finstreamultra.dto.ScheduledPaymentRequestDto;
import org.example.finstreamultra.dto.ScheduledPaymentResponseDto;
import org.example.finstreamultra.entity.ScheduledPayment;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "string")
public interface ScheduledPaymentMapper {
    ScheduledPayment toScheduledPayment(ScheduledPaymentRequestDto dto);
    ScheduledPaymentResponseDto toDto(ScheduledPayment scheduledPayment);
    ScheduledPayment toScheduledPayment(ScheduledPaymentRequestDto dto, @MappingTarget ScheduledPayment scheduledPayment);
}
