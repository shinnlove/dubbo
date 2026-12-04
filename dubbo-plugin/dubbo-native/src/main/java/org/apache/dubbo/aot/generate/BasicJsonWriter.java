/*
 * Copyright 2002-2023 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.apache.dubbo.aot.generate;


import java.io.IOException;
import java.io.Writer;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;


/**
 * 保存预编译元数据所需的写入器。相关操作从 {@code writeObject} 进入。
 *
 * Very basic json writer for the purposes of translating runtime hints to native
 * configuration.
 */
class BasicJsonWriter {

    /** 写入器。 */
    private final IndentingWriter writer;

    /**
     * 使用写入器、{@code singleIndent} 创建 {@code BasicJsonWriter}。
     *
     * Create a new instance with the specified indent value.
     *
     * @param writer       the writer to use
     * @param singleIndent the value of one indent
     */
    public BasicJsonWriter(Writer writer, String singleIndent) {
        this.writer = new IndentingWriter(writer, singleIndent);
    }

    /**
     * 沿用本类的构造流程，以 {@code writer, " "} 作为委托参数。
     *
     * Create a new instance using two whitespaces for the indent.
     *
     * @param writer the writer to use
     */
    public BasicJsonWriter(Writer writer) {
        this(writer, "  ");
    }


    /**
     * 写入对象。具体调用 {@code writeObject(attributes, true)}。
     *
     * Write an object with the specified attributes. Each attribute is
     * written according to its value type:
     * <ul>
     * <li>Map: write the value as a nested object</li>
     * <li>List: write the value as a nested array</li>
     * <li>Otherwise, write a single value</li>
     * </ul>
     *
     * @param attributes the attributes of the object
     */
    public void writeObject(Map<String, Object> attributes) {
        writeObject(attributes, true);
    }

    /**
     * 写入数组。具体调用 {@code writeArray(items, true)}。
     *
     * Write an array with the specified items. Each item in the
     * list is written either as a nested object or as an attribute
     * depending on its type.
     *
     * @param items the items to write
     * @see #writeObject(Map)
     */
    public void writeArray(List<?> items) {
        writeArray(items, true);
    }

    /**
     * 写入对象。内部调用 {@link #writeAll}。
     *
     * @param attributes 属性集合
     */
    private void writeObject(Map<String, Object> attributes, boolean newLine) {
        if (attributes.isEmpty()) {
            this.writer.print("{ }");
        } else {
            this.writer.println("{").indented(writeAll(attributes.entrySet().iterator(),
                entry -> writeAttribute(entry.getKey(), entry.getValue()))).print("}");
        }
        if (newLine) {
            this.writer.println();
        }
    }

    /**
     * 写入数组。内部调用 {@link #writeAll}。
     */
    private void writeArray(List<?> items, boolean newLine) {
        if (items.isEmpty()) {
            this.writer.print("[ ]");
        } else {
            this.writer.println("[")
                .indented(writeAll(items.iterator(), this::writeValue)).print("]");
        }
        if (newLine) {
            this.writer.println();
        }
    }

    private <T> Runnable writeAll(Iterator<T> it, Consumer<T> writer) {
        return () -> {
            while (it.hasNext()) {
                writer.accept(it.next());
                if (it.hasNext()) {
                    this.writer.println(",");
                } else {
                    this.writer.println();
                }
            }
        };
    }

    /**
     * 写入属性。内部调用 {@link #quote}。
     *
     * @param name 名称
     * @param value 值
     */
    private void writeAttribute(String name, Object value) {
        this.writer.print(quote(name) + ": ");
        writeValue(value);
    }

    /**
     * 写入值。其中写入对象的步骤交给 {@code writeObject}。
     *
     * @param value 值
     */
    @SuppressWarnings("unchecked")
    private void writeValue(Object value) {
        if (value instanceof Map<?, ?>) {
            writeObject((Map<String, Object>) value, false);
        } else if (value instanceof List<?>) {
            writeArray((List<?>) value, false);
        } else if (value instanceof CharSequence) {
            this.writer.print(quote(escape((CharSequence) value)));
        } else if (value instanceof Boolean) {
            this.writer.print(Boolean.toString((Boolean) value));
        } else {
            throw new IllegalStateException("unsupported type: " + value.getClass());
        }
    }

    /**
     * 返回路径中使用 {@code "\"" + name + "\""} 作为结果。
     *
     * @param name 名称
     */
    private String quote(String name) {
        return "\"" + name + "\"";
    }


    /**
     * 相关处理委托给 {@code input.chars}。
     *
     * @param input 输入
     */
    private static String escape(CharSequence input) {
        StringBuilder builder = new StringBuilder();
        input.chars().forEach(c -> {
            if (c == '"') {
                builder.append("\\\"");
            } else if (c == '\\') {
                builder.append("\\\\");
            } else if (c == '\b') {
                builder.append("\\b");
            } else if (c == '\f') {
                builder.append("\\f");
            } else if (c == '\n') {
                builder.append("\\n");
            } else if (c == '\r') {
                builder.append("\\r");
            } else if (c == '\t') {
                builder.append("\\t");
            } else if (c <= 0x1F) {
                builder.append(String.format("\\u%04x", c));
            } else {
                builder.append((char) c);
            }
        });
        return builder.toString();
    }


    /**
     * 预编译元数据中的 {@code IndentingWriter}。承接 {@code Writer} 的约定。
     * 主要处理入口为 {@code write}。
     */
    static class IndentingWriter extends Writer {

        /** 由 {@link #close} 关闭的写入器。 */
        private final Writer out;

        private final String singleIndent;

        /** 级别。 */
        private int level = 0;

        /** 由 {@link #refreshIndent} 更新的状态。 */
        private String currentIndent = "";

        /** 由 {@code println} 更新的状态。 */
        private boolean prependIndent = false;

        /**
         * 构造时保存{@code out}、{@code singleIndent}。
         */
        IndentingWriter(Writer out, String singleIndent) {
            this.out = out;
            this.singleIndent = singleIndent;
        }

        /**
         * 内部调用 {@link #write}。
         *
         * Write the specified text.
         *
         * @param string the content to write
         */
        public IndentingWriter print(String string) {
            write(string.toCharArray(), 0, string.length());
            return this;
        }

        /**
         * 内部调用 {@link #write}。
         *
         * Write the specified text and append a new line.
         *
         * @param string the content to write
         */
        public IndentingWriter println(String string) {
            write(string.toCharArray(), 0, string.length());
            return println();
        }

        /**
         * 相关处理委托给 {@code this.out.write}。
         *
         * Write a new line.
         */
        public IndentingWriter println() {
            String separator = System.lineSeparator();
            try {
                this.out.write(separator.toCharArray(), 0, separator.length());
            } catch (IOException ex) {
                throw new IllegalStateException(ex);
            }
            this.prependIndent = true;
            return this;
        }

        /**
         * 内部调用 {@link #indent}。
         *
         * Increase the indentation level and execute the {@link Runnable}. Decrease the
         * indentation level on completion.
         *
         * @param runnable the code to execute within an extra indentation level
         */
        public IndentingWriter indented(Runnable runnable) {
            indent();
            runnable.run();
            return outdent();
        }

        /**
         * 内部调用 {@link #refreshIndent}。
         *
         * Increase the indentation level.
         */
        private IndentingWriter indent() {
            this.level++;
            return refreshIndent();
        }

        /**
         * 内部调用 {@link #refreshIndent}。
         *
         * Decrease the indentation level.
         */
        private IndentingWriter outdent() {
            this.level--;
            return refreshIndent();
        }

        /**
         * 相关处理委托给 {@code str.append}。
         */
        private IndentingWriter refreshIndent() {
            int count = Math.max(0, this.level);
            StringBuilder str = new StringBuilder();
            for (int i = 0; i < count; i++) {
                str.append(this.singleIndent);
            }
            this.currentIndent = str.toString();
            return this;
        }

        /**
         * 相关处理委托给 {@code this.out.write}。
         *
         * @param offset 偏移量
         * @param length 长度
         */
        @Override
        public void write(char[] chars, int offset, int length) {
            try {
                if (this.prependIndent) {
                    this.out.write(this.currentIndent.toCharArray(), 0, this.currentIndent.length());
                    this.prependIndent = false;
                }
                this.out.write(chars, offset, length);
            } catch (IOException ex) {
                throw new IllegalStateException(ex);
            }
        }

        /**
         * 将处理委托给下层对象。具体调用 {@code this.out.flush()}。
         */
        @Override
        public void flush() throws IOException {
            this.out.flush();
        }

        /**
         * 将处理委托给下层对象。具体调用 {@code this.out.close()}。
         */
        @Override
        public void close() throws IOException {
            this.out.close();
        }

    }

}
