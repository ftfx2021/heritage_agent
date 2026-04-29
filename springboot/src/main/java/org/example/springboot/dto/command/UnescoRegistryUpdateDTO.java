package org.example.springboot.dto.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 联合国教科文组织非遗名录更新DTO
 * @author system
 */
@Data
@Schema(description = "联合国教科文组织非遗名录更新DTO")
public class UnescoRegistryUpdateDTO {

    @Schema(description = "主键ID")
    @NotNull(message = "ID不能为空")
    private Long id;

    @Schema(description = "项目名称")
    @NotBlank(message = "项目名称不能为空")
    @Size(max = 500, message = "项目名称长度不能超过500个字符")
    private String name;

    @Schema(description = "封面图片路径")
    private String coverUrl;

    @Schema(description = "申报方式 1联合申报 2单独申报")
    @NotNull(message = "申报方式不能为空")
    private Integer declarationMethod;

    @Schema(description = "列入年份")
    @NotNull(message = "列入年份不能为空")
    private Integer inscriptionYear;

    @Schema(description = "申报国家ID")
    private Long declaringCountryId;

    @Schema(description = "类型ID")
    @NotNull(message = "类型不能为空")
    private Long typeId;

    @Schema(description = "项目简介（富文本）")
    private String introduction;

    @Schema(description = "状态 0禁用 1启用")
    private Integer status;
}
