package org.example.springboot.dto.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 用户反馈创建命令DTO（前台提交）
 * @author system
 */
@Data
@Schema(description = "用户反馈创建命令")
public class FeedbackCreateDTO {

    @Schema(description = "姓名")
    @NotBlank(message = "姓名不能为空")
    @Size(max = 100, message = "姓名长度不能超过100个字符")
    private String name;

    @Schema(description = "电子邮箱")
    @NotBlank(message = "邮箱不能为空")
    @Email(message = "邮箱格式不正确")
    @Size(max = 200, message = "邮箱长度不能超过200个字符")
    private String email;

    @Schema(description = "留言内容")
    @NotBlank(message = "留言内容不能为空")
    @Size(max = 2000, message = "留言内容长度不能超过2000个字符")
    private String content;
}
