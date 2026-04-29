package org.example.springboot.dto.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 国家级文化生态保护区更新DTO
 * @author system
 */
@Data
@Schema(description = "国家级文化生态保护区更新DTO")
public class EcoProtectionAreaUpdateDTO {

    @Schema(description = "主键ID")
    @NotNull(message = "ID不能为空")
    private Long id;

    @Schema(description = "名称")
    @NotBlank(message = "名称不能为空")
    @Size(max = 200, message = "名称长度不能超过200个字符")
    private String name;

    @Schema(description = "地区")
    @Size(max = 200, message = "地区长度不能超过200个字符")
    private String region;

    @Schema(description = "实验区批复时间")
    private String experimentApprovalTime;

    @Schema(description = "总体规划批复时间")
    private String planApprovalTime;

    @Schema(description = "保护区批复时间")
    private String areaApprovalTime;

    @Schema(description = "县级单位数")
    private Integer countyUnitCount;

    @Schema(description = "国家级项目数")
    private Integer nationalProjectCount;

    @Schema(description = "介绍（富文本）")
    private String introduction;

    @Schema(description = "状态 0禁用 1启用")
    private Integer status;
}
