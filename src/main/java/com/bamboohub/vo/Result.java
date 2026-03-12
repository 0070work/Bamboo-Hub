package com.bamboohub.vo;

import lombok.Data;

import java.io.Serializable;

@Data
public class Result implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 状态码：200-成功，500-失败
     */
    private Integer code;

    /**
     * 提示信息
     */
    private String msg;

    /**
     * 返回数据
     */
    private Object data;

    public Result() {
    }

    public Result(Integer code, String msg, Object data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    /**
     * 成功返回结果
     */
    public static Result success() {
        return new Result(200, "success", null);
    }

    /**
     * 成功返回结果
     * @param data 返回数据
     */
    public static Result success(Object data) {
        return new Result(200, "success", data);
    }

    /**
     * 成功返回结果
     * @param msg 提示信息
     * @param data 返回数据
     */
    public static Result success(String msg, Object data) {
        return new Result(200, msg, data);
    }

    /**
     * 失败返回结果
     */
    public static Result error() {
        return new Result(500, "error", null);
    }

    /**
     * 失败返回结果
     * @param msg 提示信息
     */
    public static Result error(String msg) {
        return new Result(500, msg, null);
    }

    /**
     * 失败返回结果
     * @param code 状态码
     * @param msg 提示信息
     */
    public static Result error(Integer code, String msg) {
        return new Result(code, msg, null);
    }
}
