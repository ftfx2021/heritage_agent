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
 * 政策法规实体类
 * @author system
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("policy")
@Schema(description = "政策法规实体类")
public class Policy {

    @TableId(type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "政策标题")
    private String title;

    @Schema(description = "大类：1国内法规文件 2联合国教科文组织文件 3重要论述")
    private Integer majorCategory;

    @Schema(description = "级别：1国级 2部级 3地方 4其他")
    private Integer level;

    @Schema(description = "小类：1法律 2法规 3规章 4文件 5讲话")
    private Integer subCategory;

    @Schema(description = "发布年份")
    private Integer publishYear;

    @Schema(description = "政策内容（富文本）")
    private String content;

    @Schema(description = "编辑人员")
    private String editor;

    @Schema(description = "来源")
    private String source;

    @Schema(description = "状态 0禁用 1启用")
    private Integer status;

    @Schema(description = "创建时间")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
