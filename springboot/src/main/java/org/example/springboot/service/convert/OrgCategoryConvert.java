package org.example.springboot.service.convert;

import org.example.springboot.dto.command.OrgCategoryCreateDTO;
import org.example.springboot.dto.command.OrgCategoryUpdateDTO;
import org.example.springboot.dto.response.OrgCategoryResponseDTO;
import org.example.springboot.entity.OrgCategory;

import java.util.ArrayList;
import java.util.List;

/**
 * 机构分类转换器
 * @author system
 */
public class OrgCategoryConvert {

    /**
     * 创建DTO转实体
     */
    public static OrgCategory toEntity(OrgCategoryCreateDTO dto) {
        if (dto == null) return null;
        return OrgCategory.builder()
                .parentId(dto.getParentId())
                .name(dto.getName())
                .sort(dto.getSort() != null ? dto.getSort() : 0)
                .status(dto.getStatus() != null ? dto.getStatus() : 1)
                .build();
    }

    /**
     * 更新DTO转实体
     */
    public static OrgCategory toEntity(OrgCategoryUpdateDTO dto) {
        if (dto == null) return null;
        return OrgCategory.builder()
                .id(dto.getId())
                .parentId(dto.getParentId())
                .name(dto.getName())
                .sort(dto.getSort())
                .status(dto.getStatus())
                .build();
    }

    /**
     * 实体转响应DTO
     */
    public static OrgCategoryResponseDTO toResponseDTO(OrgCategory entity) {
        if (entity == null) return null;
        OrgCategoryResponseDTO dto = new OrgCategoryResponseDTO();
        dto.setId(entity.getId());
        dto.setParentId(entity.getParentId());
        dto.setName(entity.getName());
        dto.setSort(entity.getSort());
        dto.setStatus(entity.getStatus());
        dto.setStatusDesc(entity.getStatus() != null && entity.getStatus() == 1 ? "启用" : "禁用");
        dto.setCreateTime(entity.getCreateTime());
        dto.setUpdateTime(entity.getUpdateTime());
        return dto;
    }

    /**
     * 实体列表转响应DTO列表
     */
    public static List<OrgCategoryResponseDTO> toResponseDTOList(List<OrgCategory> entities) {
        if (entities == null || entities.isEmpty()) return new ArrayList<>();
        List<OrgCategoryResponseDTO> list = new ArrayList<>();
        for (OrgCategory entity : entities) {
            list.add(toResponseDTO(entity));
        }
        return list;
    }
}
