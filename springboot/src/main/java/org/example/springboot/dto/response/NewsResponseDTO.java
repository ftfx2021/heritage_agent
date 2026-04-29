package org.example.springboot.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 资讯响应DTO
 * @author system
 */
@Data
@Schema(description = "资讯响应DTO")
public class NewsResponseDTO {

    @Schema(description = "资讯ID")
    private Long id;

    @Schema(description = "资讯标题")
    private String title;

    @Schema(description = "大类代码")
    private Integer category;

    @Schema(description = "大类描述")
    private String categoryDesc;

    @Schema(description = "子类代码")
    private Integer subCategory;

    @Schema(description = "子类描述")
    private String subCategoryDesc;

    @Schema(description = "摘要")
    private String summary;

    @Schema(description = "封面图片路径")
    private String coverUrl;

    @Schema(description = "资讯内容（富文本）")
    private String content;

    @Schema(description = "编辑人员")
    private String editor;

    @Schema(description = "来源")
    private String source;

    @Schema(description = "是否推介 0否 1是")
    private Integer isFeatured;

    @Schema(description = "状态 0禁用 1启用")
    private Integer status;

    @Schema(description = "状态描述")
    private String statusDesc;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
