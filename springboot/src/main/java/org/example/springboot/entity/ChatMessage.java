package org.example.springboot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * AI对话消息实体类
 * 
 * 用于存储用户与AI非遗助手的对话消息内容
 */
@Data
@TableName("chat_message")
@Schema(description = "AI对话消息实体")
public class ChatMessage {

    @TableId(type = IdType.AUTO)
    @Schema(description = "消息ID")
    private Long id;

    @Schema(description = "会话ID")
    private String sessionId;

    @Schema(description = "角色(user/assistant/system)")
    private String role;

    @Schema(description = "消息内容")
    private String content;

    @Schema(description = "AI思考过程（JSON格式）")
    private String thinkingProcess;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;
}
