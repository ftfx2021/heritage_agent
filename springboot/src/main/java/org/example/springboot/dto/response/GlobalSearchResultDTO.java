package org.example.springboot.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 全局搜索结果DTO
 * @author system
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "全局搜索结果")
public class GlobalSearchResultDTO {

    @Schema(description = "记录ID")
    private String id;

    @Schema(description = "标题/名称")
    private String title;

    @Schema(description = "摘要/简介")
    private String summary;

    @Schema(description = "类型：heritage/news/academic/policy/encyclopedia/organization")
    private String type;

    @Schema(description = "类型中文名")
    private String typeName;

    @Schema(description = "封面图片")
    private String coverUrl;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
