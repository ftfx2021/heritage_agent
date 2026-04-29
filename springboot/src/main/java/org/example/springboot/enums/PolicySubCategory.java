package org.example.springboot.enums;

import lombok.Getter;

/**
 * 政策小类枚举
 * @author system
 */
@Getter
public enum PolicySubCategory {

    LAW(1, "法律"),
    REGULATION(2, "法规"),
    RULE(3, "规章"),
    DOCUMENT(4, "文件"),
    SPEECH(5, "讲话");

    private final Integer code;
    private final String description;

    PolicySubCategory(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    public static PolicySubCategory getByCode(Integer code) {
        if (code == null) return null;
        for (PolicySubCategory item : values()) {
            if (item.getCode().equals(code)) return item;
        }
        return null;
    }
}
