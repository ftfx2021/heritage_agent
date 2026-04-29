package org.example.springboot.service.convert;

import org.example.springboot.dto.command.EcoDemoBaseCreateDTO;
import org.example.springboot.dto.command.EcoDemoBaseUpdateDTO;
import org.example.springboot.dto.response.EcoDemoBaseResponseDTO;
import org.example.springboot.entity.EcoDemoBase;

import java.util.ArrayList;
import java.util.List;

/**
 * 保护示范基地转换器
 * @author system
 */
public class EcoDemoBaseConvert {

    public static EcoDemoBase toEntity(EcoDemoBaseCreateDTO dto) {
        if (dto == null) return null;
        return EcoDemoBase.builder()
                .province(dto.getProvince())
                .baseName(dto.getBaseName())
                .projectCategory(dto.getProjectCategory())
                .heritageItemId(dto.getHeritageItemId())
                .status(dto.getStatus() != null ? dto.getStatus() : 1)
                .build();
    }

    public static EcoDemoBase toEntity(EcoDemoBaseUpdateDTO dto) {
        if (dto == null) return null;
        return EcoDemoBase.builder()
                .id(dto.getId())
                .province(dto.getProvince())
                .baseName(dto.getBaseName())
                .projectCategory(dto.getProjectCategory())
                .heritageItemId(dto.getHeritageItemId())
                .status(dto.getStatus())
                .build();
    }

    public static EcoDemoBaseResponseDTO toResponseDTO(EcoDemoBase entity) {
        if (entity == null) return null;
        EcoDemoBaseResponseDTO dto = new EcoDemoBaseResponseDTO();
        dto.setId(entity.getId());
        dto.setProvince(entity.getProvince());
        dto.setBaseName(entity.getBaseName());
        dto.setProjectCategory(entity.getProjectCategory());
        dto.setHeritageItemId(entity.getHeritageItemId());
        dto.setStatus(entity.getStatus());
        dto.setStatusDesc(entity.getStatus() != null && entity.getStatus() == 1 ? "启用" : "禁用");
        dto.setCreateTime(entity.getCreateTime());
        dto.setUpdateTime(entity.getUpdateTime());
        return dto;
    }

    public static List<EcoDemoBaseResponseDTO> toResponseDTOList(List<EcoDemoBase> entities) {
        if (entities == null || entities.isEmpty()) return new ArrayList<>();
        List<EcoDemoBaseResponseDTO> list = new ArrayList<>();
        for (EcoDemoBase entity : entities) {
            list.add(toResponseDTO(entity));
        }
        return list;
    }
}
