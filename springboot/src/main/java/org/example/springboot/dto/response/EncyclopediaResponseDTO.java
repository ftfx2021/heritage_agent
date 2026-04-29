package org.example.springboot.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 百科响应DTO
 * @author system
 */
@Data
@Schema(description = "百科响应DTO")
public class EncyclopediaResponseDTO {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "类型代码")
    private Integer type;

    @Schema(description = "类型描述")
    private String typeDesc;

    @Schema(description = "子类型代码")
    private Integer subType;

    @Schema(description = "子类型描述")
    private String subTypeDesc;

    @Schema(description = "排序序号")
    private Integer sortOrder;

    @Schema(description = "关键词")
    private String keywords;

    @Schema(description = "相关程序")
    private String procedureText;

    @Schema(description = "所需材料")
    private String materialText;

    @Schema(description = "工作要求")
    private String requirementText;

    @Schema(description = "详细内容")
    private String content;

    @Schema(description = "状态 0禁用 1启用")
    private Integer status;

    @Schema(description = "状态描述")
    private String statusDesc;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
