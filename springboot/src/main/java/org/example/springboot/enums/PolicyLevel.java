package org.example.springboot.enums;

import lombok.Getter;

/**
 * 政策级别枚举
 * @author system
 */
@Getter
public enum PolicyLevel {

    NATIONAL(1, "国级"),
    MINISTRY(2, "部级"),
    LOCAL(3, "地方"),
    OTHER(4, "其他");

    private final Integer code;
    private final String description;

    PolicyLevel(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    public static PolicyLevel getByCode(Integer code) {
        if (code == null) return null;
        for (PolicyLevel item : values()) {
            if (item.getCode().equals(code)) return item;
        }
        return null;
    }
}
