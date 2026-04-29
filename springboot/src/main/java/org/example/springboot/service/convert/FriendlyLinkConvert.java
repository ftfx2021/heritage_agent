package org.example.springboot.service.convert;

import org.example.springboot.dto.command.FriendlyLinkCreateDTO;
import org.example.springboot.dto.command.FriendlyLinkUpdateDTO;
import org.example.springboot.dto.response.FriendlyLinkResponseDTO;
import org.example.springboot.entity.FriendlyLink;

/**
 * 友情链接DTO转换工具类
 * @author system
 */
public class FriendlyLinkConvert {

    public static FriendlyLink createCommandToEntity(FriendlyLinkCreateDTO dto) {
        return FriendlyLink.builder()
                .name(dto.getName())
                .url(dto.getUrl())
                .sortOrder(dto.getSortOrder() != null ? dto.getSortOrder() : 0)
                .status(dto.getStatus() != null ? dto.getStatus() : 1)
                .build();
    }

    public static FriendlyLinkResponseDTO entityToResponse(FriendlyLink entity) {
        FriendlyLinkResponseDTO dto = new FriendlyLinkResponseDTO();
        dto.setId(entity.getId());
        dto.setName(entity.getName());
        dto.setUrl(entity.getUrl());
        dto.setSortOrder(entity.getSortOrder());
        dto.setStatus(entity.getStatus());
        dto.setCreateTime(entity.getCreateTime());
        dto.setUpdateTime(entity.getUpdateTime());
        return dto;
    }

    public static void applyUpdateToEntity(FriendlyLink entity, FriendlyLinkUpdateDTO dto) {
        if (dto.getName() != null) entity.setName(dto.getName());
        if (dto.getUrl() != null) entity.setUrl(dto.getUrl());
        if (dto.getSortOrder() != null) entity.setSortOrder(dto.getSortOrder());
        if (dto.getStatus() != null) entity.setStatus(dto.getStatus());
    }
}
