package org.example.springboot.enums;

import lombok.Getter;

/**
 * 政策大类枚举
 * @author system
 */
@Getter
public enum PolicyMajorCategory {

    DOMESTIC_REGULATION(1, "国内法规文件"),
    UNESCO_DOCUMENT(2, "联合国教科文组织文件"),
    IMPORTANT_DISCOURSE(3, "重要论述");

    private final Integer code;
    private final String description;

    PolicyMajorCategory(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    public static PolicyMajorCategory getByCode(Integer code) {
        if (code == null) return null;
        for (PolicyMajorCategory item : values()) {
            if (item.getCode().equals(code)) return item;
        }
        return null;
    }
}
