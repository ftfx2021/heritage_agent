package org.example.springboot.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户反馈响应DTO
 * @author system
 */
@Data
@Schema(description = "用户反馈响应")
public class FeedbackResponseDTO {

    @Schema(description = "反馈ID")
    private Long id;

    @Schema(description = "姓名")
    private String name;

    @Schema(description = "电子邮箱")
    private String email;

    @Schema(description = "留言内容")
    private String content;

    @Schema(description = "状态：0未处理 1已处理")
    private Integer status;

    @Schema(description = "回复内容")
    private String reply;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
