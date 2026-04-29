package org.example.springboot.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 资讯实体类
 * @author system
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("news")
@Schema(description = "资讯实体类")
public class News {

    @TableId(type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "资讯标题")
    private String title;

    @Schema(description = "大类：1新闻动态 2专题报道 3通知公告")
    private Integer category;

    @Schema(description = "子类（仅新闻动态）：1要闻 2地方新闻")
    private Integer subCategory;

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

    @Schema(description = "创建时间")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
