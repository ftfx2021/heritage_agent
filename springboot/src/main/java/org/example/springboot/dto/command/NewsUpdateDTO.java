package org.example.springboot.dto.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 资讯更新DTO
 * @author system
 */
@Data
@Schema(description = "资讯更新DTO")
public class NewsUpdateDTO {

    @Schema(description = "资讯ID")
    @NotNull(message = "资讯ID不能为空")
    private Long id;

    @Schema(description = "资讯标题")
    @NotBlank(message = "标题不能为空")
    @Size(max = 500, message = "标题长度不能超过500个字符")
    private String title;

    @Schema(description = "大类：1新闻动态 2专题报道 3通知公告")
    @NotNull(message = "大类不能为空")
    private Integer category;

    @Schema(description = "子类（仅新闻动态）：1要闻 2地方新闻")
    private Integer subCategory;

    @Schema(description = "摘要")
    @Size(max = 1000, message = "摘要长度不能超过1000个字符")
    private String summary;

    @Schema(description = "封面图片路径")
    private String coverUrl;

    @Schema(description = "资讯内容（富文本）")
    private String content;

    @Schema(description = "编辑人员")
    @Size(max = 100, message = "编辑人员长度不能超过100个字符")
    private String editor;

    @Schema(description = "来源")
    @Size(max = 200, message = "来源长度不能超过200个字符")
    private String source;

    @Schema(description = "是否推介 0否 1是")
    private Integer isFeatured;

    @Schema(description = "状态 0禁用 1启用")
    private Integer status;
}
