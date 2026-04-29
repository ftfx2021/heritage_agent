package org.example.springboot.dto.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 百科更新DTO
 * @author system
 */
@Data
@Schema(description = "百科更新DTO")
public class EncyclopediaUpdateDTO {

    @Schema(description = "ID")
    @NotNull(message = "ID不能为空")
    private Long id;

    @Schema(description = "标题")
    @NotBlank(message = "标题不能为空")
    @Size(max = 500, message = "标题长度不能超过500个字符")
    private String title;

    @Schema(description = "类型：1申报指南 2知识窗")
    @NotNull(message = "类型不能为空")
    private Integer type;

    @Schema(description = "子类型")
    private Integer subType;

    @Schema(description = "排序序号")
    private Integer sortOrder;

    @Schema(description = "关键词")
    @Size(max = 500, message = "关键词长度不能超过500个字符")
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
}
