package org.example.finstreamultra.mapper;

import org.example.finstreamultra.dto.TransactionDto;
import org.example.finstreamultra.dto.TransferRequestDto;
import org.example.finstreamultra.entity.Transaction;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TransactionMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "status", ignore = true)
    Transaction toEntity(TransferRequestDto dto);
    TransactionDto toDto(Transaction transaction);
}