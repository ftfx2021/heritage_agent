package org.example.springboot.enums;

import lombok.Getter;

/**
 * 向量化状态枚举
 */
@Getter
public enum VectorizedStatus {

    NO(0, "未向量化"),
    ON_GOING(1, "正在向量化"),
    SUCCESS(2, "向量化成功"),
    ERROR(-1, "向量化失败");

    private final Integer code;
    private final String desc;

    VectorizedStatus(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static VectorizedStatus fromCode(Integer code) {
        if (code == null) return NO;
        for (VectorizedStatus status : values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        return NO;
    }
}
