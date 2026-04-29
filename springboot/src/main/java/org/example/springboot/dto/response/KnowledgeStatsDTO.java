package org.example.springboot.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 知识库统计信息 DTO
 */
@Data
@Schema(description = "知识库统计信息")
public class KnowledgeStatsDTO {

    @Schema(description = "总发布文档数")
    private Integer totalPublished;

    @Schema(description = "向量化成功数")
    private Integer successfullyVectorized;

    @Schema(description = "正在向量化数")
    private Integer inProgressVectorization;

    @Schema(description = "向量化失败数")
    private Integer failedVectorization;

    @Schema(description = "待向量化数")
    private Integer pendingVectorization;

    @Schema(description = "文档向量化状态列表")
    private List<KnowledgeVectorizationStatus> knowledgeStatuses;

    @Data
    @Schema(description = "知识文档向量化状态")
    public static class KnowledgeVectorizationStatus {

        @Schema(description = "知识ID")
        private String knowledgeId;

        @Schema(description = "标题")
        private String title;

        @Schema(description = "地域")
        private String region;

        @Schema(description = "向量化状态")
        private Integer vectorizedStatus;

        @Schema(description = "向量化失败原因")
        private String vectorizedErrorReason;

        @Schema(description = "上次向量化成功时间")
        private LocalDateTime lastVectorizedSuccessTime;
    }
}
