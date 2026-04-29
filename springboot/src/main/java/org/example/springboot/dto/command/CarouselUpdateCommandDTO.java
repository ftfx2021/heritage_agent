package org.example.springboot.dto.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 轮播图更新命令DTO
 * @author system
 */
@Data
@Schema(description = "轮播图更新命令")
public class CarouselUpdateCommandDTO {

    @Schema(description = "标题")
    @Size(max = 200, message = "标题长度不能超过200个字符")
    private String title;

    @Schema(description = "描述")
    @Size(max = 500, message = "描述长度不能超过500个字符")
    private String description;

    @Schema(description = "媒体类型：image/video")
    private String mediaType;

    @Schema(description = "媒体文件路径")
    private String mediaUrl;

    @Schema(description = "跳转链接")
    @Size(max = 500, message = "跳转链接长度不能超过500个字符")
    private String linkUrl;

    @Schema(description = "排序序号（越小越靠前）")
    private Integer sortOrder;

    @Schema(description = "状态：0禁用 1启用")
    private Integer status;
}
