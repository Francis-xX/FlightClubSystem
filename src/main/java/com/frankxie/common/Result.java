package com.frankxie.common;

/**
 * 统一响应结果封装类
 *
 * 在前后端分离的项目中，后端返回给前端的数据格式必须统一，否则前端处理起来会非常混乱。
 * 我设计了这个 Result 类作为所有接口的标准响应格式，包含三个核心字段：
 * - success：布尔值，告诉前端这次请求是成功还是失败
 * - message：文字说明，成功时可以是"操作成功"，失败时是具体的错误原因
 * - data：泛型数据载体，可以装任何类型的业务数据（列表、对象、数字都行）
 *
 * 前端拿到响应后，统一先看 success 字段决定走成功还是失败的逻辑，
 * 然后从 message 里取提示信息显示给用户，从 data 里取业务数据渲染页面。
 * 
 * 我还提供了一系列静态工厂方法（success()、error()），这样在 Controller 里调用起来很简洁：
 *   return Result.success(memberList);     // 成功，附带数据
 *   return Result.error("用户名不存在");    // 失败，附带错误信息
 *
 * 用泛型 <T> 是为了让 data 字段能承载任意类型，不用做类型强转。
 *
 * @param <T> 响应数据的类型，可以是任何对象
 */
public class Result<T> {

    // 请求是否成功。前端用这个字段来决定走成功分支还是失败分支
    private boolean success;
    // 提示信息。成功时一般是"操作成功"，失败时是具体的错误描述，前端会用它做 Toast 提示
    private String message;
    // 业务数据。成功时装载查询结果或操作结果，失败时通常为 null
    private T data;

    public Result() {
    }

    public Result(boolean success, String message, T data) {
        this.success = success;
        this.message = message;
        this.data = data;
    }

    /**
     * 快速构造一个成功响应（不带数据）。
     * 适用于删除、更新等不需要返回具体数据的操作。
     */
    public static <T> Result<T> success() {
        return new Result<>(true, "操作成功", null);
    }

    /**
     * 快速构造一个成功响应（带数据）。
     * 最常用的方法，查询操作基本都用这个。
     */
    public static <T> Result<T> success(T data) {
        return new Result<>(true, "操作成功", data);
    }

    /**
     * 快速构造一个成功响应（自定义消息）。
     * 有时候需要告诉用户一些特殊的成功信息，比如"密码修改成功，请重新登录"。
     */
    public static Result<Void> success(String message) {
        return new Result<>(true, message, null);
    }

    /**
     * 快速构造一个成功响应（自定义消息 + 数据）。
     * 既要返回数据，又要自定义提示文案时使用。
     */
    public static <T> Result<T> success(String message, T data) {
        return new Result<>(true, message, data);
    }

    /**
     * 快速构造一个失败响应。
     * 传入错误信息，前端会弹出这个信息提示用户。
     */
    public static <T> Result<T> error(String message) {
        return new Result<>(false, message, null);
    }

    /**
     * 快速构造一个失败响应（带数据）。
     * 少数情况下，失败时也需要返回一些辅助信息（比如哪些字段校验没通过）。
     */
    public static <T> Result<T> error(String message, T data) {
        return new Result<>(false, message, data);
    }

    // ==================== Getter / Setter ====================

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }
}
