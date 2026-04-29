package org.example.springboot.dto.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

/**
 * 缔约国创建DTO
 * @author system
 */
@Data
@Schema(description = "缔约国创建DTO")
public class ContractingStateCreateDTO {

    @Schema(description = "国家或地区名称")
    @NotBlank(message = "国家或地区名称不能为空")
    @Size(max = 200, message = "名称长度不能超过200个字符")
    private String name;

    @Schema(description = "文书交存日期")
    private LocalDate depositDate;

    @Schema(description = "文书类型")
    @Size(max = 100, message = "文书类型长度不能超过100个字符")
    private String documentType;

    @Schema(description = "状态 0禁用 1启用")
    private Integer status;
}
