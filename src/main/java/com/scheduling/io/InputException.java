package com.scheduling.io;

/**
 * 输入数据加载失败（文件缺失或格式错误）时抛出，绝不静默吞掉错误。
 */
public class InputException extends RuntimeException {

    public InputException(String message) {
        super(message);
    }

    public InputException(String message, Throwable cause) {
        super(message, cause);
    }
}
