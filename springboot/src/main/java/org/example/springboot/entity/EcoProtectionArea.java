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
 * 国家级文化生态保护区实体类
 * @author system
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("eco_protection_area")
@Schema(description = "国家级文化生态保护区实体类")
public class EcoProtectionArea {

    @TableId(type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "地区")
    private String region;

    @Schema(description = "实验区批复时间")
    private String experimentApprovalTime;

    @Schema(description = "总体规划批复时间")
    private String planApprovalTime;

    @Schema(description = "保护区批复时间")
    private String areaApprovalTime;

    @Schema(description = "县级单位数")
    private Integer countyUnitCount;

    @Schema(description = "国家级项目数")
    private Integer nationalProjectCount;

    @Schema(description = "介绍（富文本）")
    private String introduction;

    @Schema(description = "状态 0禁用 1启用")
    private Integer status;

    @Schema(description = "创建时间")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
