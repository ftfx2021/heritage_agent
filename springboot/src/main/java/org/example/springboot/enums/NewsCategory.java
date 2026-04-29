package org.example.springboot.enums;

import lombok.Getter;

/**
 * 资讯大类枚举
 * @author system
 */
@Getter
public enum NewsCategory {

    NEWS(1, "新闻动态"),
    SPECIAL_REPORT(2, "专题报道"),
    NOTICE(3, "通知公告");

    private final Integer code;
    private final String description;

    NewsCategory(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    public static NewsCategory getByCode(Integer code) {
        if (code == null) return null;
        for (NewsCategory item : values()) {
            if (item.getCode().equals(code)) return item;
        }
        return null;
    }
}
