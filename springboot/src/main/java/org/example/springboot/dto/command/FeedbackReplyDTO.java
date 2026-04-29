package org.example.springboot.dto.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 用户反馈回复命令DTO（后台使用）
 * @author system
 */
@Data
@Schema(description = "用户反馈回复命令")
public class FeedbackReplyDTO {

    @Schema(description = "回复内容")
    @NotBlank(message = "回复内容不能为空")
    @Size(max = 2000, message = "回复内容长度不能超过2000个字符")
    private String reply;
}
