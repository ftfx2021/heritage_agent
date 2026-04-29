package org.example.springboot.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 友情链接响应DTO
 * @author system
 */
@Data
@Schema(description = "友情链接响应")
public class FriendlyLinkResponseDTO {

    @Schema(description = "友链ID")
    private Long id;

    @Schema(description = "链接名称")
    private String name;

    @Schema(description = "链接地址")
    private String url;

    @Schema(description = "排序序号")
    private Integer sortOrder;

    @Schema(description = "状态：0禁用 1启用")
    private Integer status;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
