package org.example.springboot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * AI对话会话实体类
 * 
 * 用于存储用户与AI非遗助手的会话元数据
 */
@Data
@TableName("chat_session")
@Schema(description = "AI对话会话实体")
public class ChatSession {

    @TableId(type = IdType.ASSIGN_UUID)
    @Schema(description = "会话ID（UUID）")
    private String id;

    @Schema(description = "用户ID（未登录为NULL）")
    private Long userId;

    @Schema(description = "会话标题")
    private String title;

    @Schema(description = "消息数量")
    private Integer messageCount;

    @Schema(description = "状态(0:已删除,1:正常)")
    private Integer status;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updateTime;

    /**
     * 最后一条消息摘要（非数据库字段）
     */
    @TableField(exist = false)
    @Schema(description = "最后一条消息摘要")
    private String lastMessage;
}
