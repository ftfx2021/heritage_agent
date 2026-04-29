package org.example.springboot.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 名册目录类型响应DTO
 * @author system
 */
@Data
@Schema(description = "名册目录类型响应DTO")
public class RegistryTypeResponseDTO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "类型名称")
    private String name;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "状态 0禁用 1启用")
    private Integer status;

    @Schema(description = "状态描述")
    private String statusDesc;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
