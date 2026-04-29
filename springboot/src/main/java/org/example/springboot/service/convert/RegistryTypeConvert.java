package org.example.springboot.service.convert;

import org.example.springboot.dto.command.RegistryTypeCreateDTO;
import org.example.springboot.dto.command.RegistryTypeUpdateDTO;
import org.example.springboot.dto.response.RegistryTypeResponseDTO;
import org.example.springboot.entity.RegistryType;

import java.util.ArrayList;
import java.util.List;

/**
 * 名册目录类型转换器
 * @author system
 */
public class RegistryTypeConvert {

    public static RegistryType toEntity(RegistryTypeCreateDTO dto) {
        if (dto == null) return null;
        return RegistryType.builder()
                .name(dto.getName())
                .sort(dto.getSort() != null ? dto.getSort() : 0)
                .status(dto.getStatus() != null ? dto.getStatus() : 1)
                .build();
    }

    public static RegistryType toEntity(RegistryTypeUpdateDTO dto) {
        if (dto == null) return null;
        return RegistryType.builder()
                .id(dto.getId())
                .name(dto.getName())
                .sort(dto.getSort())
                .status(dto.getStatus())
                .build();
    }

    public static RegistryTypeResponseDTO toResponseDTO(RegistryType entity) {
        if (entity == null) return null;
        RegistryTypeResponseDTO dto = new RegistryTypeResponseDTO();
        dto.setId(entity.getId());
        dto.setName(entity.getName());
        dto.setSort(entity.getSort());
        dto.setStatus(entity.getStatus());
        dto.setStatusDesc(entity.getStatus() != null && entity.getStatus() == 1 ? "启用" : "禁用");
        dto.setCreateTime(entity.getCreateTime());
        dto.setUpdateTime(entity.getUpdateTime());
        return dto;
    }

    public static List<RegistryTypeResponseDTO> toResponseDTOList(List<RegistryType> entities) {
        if (entities == null || entities.isEmpty()) return new ArrayList<>();
        List<RegistryTypeResponseDTO> list = new ArrayList<>();
        for (RegistryType entity : entities) {
            list.add(toResponseDTO(entity));
        }
        return list;
    }
}
