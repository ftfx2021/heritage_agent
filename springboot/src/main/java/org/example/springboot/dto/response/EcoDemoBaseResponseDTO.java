package org.example.springboot.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 保护示范基地响应DTO
 * @author system
 */
@Data
@Schema(description = "保护示范基地响应DTO")
public class EcoDemoBaseResponseDTO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "省（自治区、直辖市）")
    private String province;

    @Schema(description = "基地名称")
    private String baseName;

    @Schema(description = "项目类别（非遗十大分类）")
    private String projectCategory;

    @Schema(description = "关联的国家级名录项目ID")
    private String heritageItemId;

    @Schema(description = "关联的国家级名录项目名称")
    private String heritageItemName;

    @Schema(description = "状态 0禁用 1启用")
    private Integer status;

    @Schema(description = "状态描述")
    private String statusDesc;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
