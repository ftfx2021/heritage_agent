package org.example.springboot.dto.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 机构更新DTO
 * @author system
 */
@Data
@Schema(description = "机构更新DTO")
public class OrganizationUpdateDTO {

    @Schema(description = "机构ID")
    @NotNull(message = "机构ID不能为空")
    private Long id;

    @Schema(description = "机构名称")
    @NotBlank(message = "机构名称不能为空")
    @Size(max = 200, message = "机构名称长度不能超过200个字符")
    private String name;

    @Schema(description = "机构分类ID")
    @NotNull(message = "机构分类不能为空")
    private Long categoryId;

    @Schema(description = "机构介绍（富文本）")
    private String introduction;

    @Schema(description = "状态 0禁用 1启用")
    private Integer status;
}
