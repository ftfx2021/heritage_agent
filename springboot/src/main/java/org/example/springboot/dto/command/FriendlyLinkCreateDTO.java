package org.example.springboot.dto.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 友情链接创建命令DTO
 * @author system
 */
@Data
@Schema(description = "友情链接创建命令")
public class FriendlyLinkCreateDTO {

    @Schema(description = "链接名称")
    @NotBlank(message = "链接名称不能为空")
    @Size(max = 200, message = "链接名称长度不能超过200个字符")
    private String name;

    @Schema(description = "链接地址")
    @NotBlank(message = "链接地址不能为空")
    @Size(max = 500, message = "链接地址长度不能超过500个字符")
    private String url;

    @Schema(description = "排序序号（越小越靠前）")
    private Integer sortOrder;

    @Schema(description = "状态：0禁用 1启用")
    private Integer status;
}
