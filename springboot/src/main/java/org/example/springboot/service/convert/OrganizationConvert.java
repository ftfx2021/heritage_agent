package org.example.springboot.service.convert;

import org.example.springboot.dto.command.OrganizationCreateDTO;
import org.example.springboot.dto.command.OrganizationUpdateDTO;
import org.example.springboot.dto.response.OrganizationResponseDTO;
import org.example.springboot.entity.Organization;

import java.util.ArrayList;
import java.util.List;

/**
 * 机构转换器
 * @author system
 */
public class OrganizationConvert {

    public static Organization toEntity(OrganizationCreateDTO dto) {
        if (dto == null) return null;
        return Organization.builder()
                .name(dto.getName())
                .categoryId(dto.getCategoryId())
                .introduction(dto.getIntroduction())
                .status(dto.getStatus() != null ? dto.getStatus() : 1)
                .build();
    }

    public static Organization toEntity(OrganizationUpdateDTO dto) {
        if (dto == null) return null;
        return Organization.builder()
                .id(dto.getId())
                .name(dto.getName())
                .categoryId(dto.getCategoryId())
                .introduction(dto.getIntroduction())
                .status(dto.getStatus())
                .build();
    }

    public static OrganizationResponseDTO toResponseDTO(Organization entity) {
        if (entity == null) return null;
        OrganizationResponseDTO dto = new OrganizationResponseDTO();
        dto.setId(entity.getId());
        dto.setName(entity.getName());
        dto.setCategoryId(entity.getCategoryId());
        dto.setIntroduction(entity.getIntroduction());
        dto.setStatus(entity.getStatus());
        dto.setStatusDesc(entity.getStatus() != null && entity.getStatus() == 1 ? "启用" : "禁用");
        dto.setCreateTime(entity.getCreateTime());
        dto.setUpdateTime(entity.getUpdateTime());
        return dto;
    }

    public static List<OrganizationResponseDTO> toResponseDTOList(List<Organization> entities) {
        if (entities == null || entities.isEmpty()) return new ArrayList<>();
        List<OrganizationResponseDTO> list = new ArrayList<>();
        for (Organization entity : entities) {
            list.add(toResponseDTO(entity));
        }
        return list;
    }
}
