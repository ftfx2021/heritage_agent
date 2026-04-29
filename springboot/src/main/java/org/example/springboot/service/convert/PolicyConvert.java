package org.example.springboot.service.convert;

import org.example.springboot.dto.command.PolicyCreateDTO;
import org.example.springboot.dto.command.PolicyUpdateDTO;
import org.example.springboot.dto.response.PolicyResponseDTO;
import org.example.springboot.entity.Policy;
import org.example.springboot.enums.PolicyLevel;
import org.example.springboot.enums.PolicyMajorCategory;
import org.example.springboot.enums.PolicySubCategory;

import java.util.ArrayList;
import java.util.List;

/**
 * 政策转换器
 * @author system
 */
public class PolicyConvert {

    public static Policy toEntity(PolicyCreateDTO dto) {
        if (dto == null) return null;
        return Policy.builder()
                .title(dto.getTitle())
                .majorCategory(dto.getMajorCategory())
                .level(dto.getLevel())
                .subCategory(dto.getSubCategory())
                .publishYear(dto.getPublishYear())
                .content(dto.getContent())
                .editor(dto.getEditor())
                .source(dto.getSource())
                .status(dto.getStatus() != null ? dto.getStatus() : 1)
                .build();
    }

    public static Policy toEntity(PolicyUpdateDTO dto) {
        if (dto == null) return null;
        return Policy.builder()
                .id(dto.getId())
                .title(dto.getTitle())
                .majorCategory(dto.getMajorCategory())
                .level(dto.getLevel())
                .subCategory(dto.getSubCategory())
                .publishYear(dto.getPublishYear())
                .content(dto.getContent())
                .editor(dto.getEditor())
                .source(dto.getSource())
                .status(dto.getStatus())
                .build();
    }

    public static PolicyResponseDTO toResponseDTO(Policy entity) {
        if (entity == null) return null;
        PolicyResponseDTO dto = new PolicyResponseDTO();
        dto.setId(entity.getId());
        dto.setTitle(entity.getTitle());
        dto.setMajorCategory(entity.getMajorCategory());
        dto.setLevel(entity.getLevel());
        dto.setSubCategory(entity.getSubCategory());
        dto.setPublishYear(entity.getPublishYear());
        dto.setContent(entity.getContent());
        dto.setEditor(entity.getEditor());
        dto.setSource(entity.getSource());
        dto.setStatus(entity.getStatus());
        dto.setStatusDesc(entity.getStatus() != null && entity.getStatus() == 1 ? "启用" : "禁用");
        dto.setCreateTime(entity.getCreateTime());
        dto.setUpdateTime(entity.getUpdateTime());

        // 填充枚举描述
        PolicyMajorCategory major = PolicyMajorCategory.getByCode(entity.getMajorCategory());
        if (major != null) dto.setMajorCategoryDesc(major.getDescription());

        PolicyLevel level = PolicyLevel.getByCode(entity.getLevel());
        if (level != null) dto.setLevelDesc(level.getDescription());

        PolicySubCategory sub = PolicySubCategory.getByCode(entity.getSubCategory());
        if (sub != null) dto.setSubCategoryDesc(sub.getDescription());

        return dto;
    }

    public static List<PolicyResponseDTO> toResponseDTOList(List<Policy> entities) {
        if (entities == null || entities.isEmpty()) return new ArrayList<>();
        List<PolicyResponseDTO> list = new ArrayList<>();
        for (Policy entity : entities) {
            list.add(toResponseDTO(entity));
        }
        return list;
    }
}
