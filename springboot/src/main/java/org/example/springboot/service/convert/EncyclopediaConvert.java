package org.example.springboot.service.convert;

import org.example.springboot.dto.command.EncyclopediaCreateDTO;
import org.example.springboot.dto.command.EncyclopediaUpdateDTO;
import org.example.springboot.dto.response.EncyclopediaResponseDTO;
import org.example.springboot.entity.Encyclopedia;
import org.example.springboot.enums.EncyclopediaSubType;
import org.example.springboot.enums.EncyclopediaType;

import java.util.ArrayList;
import java.util.List;

/**
 * 百科转换器
 * @author system
 */
public class EncyclopediaConvert {

    public static Encyclopedia toEntity(EncyclopediaCreateDTO dto) {
        if (dto == null) return null;
        return Encyclopedia.builder()
                .title(dto.getTitle())
                .type(dto.getType())
                .subType(dto.getSubType())
                .sortOrder(dto.getSortOrder() != null ? dto.getSortOrder() : 0)
                .keywords(dto.getKeywords())
                .procedureText(dto.getProcedureText())
                .materialText(dto.getMaterialText())
                .requirementText(dto.getRequirementText())
                .content(dto.getContent())
                .status(dto.getStatus() != null ? dto.getStatus() : 1)
                .build();
    }

    public static Encyclopedia toEntity(EncyclopediaUpdateDTO dto) {
        if (dto == null) return null;
        return Encyclopedia.builder()
                .id(dto.getId())
                .title(dto.getTitle())
                .type(dto.getType())
                .subType(dto.getSubType())
                .sortOrder(dto.getSortOrder())
                .keywords(dto.getKeywords())
                .procedureText(dto.getProcedureText())
                .materialText(dto.getMaterialText())
                .requirementText(dto.getRequirementText())
                .content(dto.getContent())
                .status(dto.getStatus())
                .build();
    }

    public static EncyclopediaResponseDTO toResponseDTO(Encyclopedia entity) {
        if (entity == null) return null;
        EncyclopediaResponseDTO dto = new EncyclopediaResponseDTO();
        dto.setId(entity.getId());
        dto.setTitle(entity.getTitle());
        dto.setType(entity.getType());
        dto.setSubType(entity.getSubType());
        dto.setSortOrder(entity.getSortOrder());
        dto.setKeywords(entity.getKeywords());
        dto.setProcedureText(entity.getProcedureText());
        dto.setMaterialText(entity.getMaterialText());
        dto.setRequirementText(entity.getRequirementText());
        dto.setContent(entity.getContent());
        dto.setStatus(entity.getStatus());
        dto.setStatusDesc(entity.getStatus() != null && entity.getStatus() == 1 ? "启用" : "禁用");
        dto.setCreateTime(entity.getCreateTime());
        dto.setUpdateTime(entity.getUpdateTime());

        EncyclopediaType typeEnum = EncyclopediaType.getByCode(entity.getType());
        if (typeEnum != null) dto.setTypeDesc(typeEnum.getDescription());

        EncyclopediaSubType subTypeEnum = EncyclopediaSubType.getByCodeAndType(entity.getSubType(), entity.getType());
        if (subTypeEnum != null) dto.setSubTypeDesc(subTypeEnum.getDescription());

        return dto;
    }

    public static List<EncyclopediaResponseDTO> toResponseDTOList(List<Encyclopedia> entities) {
        if (entities == null || entities.isEmpty()) return new ArrayList<>();
        List<EncyclopediaResponseDTO> list = new ArrayList<>();
        for (Encyclopedia entity : entities) {
            list.add(toResponseDTO(entity));
        }
        return list;
    }
}
