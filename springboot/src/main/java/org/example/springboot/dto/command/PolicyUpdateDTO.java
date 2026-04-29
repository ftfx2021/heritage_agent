package org.example.springboot.dto.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 政策更新DTO
 * @author system
 */
@Data
@Schema(description = "政策更新DTO")
public class PolicyUpdateDTO {

    @Schema(description = "政策ID")
    @NotNull(message = "政策ID不能为空")
    private Long id;

    @Schema(description = "政策标题")
    @NotBlank(message = "政策标题不能为空")
    @Size(max = 500, message = "政策标题长度不能超过500个字符")
    private String title;

    @Schema(description = "大类：1国内法规文件 2联合国教科文组织文件 3重要论述")
    @NotNull(message = "大类不能为空")
    private Integer majorCategory;

    @Schema(description = "级别：1国级 2部级 3地方 4其他")
    @NotNull(message = "级别不能为空")
    private Integer level;

    @Schema(description = "小类：1法律 2法规 3规章 4文件 5讲话")
    @NotNull(message = "小类不能为空")
    private Integer subCategory;

    @Schema(description = "发布年份")
    @NotNull(message = "发布年份不能为空")
    private Integer publishYear;

    @Schema(description = "政策内容（富文本）")
    private String content;

    @Schema(description = "编辑人员")
    @Size(max = 100, message = "编辑人员长度不能超过100个字符")
    private String editor;

    @Schema(description = "来源")
    @Size(max = 200, message = "来源长度不能超过200个字符")
    private String source;

    @Schema(description = "状态 0禁用 1启用")
    private Integer status;
}
