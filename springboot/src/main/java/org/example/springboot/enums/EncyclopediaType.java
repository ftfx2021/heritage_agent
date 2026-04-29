package org.example.springboot.enums;

import lombok.Getter;

/**
 * 百科类型枚举
 * @author system
 */
@Getter
public enum EncyclopediaType {

    APPLY_GUIDE(1, "申报指南"),
    KNOWLEDGE(2, "知识窗");

    private final Integer code;
    private final String description;

    EncyclopediaType(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    public static EncyclopediaType getByCode(Integer code) {
        if (code == null) return null;
        for (EncyclopediaType item : values()) {
            if (item.getCode().equals(code)) return item;
        }
        return null;
    }
}
