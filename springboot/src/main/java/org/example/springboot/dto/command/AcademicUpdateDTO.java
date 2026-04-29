package org.example.springboot.dto.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 学术更新DTO
 * @author system
 */
@Data
@Schema(description = "学术更新DTO")
public class AcademicUpdateDTO {

    @Schema(description = "ID")
    @NotNull(message = "ID不能为空")
    private Long id;

    @Schema(description = "标题")
    @NotBlank(message = "标题不能为空")
    @Size(max = 500, message = "标题长度不能超过500个字符")
    private String title;

    @Schema(description = "类别：1论坛 2调研 3访谈 4学科建设")
    @NotNull(message = "类别不能为空")
    private Integer category;

    @Schema(description = "摘要")
    @Size(max = 1000, message = "摘要长度不能超过1000个字符")
    private String summary;

    @Schema(description = "封面图片路径")
    private String coverUrl;

    @Schema(description = "富文本内容")
    private String content;

    @Schema(description = "作者")
    @Size(max = 100, message = "作者长度不能超过100个字符")
    private String author;

    @Schema(description = "来源")
    @Size(max = 200, message = "来源长度不能超过200个字符")
    private String source;

    @Schema(description = "状态 0禁用 1启用")
    private Integer status;
}
