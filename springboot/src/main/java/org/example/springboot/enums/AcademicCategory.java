package org.example.springboot.enums;

import lombok.Getter;

/**
 * 学术类别枚举
 * @author system
 */
@Getter
public enum AcademicCategory {

    FORUM(1, "论坛"),
    RESEARCH(2, "调研"),
    INTERVIEW(3, "访谈"),
    DISCIPLINE(4, "学科建设");

    private final Integer code;
    private final String description;

    AcademicCategory(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    public static AcademicCategory getByCode(Integer code) {
        if (code == null) return null;
        for (AcademicCategory item : values()) {
            if (item.getCode().equals(code)) return item;
        }
        return null;
    }
}
