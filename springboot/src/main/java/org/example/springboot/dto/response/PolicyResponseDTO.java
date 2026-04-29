package org.example.springboot.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 政策响应DTO
 * @author system
 */
@Data
@Schema(description = "政策响应DTO")
public class PolicyResponseDTO {

    @Schema(description = "政策ID")
    private Long id;

    @Schema(description = "政策标题")
    private String title;

    @Schema(description = "大类代码")
    private Integer majorCategory;

    @Schema(description = "大类描述")
    private String majorCategoryDesc;

    @Schema(description = "级别代码")
    private Integer level;

    @Schema(description = "级别描述")
    private String levelDesc;

    @Schema(description = "小类代码")
    private Integer subCategory;

    @Schema(description = "小类描述")
    private String subCategoryDesc;

    @Schema(description = "发布年份")
    private Integer publishYear;

    @Schema(description = "政策内容（富文本）")
    private String content;

    @Schema(description = "编辑人员")
    private String editor;

    @Schema(description = "来源")
    private String source;

    @Schema(description = "状态 0禁用 1启用")
    private Integer status;

    @Schema(description = "状态描述")
    private String statusDesc;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
