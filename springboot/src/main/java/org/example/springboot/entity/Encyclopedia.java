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
 * 百科实体类
 * @author system
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("encyclopedia")
@Schema(description = "百科实体类")
public class Encyclopedia {

    @TableId(type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "类型：1申报指南 2知识窗")
    private Integer type;

    @Schema(description = "子类型")
    private Integer subType;

    @Schema(description = "排序序号")
    private Integer sortOrder;

    @Schema(description = "关键词")
    private String keywords;

    @Schema(description = "相关程序")
    private String procedureText;

    @Schema(description = "所需材料")
    private String materialText;

    @Schema(description = "工作要求")
    private String requirementText;

    @Schema(description = "详细内容（知识窗用）")
    private String content;

    @Schema(description = "状态 0禁用 1启用")
    private Integer status;

    @Schema(description = "创建时间")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
