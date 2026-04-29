package org.example.springboot.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 机构响应DTO
 * @author system
 */
@Data
@Schema(description = "机构响应DTO")
public class OrganizationResponseDTO {

    @Schema(description = "机构ID")
    private Long id;

    @Schema(description = "机构名称")
    private String name;

    @Schema(description = "机构分类ID")
    private Long categoryId;

    @Schema(description = "机构分类名称")
    private String categoryName;

    @Schema(description = "机构介绍（富文本）")
    private String introduction;

    @Schema(description = "状态 0禁用 1启用")
    private Integer status;

    @Schema(description = "状态描述")
    private String statusDesc;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
