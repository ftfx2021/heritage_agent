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
 * 联合国教科文组织非物质文化遗产名录（名册）实体类
 * @author system
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("unesco_registry")
@Schema(description = "联合国教科文组织非物质文化遗产名录（名册）实体类")
public class UnescoRegistry {

    @TableId(type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "项目名称")
    private String name;

    @Schema(description = "封面图片路径")
    private String coverUrl;

    @Schema(description = "申报方式 1联合申报 2单独申报")
    private Integer declarationMethod;

    @Schema(description = "列入年份")
    private Integer inscriptionYear;

    @Schema(description = "申报国家ID")
    private Long declaringCountryId;

    @Schema(description = "类型ID")
    private Long typeId;

    @Schema(description = "项目简介（富文本）")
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
