package com.easy.monitor.common;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Collections;
import java.util.Map;

@Data
@Schema(description = "统一响应结构")
public class Result<T> {

    private static final Map<String, Object> EMPTY_DATA = Collections.emptyMap();

    @Schema(description = "状态码，200 表示成功", example = "200")
    private Integer code;

    @Schema(description = "提示信息", example = "success")
    private String message;

    @Schema(description = "业务数据")
    private T data;

    private Result(Integer code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public static <T> Result<T> success() {
        return new Result<>(200, "success", castEmptyData());
    }

    public static <T> Result<T> success(T data) {
        return new Result<>(200, "success", data);
    }

    public static <T> Result<T> success(String message, T data) {
        return new Result<>(200, message, data);
    }

    public static <T> Result<T> error(String message) {
        return new Result<>(500, message, null);
    }

    public static <T> Result<T> error(Integer code, String message) {
        return new Result<>(code, message, null);
    }

    @SuppressWarnings("unchecked")
    private static <T> T castEmptyData() {
        return (T) EMPTY_DATA;
    }
}
