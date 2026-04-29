package org.example.springboot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 非遗知识库实体
 * 
 * 用于管理知识库文档的元数据和向量化状态
 */
@Data
@TableName("heritage_knowledge")
@Schema(description = "非遗知识库实体")
public class HeritageKnowledge {

    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "知识ID")
    private String id;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "内容(Markdown格式)")
    private String content;

    @Schema(description = "摘要")
    private String summary;

    @Schema(description = "地域")
    private String region;

    @Schema(description = "时期/朝代(逗号分隔)")
    private String period;

    @Schema(description = "类别标签(逗号分隔)")
    private String category;

    @Schema(description = "来源(文件路径或URL)")
    private String source;

    @Schema(description = "状态(0:草稿,1:已发布,2:已删除)")
    private Integer status;

    @Schema(description = "向量化状态(0:未向量化,1:正在向量化,2:向量化成功,-1:失败)")
    private Integer vectorizedStatus;

    @Schema(description = "向量化失败原因")
    private String vectorizedErrorReason;

    @Schema(description = "上次向量化成功时间")
    private LocalDateTime lastVectorizedSuccessTime;

    @Schema(description = "上次开始向量化时间")
    private LocalDateTime vectorizedProcessAt;

    @Schema(description = "向量化重试次数")
    private Integer vectorizedRetryCount;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    @Schema(description = "创建人ID")
    private Long createBy;

    @Schema(description = "更新人ID")
    private Long updateBy;
}
