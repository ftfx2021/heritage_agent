package org.example.springboot.enums;

import lombok.Getter;

/**
 * 百科子类型枚举
 * @author system
 */
@Getter
public enum EncyclopediaSubType {

    // 申报指南子类型
    UNESCO_PROJECT(1, "联合国教科文项目"),
    NATIONAL_HERITAGE(2, "国家级非遗代表性项目"),
    NATIONAL_INHERITOR(3, "国家级非遗代表性传承人"),
    NATIONAL_ECO_AREA(4, "国家级文化生态保护区"),

    // 知识窗子类型
    PROFESSIONAL(1, "专业知识"),
    WORK_GUIDE(2, "工作指南");

    private final Integer code;
    private final String description;

    EncyclopediaSubType(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    public static EncyclopediaSubType getByCodeAndType(Integer code, Integer type) {
        if (code == null || type == null) return null;
        if (type == 1) {
            // 申报指南
            switch (code) {
                case 1: return UNESCO_PROJECT;
                case 2: return NATIONAL_HERITAGE;
                case 3: return NATIONAL_INHERITOR;
                case 4: return NATIONAL_ECO_AREA;
                default: return null;
            }
        } else if (type == 2) {
            // 知识窗
            switch (code) {
                case 1: return PROFESSIONAL;
                case 2: return WORK_GUIDE;
                default: return null;
            }
        }
        return null;
    }
}
