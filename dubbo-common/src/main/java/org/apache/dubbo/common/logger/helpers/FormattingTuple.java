/*
 * Copyright (c) 2004-2011 QOS.ch
 * All rights reserved.
 *
 * Permission is hereby granted, free  of charge, to any person obtaining
 * a  copy  of this  software  and  associated  documentation files  (the
 * "Software"), to  deal in  the Software without  restriction, including
 * without limitation  the rights to  use, copy, modify,  merge, publish,
 * distribute,  sublicense, and/or sell  copies of  the Software,  and to
 * permit persons to whom the Software  is furnished to do so, subject to
 * the following conditions:
 *
 * The  above  copyright  notice  and  this permission  notice  shall  be
 * included in all copies or substantial portions of the Software.
 *
 * THE  SOFTWARE IS  PROVIDED  "AS  IS", WITHOUT  WARRANTY  OF ANY  KIND,
 * EXPRESS OR  IMPLIED, INCLUDING  BUT NOT LIMITED  TO THE  WARRANTIES OF
 * MERCHANTABILITY,    FITNESS    FOR    A   PARTICULAR    PURPOSE    AND
 * NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE
 * LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION
 * OF CONTRACT, TORT OR OTHERWISE,  ARISING FROM, OUT OF OR IN CONNECTION
 * WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 *
 */
package org.apache.dubbo.common.logger.helpers;

/**
 * 保存框架日志所需的消息、异常对象、{@code argArray}。
 *
 * Holds the results of formatting done by {@link MessageFormatter}.
 * This is a copy of org.slf4j.helpers.FormattingTuple from slf4j-api.
 */
public class FormattingTuple {

    static public FormattingTuple NULL = new FormattingTuple(null);

    /** 消息。保存 {@link #getMessage} 返回的值。 */
    private String message;

    /** 异常对象。保存 {@link #getThrowable} 返回的值。 */
    private Throwable throwable;

    /** 保存 {@link #getArgArray} 返回的值。 */
    private Object[] argArray;

    /**
     * 沿用本类的构造流程，以 {@code message, null, null} 作为委托参数。
     *
     * @param message 消息
     */
    public FormattingTuple(String message) {
        this(message, null, null);
    }

    /**
     * 构造时保存消息、异常对象、{@code argArray}。
     *
     * @param message 消息
     * @param throwable 异常对象
     */
    public FormattingTuple(String message, Object[] argArray, Throwable throwable) {
        this.message = message;
        this.throwable = throwable;
        this.argArray = argArray;
    }

    /**
     * 读取消息。
     *
     * @return 消息
     */
    public String getMessage() {
        return message;
    }

    /**
     * 返回字段 {@code argArray}。
     */
    public Object[] getArgArray() {
        return argArray;
    }

    /**
     * 读取异常对象。
     *
     * @return 异常对象
     */
    public Throwable getThrowable() {
        return throwable;
    }

}
