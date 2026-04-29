package org.example.springboot.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 联合国教科文组织非遗名录响应DTO
 * @author system
 */
@Data
@Schema(description = "联合国教科文组织非遗名录响应DTO")
public class UnescoRegistryResponseDTO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "项目名称")
    private String name;

    @Schema(description = "封面图片路径")
    private String coverUrl;

    @Schema(description = "申报方式 1联合申报 2单独申报")
    private Integer declarationMethod;

    @Schema(description = "申报方式描述")
    private String declarationMethodDesc;

    @Schema(description = "列入年份")
    private Integer inscriptionYear;

    @Schema(description = "申报国家ID")
    private Long declaringCountryId;

    @Schema(description = "申报国家名称")
    private String declaringCountryName;

    @Schema(description = "类型ID")
    private Long typeId;

    @Schema(description = "类型名称")
    private String typeName;

    @Schema(description = "项目简介（富文本）")
    private String introduction;

    @Schema(description = "状态 0禁用 1启用")
    private Integer status;

    @Schema(description = "状态描述")
    private String statusDesc;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
