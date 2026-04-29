package org.example.springboot.service.convert;

import org.example.springboot.dto.command.AcademicCreateDTO;
import org.example.springboot.dto.command.AcademicUpdateDTO;
import org.example.springboot.dto.response.AcademicResponseDTO;
import org.example.springboot.entity.Academic;
import org.example.springboot.enums.AcademicCategory;

import java.util.ArrayList;
import java.util.List;

/**
 * 学术转换器
 * @author system
 */
public class AcademicConvert {

    public static Academic toEntity(AcademicCreateDTO dto) {
        if (dto == null) return null;
        return Academic.builder()
                .title(dto.getTitle())
                .category(dto.getCategory())
                .summary(dto.getSummary())
                .coverUrl(dto.getCoverUrl())
                .content(dto.getContent())
                .author(dto.getAuthor())
                .source(dto.getSource())
                .status(dto.getStatus() != null ? dto.getStatus() : 1)
                .build();
    }

    public static Academic toEntity(AcademicUpdateDTO dto) {
        if (dto == null) return null;
        return Academic.builder()
                .id(dto.getId())
                .title(dto.getTitle())
                .category(dto.getCategory())
                .summary(dto.getSummary())
                .coverUrl(dto.getCoverUrl())
                .content(dto.getContent())
                .author(dto.getAuthor())
                .source(dto.getSource())
                .status(dto.getStatus())
                .build();
    }

    public static AcademicResponseDTO toResponseDTO(Academic entity) {
        if (entity == null) return null;
        AcademicResponseDTO dto = new AcademicResponseDTO();
        dto.setId(entity.getId());
        dto.setTitle(entity.getTitle());
        dto.setCategory(entity.getCategory());
        dto.setSummary(entity.getSummary());
        dto.setCoverUrl(entity.getCoverUrl());
        dto.setContent(entity.getContent());
        dto.setAuthor(entity.getAuthor());
        dto.setSource(entity.getSource());
        dto.setStatus(entity.getStatus());
        dto.setStatusDesc(entity.getStatus() != null && entity.getStatus() == 1 ? "启用" : "禁用");
        dto.setCreateTime(entity.getCreateTime());
        dto.setUpdateTime(entity.getUpdateTime());

        AcademicCategory cat = AcademicCategory.getByCode(entity.getCategory());
        if (cat != null) dto.setCategoryDesc(cat.getDescription());

        return dto;
    }

    public static List<AcademicResponseDTO> toResponseDTOList(List<Academic> entities) {
        if (entities == null || entities.isEmpty()) return new ArrayList<>();
        List<AcademicResponseDTO> list = new ArrayList<>();
        for (Academic entity : entities) {
            list.add(toResponseDTO(entity));
        }
        return list;
    }
}
