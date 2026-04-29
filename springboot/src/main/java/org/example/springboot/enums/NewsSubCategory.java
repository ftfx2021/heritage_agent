package org.example.springboot.enums;

import lombok.Getter;

/**
 * 新闻动态子类枚举
 * @author system
 */
@Getter
public enum NewsSubCategory {

    IMPORTANT(1, "要闻"),
    LOCAL(2, "地方新闻");

    private final Integer code;
    private final String description;

    NewsSubCategory(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    public static NewsSubCategory getByCode(Integer code) {
        if (code == null) return null;
        for (NewsSubCategory item : values()) {
            if (item.getCode().equals(code)) return item;
        }
        return null;
    }
}
