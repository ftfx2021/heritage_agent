package org.example.springboot.service.convert;

import org.example.springboot.dto.command.UnescoRegistryCreateDTO;
import org.example.springboot.dto.command.UnescoRegistryUpdateDTO;
import org.example.springboot.dto.response.UnescoRegistryResponseDTO;
import org.example.springboot.entity.UnescoRegistry;

import java.util.ArrayList;
import java.util.List;

/**
 * 联合国教科文组织非遗名录转换器
 * @author system
 */
public class UnescoRegistryConvert {

    public static UnescoRegistry toEntity(UnescoRegistryCreateDTO dto) {
        if (dto == null) return null;
        return UnescoRegistry.builder()
                .name(dto.getName())
                .coverUrl(dto.getCoverUrl())
                .declarationMethod(dto.getDeclarationMethod())
                .inscriptionYear(dto.getInscriptionYear())
                .declaringCountryId(dto.getDeclaringCountryId())
                .typeId(dto.getTypeId())
                .introduction(dto.getIntroduction())
                .status(dto.getStatus() != null ? dto.getStatus() : 1)
                .build();
    }

    public static UnescoRegistry toEntity(UnescoRegistryUpdateDTO dto) {
        if (dto == null) return null;
        return UnescoRegistry.builder()
                .id(dto.getId())
                .name(dto.getName())
                .coverUrl(dto.getCoverUrl())
                .declarationMethod(dto.getDeclarationMethod())
                .inscriptionYear(dto.getInscriptionYear())
                .declaringCountryId(dto.getDeclaringCountryId())
                .typeId(dto.getTypeId())
                .introduction(dto.getIntroduction())
                .status(dto.getStatus())
                .build();
    }

    public static UnescoRegistryResponseDTO toResponseDTO(UnescoRegistry entity) {
        if (entity == null) return null;
        UnescoRegistryResponseDTO dto = new UnescoRegistryResponseDTO();
        dto.setId(entity.getId());
        dto.setName(entity.getName());
        dto.setCoverUrl(entity.getCoverUrl());
        dto.setDeclarationMethod(entity.getDeclarationMethod());
        dto.setDeclarationMethodDesc(entity.getDeclarationMethod() != null && entity.getDeclarationMethod() == 1 ? "联合申报" : "单独申报");
        dto.setInscriptionYear(entity.getInscriptionYear());
        dto.setDeclaringCountryId(entity.getDeclaringCountryId());
        dto.setTypeId(entity.getTypeId());
        dto.setIntroduction(entity.getIntroduction());
        dto.setStatus(entity.getStatus());
        dto.setStatusDesc(entity.getStatus() != null && entity.getStatus() == 1 ? "启用" : "禁用");
        dto.setCreateTime(entity.getCreateTime());
        dto.setUpdateTime(entity.getUpdateTime());
        return dto;
    }

    public static List<UnescoRegistryResponseDTO> toResponseDTOList(List<UnescoRegistry> entities) {
        if (entities == null || entities.isEmpty()) return new ArrayList<>();
        List<UnescoRegistryResponseDTO> list = new ArrayList<>();
        for (UnescoRegistry entity : entities) {
            list.add(toResponseDTO(entity));
        }
        return list;
    }
}
