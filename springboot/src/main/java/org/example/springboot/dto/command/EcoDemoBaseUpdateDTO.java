package org.example.springboot.dto.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 保护示范基地更新DTO
 * @author system
 */
@Data
@Schema(description = "保护示范基地更新DTO")
public class EcoDemoBaseUpdateDTO {

    @Schema(description = "主键ID")
    @NotNull(message = "ID不能为空")
    private Long id;

    @Schema(description = "省（自治区、直辖市）")
    @Size(max = 100, message = "省份长度不能超过100个字符")
    private String province;

    @Schema(description = "基地名称")
    @NotBlank(message = "基地名称不能为空")
    @Size(max = 200, message = "基地名称长度不能超过200个字符")
    private String baseName;

    @Schema(description = "项目类别（非遗十大分类）")
    @Size(max = 100, message = "项目类别长度不能超过100个字符")
    private String projectCategory;

    @Schema(description = "关联的国家级名录项目ID")
    private String heritageItemId;

    @Schema(description = "状态 0禁用 1启用")
    private Integer status;
}
