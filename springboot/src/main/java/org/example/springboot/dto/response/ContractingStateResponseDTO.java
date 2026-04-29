package org.example.springboot.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 缔约国响应DTO
 * @author system
 */
@Data
@Schema(description = "缔约国响应DTO")
public class ContractingStateResponseDTO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "国家或地区名称")
    private String name;

    @Schema(description = "文书交存日期")
    private LocalDate depositDate;

    @Schema(description = "文书类型")
    private String documentType;

    @Schema(description = "状态 0禁用 1启用")
    private Integer status;

    @Schema(description = "状态描述")
    private String statusDesc;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
