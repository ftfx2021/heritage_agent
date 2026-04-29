package org.example.springboot.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 轮播图响应DTO
 * @author system
 */
@Data
@Schema(description = "轮播图响应")
public class CarouselResponseDTO {

    @Schema(description = "轮播图ID")
    private Long id;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "媒体类型：image/video")
    private String mediaType;

    @Schema(description = "媒体文件路径")
    private String mediaUrl;

    @Schema(description = "跳转链接")
    private String linkUrl;

    @Schema(description = "排序序号")
    private Integer sortOrder;

    @Schema(description = "状态：0禁用 1启用")
    private Integer status;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
