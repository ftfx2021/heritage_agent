package org.example.springboot.service.convert;

import org.example.springboot.dto.command.CarouselCreateCommandDTO;
import org.example.springboot.dto.command.CarouselUpdateCommandDTO;
import org.example.springboot.dto.response.CarouselResponseDTO;
import org.example.springboot.entity.Carousel;

/**
 * 轮播图DTO转换工具类
 * @author system
 */
public class CarouselConvert {

    public static Carousel createCommandToEntity(CarouselCreateCommandDTO dto) {
        return Carousel.builder()
                .title(dto.getTitle())
                .description(dto.getDescription())
                .mediaType(dto.getMediaType())
                .mediaUrl(dto.getMediaUrl())
                .linkUrl(dto.getLinkUrl())
                .sortOrder(dto.getSortOrder() != null ? dto.getSortOrder() : 0)
                .status(dto.getStatus() != null ? dto.getStatus() : 1)
                .build();
    }

    public static CarouselResponseDTO entityToResponse(Carousel carousel) {
        CarouselResponseDTO dto = new CarouselResponseDTO();
        dto.setId(carousel.getId());
        dto.setTitle(carousel.getTitle());
        dto.setDescription(carousel.getDescription());
        dto.setMediaType(carousel.getMediaType());
        dto.setMediaUrl(carousel.getMediaUrl());
        dto.setLinkUrl(carousel.getLinkUrl());
        dto.setSortOrder(carousel.getSortOrder());
        dto.setStatus(carousel.getStatus());
        dto.setCreateTime(carousel.getCreateTime());
        dto.setUpdateTime(carousel.getUpdateTime());
        return dto;
    }

    public static void applyUpdateToEntity(Carousel carousel, CarouselUpdateCommandDTO dto) {
        if (dto.getTitle() != null) carousel.setTitle(dto.getTitle());
        if (dto.getDescription() != null) carousel.setDescription(dto.getDescription());
        if (dto.getMediaType() != null) carousel.setMediaType(dto.getMediaType());
        if (dto.getMediaUrl() != null) carousel.setMediaUrl(dto.getMediaUrl());
        if (dto.getLinkUrl() != null) carousel.setLinkUrl(dto.getLinkUrl());
        if (dto.getSortOrder() != null) carousel.setSortOrder(dto.getSortOrder());
        if (dto.getStatus() != null) carousel.setStatus(dto.getStatus());
    }
}
