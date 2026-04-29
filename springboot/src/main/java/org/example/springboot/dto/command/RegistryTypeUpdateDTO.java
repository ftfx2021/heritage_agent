package org.example.springboot.dto.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 名册目录类型更新DTO
 * @author system
 */
@Data
@Schema(description = "名册目录类型更新DTO")
public class RegistryTypeUpdateDTO {

    @Schema(description = "主键ID")
    @NotNull(message = "ID不能为空")
    private Long id;

    @Schema(description = "类型名称")
    @NotBlank(message = "类型名称不能为空")
    @Size(max = 200, message = "类型名称长度不能超过200个字符")
    private String name;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "状态 0禁用 1启用")
    private Integer status;
}
