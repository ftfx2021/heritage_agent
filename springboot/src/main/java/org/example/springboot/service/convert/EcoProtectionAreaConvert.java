package org.example.springboot.service.convert;

import org.example.springboot.dto.command.EcoProtectionAreaCreateDTO;
import org.example.springboot.dto.command.EcoProtectionAreaUpdateDTO;
import org.example.springboot.dto.response.EcoProtectionAreaResponseDTO;
import org.example.springboot.entity.EcoProtectionArea;

import java.util.ArrayList;
import java.util.List;

/**
 * 国家级文化生态保护区转换器
 * @author system
 */
public class EcoProtectionAreaConvert {

    public static EcoProtectionArea toEntity(EcoProtectionAreaCreateDTO dto) {
        if (dto == null) return null;
        return EcoProtectionArea.builder()
                .name(dto.getName())
                .region(dto.getRegion())
                .experimentApprovalTime(dto.getExperimentApprovalTime())
                .planApprovalTime(dto.getPlanApprovalTime())
                .areaApprovalTime(dto.getAreaApprovalTime())
                .countyUnitCount(dto.getCountyUnitCount())
                .nationalProjectCount(dto.getNationalProjectCount())
                .introduction(dto.getIntroduction())
                .status(dto.getStatus() != null ? dto.getStatus() : 1)
                .build();
    }

    public static EcoProtectionArea toEntity(EcoProtectionAreaUpdateDTO dto) {
        if (dto == null) return null;
        return EcoProtectionArea.builder()
                .id(dto.getId())
                .name(dto.getName())
                .region(dto.getRegion())
                .experimentApprovalTime(dto.getExperimentApprovalTime())
                .planApprovalTime(dto.getPlanApprovalTime())
                .areaApprovalTime(dto.getAreaApprovalTime())
                .countyUnitCount(dto.getCountyUnitCount())
                .nationalProjectCount(dto.getNationalProjectCount())
                .introduction(dto.getIntroduction())
                .status(dto.getStatus())
                .build();
    }

    public static EcoProtectionAreaResponseDTO toResponseDTO(EcoProtectionArea entity) {
        if (entity == null) return null;
        EcoProtectionAreaResponseDTO dto = new EcoProtectionAreaResponseDTO();
        dto.setId(entity.getId());
        dto.setName(entity.getName());
        dto.setRegion(entity.getRegion());
        dto.setExperimentApprovalTime(entity.getExperimentApprovalTime());
        dto.setPlanApprovalTime(entity.getPlanApprovalTime());
        dto.setAreaApprovalTime(entity.getAreaApprovalTime());
        dto.setCountyUnitCount(entity.getCountyUnitCount());
        dto.setNationalProjectCount(entity.getNationalProjectCount());
        dto.setIntroduction(entity.getIntroduction());
        dto.setStatus(entity.getStatus());
        dto.setStatusDesc(entity.getStatus() != null && entity.getStatus() == 1 ? "启用" : "禁用");
        dto.setCreateTime(entity.getCreateTime());
        dto.setUpdateTime(entity.getUpdateTime());
        return dto;
    }

    public static List<EcoProtectionAreaResponseDTO> toResponseDTOList(List<EcoProtectionArea> entities) {
        if (entities == null || entities.isEmpty()) return new ArrayList<>();
        List<EcoProtectionAreaResponseDTO> list = new ArrayList<>();
        for (EcoProtectionArea entity : entities) {
            list.add(toResponseDTO(entity));
        }
        return list;
    }
}
