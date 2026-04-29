package org.example.springboot.service.convert;

import org.example.springboot.dto.command.NewsCreateDTO;
import org.example.springboot.dto.command.NewsUpdateDTO;
import org.example.springboot.dto.response.NewsResponseDTO;
import org.example.springboot.entity.News;
import org.example.springboot.enums.NewsCategory;
import org.example.springboot.enums.NewsSubCategory;

import java.util.ArrayList;
import java.util.List;

/**
 * 资讯转换器
 * @author system
 */
public class NewsConvert {

    public static News toEntity(NewsCreateDTO dto) {
        if (dto == null) return null;
        return News.builder()
                .title(dto.getTitle())
                .category(dto.getCategory())
                .subCategory(dto.getSubCategory())
                .summary(dto.getSummary())
                .coverUrl(dto.getCoverUrl())
                .content(dto.getContent())
                .editor(dto.getEditor())
                .source(dto.getSource())
                .isFeatured(dto.getIsFeatured() != null ? dto.getIsFeatured() : 0)
                .status(dto.getStatus() != null ? dto.getStatus() : 1)
                .build();
    }

    public static News toEntity(NewsUpdateDTO dto) {
        if (dto == null) return null;
        return News.builder()
                .id(dto.getId())
                .title(dto.getTitle())
                .category(dto.getCategory())
                .subCategory(dto.getSubCategory())
                .summary(dto.getSummary())
                .coverUrl(dto.getCoverUrl())
                .content(dto.getContent())
                .editor(dto.getEditor())
                .source(dto.getSource())
                .isFeatured(dto.getIsFeatured())
                .status(dto.getStatus())
                .build();
    }

    public static NewsResponseDTO toResponseDTO(News entity) {
        if (entity == null) return null;
        NewsResponseDTO dto = new NewsResponseDTO();
        dto.setId(entity.getId());
        dto.setTitle(entity.getTitle());
        dto.setCategory(entity.getCategory());
        dto.setSubCategory(entity.getSubCategory());
        dto.setSummary(entity.getSummary());
        dto.setCoverUrl(entity.getCoverUrl());
        dto.setContent(entity.getContent());
        dto.setEditor(entity.getEditor());
        dto.setSource(entity.getSource());
        dto.setIsFeatured(entity.getIsFeatured());
        dto.setStatus(entity.getStatus());
        dto.setStatusDesc(entity.getStatus() != null && entity.getStatus() == 1 ? "启用" : "禁用");
        dto.setCreateTime(entity.getCreateTime());
        dto.setUpdateTime(entity.getUpdateTime());

        NewsCategory cat = NewsCategory.getByCode(entity.getCategory());
        if (cat != null) dto.setCategoryDesc(cat.getDescription());

        NewsSubCategory sub = NewsSubCategory.getByCode(entity.getSubCategory());
        if (sub != null) dto.setSubCategoryDesc(sub.getDescription());

        return dto;
    }

    public static List<NewsResponseDTO> toResponseDTOList(List<News> entities) {
        if (entities == null || entities.isEmpty()) return new ArrayList<>();
        List<NewsResponseDTO> list = new ArrayList<>();
        for (News entity : entities) {
            list.add(toResponseDTO(entity));
        }
        return list;
    }
}
