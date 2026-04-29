package org.example.springboot.service.convert;

import org.example.springboot.dto.command.ContractingStateCreateDTO;
import org.example.springboot.dto.command.ContractingStateUpdateDTO;
import org.example.springboot.dto.response.ContractingStateResponseDTO;
import org.example.springboot.entity.ContractingState;

import java.util.ArrayList;
import java.util.List;

/**
 * 缔约国转换器
 * @author system
 */
public class ContractingStateConvert {

    public static ContractingState toEntity(ContractingStateCreateDTO dto) {
        if (dto == null) return null;
        return ContractingState.builder()
                .name(dto.getName())
                .depositDate(dto.getDepositDate())
                .documentType(dto.getDocumentType())
                .status(dto.getStatus() != null ? dto.getStatus() : 1)
                .build();
    }

    public static ContractingState toEntity(ContractingStateUpdateDTO dto) {
        if (dto == null) return null;
        return ContractingState.builder()
                .id(dto.getId())
                .name(dto.getName())
                .depositDate(dto.getDepositDate())
                .documentType(dto.getDocumentType())
                .status(dto.getStatus())
                .build();
    }

    public static ContractingStateResponseDTO toResponseDTO(ContractingState entity) {
        if (entity == null) return null;
        ContractingStateResponseDTO dto = new ContractingStateResponseDTO();
        dto.setId(entity.getId());
        dto.setName(entity.getName());
        dto.setDepositDate(entity.getDepositDate());
        dto.setDocumentType(entity.getDocumentType());
        dto.setStatus(entity.getStatus());
        dto.setStatusDesc(entity.getStatus() != null && entity.getStatus() == 1 ? "启用" : "禁用");
        dto.setCreateTime(entity.getCreateTime());
        dto.setUpdateTime(entity.getUpdateTime());
        return dto;
    }

    public static List<ContractingStateResponseDTO> toResponseDTOList(List<ContractingState> entities) {
        if (entities == null || entities.isEmpty()) return new ArrayList<>();
        List<ContractingStateResponseDTO> list = new ArrayList<>();
        for (ContractingState entity : entities) {
            list.add(toResponseDTO(entity));
        }
        return list;
    }
}
