/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.apache.dubbo.common.utils.json;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * 供框架公共工具测试使用的 {@code Service}。可从 {@code sayHi} 访问这个对象。
 */
public interface Service {
    /**
     * 测试服务的 {@code sayHi} 契约。调用方接收 {@code String} 类型的结果。
     *
     * @param name 名称
     */
    String sayHi(String name);

    /**
     * 测试服务的 {@code testList} 契约。调用方接收 {@code List<String>} 类型的结果。
     */
    List<String> testList();

    /**
     * 测试服务的 {@code testInt} 契约。调用方接收 {@code int} 类型的结果。
     */
    int testInt();

    /**
     * 测试服务的 {@code testIntArr} 契约。调用方接收 {@code int[]} 类型的结果。
     */
    int[] testIntArr();

    /**
     * 测试服务的 {@code testInteger} 契约。调用方接收 {@code Integer} 类型的结果。
     */
    Integer testInteger();

    /**
     * 测试服务的 {@code testIntegerArr} 契约。调用方接收 {@code Integer[]} 类型的结果。
     */
    Integer[] testIntegerArr();

    /**
     * 测试服务的 {@code testIntegerList} 契约。调用方接收 {@code List<Integer>} 类型的结果。
     */
    List<Integer> testIntegerList();

    /**
     * 测试服务的 {@code testShort} 契约。调用方接收 {@code short} 类型的结果。
     */
    short testShort();

    /**
     * 测试服务的 {@code testShortArr} 契约。调用方接收 {@code short[]} 类型的结果。
     */
    short[] testShortArr();

    /**
     * 测试服务的 {@code testSShort} 契约。调用方接收 {@code Short} 类型的结果。
     */
    Short testSShort();

    /**
     * 测试服务的 {@code testSShortArr} 契约。调用方接收 {@code Short[]} 类型的结果。
     */
    Short[] testSShortArr();

    /**
     * 测试服务的 {@code testShortList} 契约。调用方接收 {@code List<Short>} 类型的结果。
     */
    List<Short> testShortList();

    /**
     * 测试服务的 {@code testByte} 契约。调用方接收 {@code byte} 类型的结果。
     */
    byte testByte();

    /**
     * 测试服务的 {@code testByteArr} 契约。调用方接收 {@code byte[]} 类型的结果。
     */
    byte[] testByteArr();

    /**
     * 测试服务的 {@code testBByte} 契约。调用方接收 {@code Byte} 类型的结果。
     */
    Byte testBByte();

    /**
     * 测试服务的 {@code testBByteArr} 契约。调用方接收 {@code Byte[]} 类型的结果。
     */
    Byte[] testBByteArr();

    /**
     * 测试服务的 {@code testByteList} 契约。调用方接收 {@code ArrayList<Byte>} 类型的结果。
     */
    ArrayList<Byte> testByteList();

    /**
     * 测试服务的 {@code testFloat} 契约。调用方接收 {@code float} 类型的结果。
     */
    float testFloat();

    /**
     * 测试服务的 {@code testFloatArr} 契约。调用方接收 {@code float[]} 类型的结果。
     */
    float[] testFloatArr();

    /**
     * 测试服务的 {@code testFFloat} 契约。调用方接收 {@code Float} 类型的结果。
     */
    Float testFFloat();

    /**
     * 测试服务的 {@code testFloatArray} 契约。调用方接收 {@code Float[]} 类型的结果。
     */
    Float[] testFloatArray();

    /**
     * 测试服务的 {@code testFloatList} 契约。调用方接收 {@code List<Float>} 类型的结果。
     */
    List<Float> testFloatList();

    /**
     * 测试服务的 {@code testBoolean} 契约。调用方接收 {@code boolean} 类型的结果。
     *
     * @return 条件是否成立
     */
    boolean testBoolean();

    /**
     * 测试服务的 {@code testBooleanArr} 契约。调用方接收 {@code boolean[]} 类型的结果。
     *
     * @return 条件是否成立
     */
    boolean[] testBooleanArr();

    /**
     * 测试服务的 {@code testBBoolean} 契约。调用方接收 {@code Boolean} 类型的结果。
     *
     * @return 布尔结果
     */
    Boolean testBBoolean();

    /**
     * 测试服务的 {@code testBooleanArray} 契约。调用方接收 {@code Boolean[]} 类型的结果。
     *
     * @return 布尔结果
     */
    Boolean[] testBooleanArray();

    /**
     * 测试服务的 {@code testBooleanList} 契约。调用方接收 {@code List<Boolean>} 类型的结果。
     */
    List<Boolean> testBooleanList();

    /**
     * 测试服务的 {@code testChar} 契约。调用方接收 {@code char} 类型的结果。
     */
    char testChar();

    /**
     * 测试服务的 {@code testCharArr} 契约。调用方接收 {@code char[]} 类型的结果。
     */
    char[] testCharArr();

    /**
     * 测试服务的 {@code testCharacter} 契约。调用方接收 {@code Character} 类型的结果。
     */
    Character testCharacter();

    /**
     * 测试服务的 {@code testCharacterArr} 契约。调用方接收 {@code Character[]} 类型的结果。
     */
    Character[] testCharacterArr();

    /**
     * 测试服务的 {@code testCharacterList} 契约。调用方接收 {@code List<Character>} 类型的结果。
     */
    List<Character> testCharacterList();

    /**
     * 测试服务的 {@code testCharacterListArr} 契约。
     * 调用方接收 {@code List<Character[]>} 类型的结果。
     */
    List<Character[]> testCharacterListArr();

    /**
     * 测试服务的 {@code testString} 契约。调用方接收 {@code String} 类型的结果。
     */
    String testString();

    /**
     * 测试服务的 {@code testStringArr} 契约。调用方接收 {@code String[]} 类型的结果。
     */
    String[] testStringArr();

    /**
     * 测试服务的 {@code testStringList} 契约。调用方接收 {@code List<String>} 类型的结果。
     */
    List<String> testStringList();

    /**
     * 测试服务的 {@code testStringListArr} 契约。调用方接收 {@code List<String[]>} 类型的结果。
     */
    List<String[]> testStringListArr();

    /**
     * 测试服务的 {@code testNull} 契约。调用方接收 {@code String} 类型的结果。
     */
    String testNull();

    /**
     * 测试服务的 {@code testDate} 契约。调用方接收 {@code Date} 类型的结果。
     */
    Date testDate();

    /**
     * 测试服务的 {@code testCalendar} 契约。调用方接收 {@code Calendar} 类型的结果。
     */
    Calendar testCalendar();

    /**
     * 测试服务的 {@code testLocalTime} 契约。调用方接收 {@code LocalTime} 类型的结果。
     */
    LocalTime testLocalTime();

    /**
     * 测试服务的 {@code testLocalDate} 契约。调用方接收 {@code LocalDate} 类型的结果。
     */
    LocalDate testLocalDate();

    /**
     * 测试服务的 {@code testLocalDateTime} 契约。调用方接收 {@code LocalDateTime} 类型的结果。
     */
    LocalDateTime testLocalDateTime();

    /**
     * 测试服务的 {@code testZoneDateTime} 契约。调用方接收 {@code ZonedDateTime} 类型的结果。
     */
    ZonedDateTime testZoneDateTime();

    /**
     * 测试服务的 {@code testMap} 契约。调用方接收 {@code Map<Integer, String>} 类型的结果。
     */
    Map<Integer, String> testMap();

    /**
     * 测试服务的 {@code testSet} 契约。调用方接收 {@code Set<Integer>} 类型的结果。
     */
    Set<Integer> testSet();

    /**
     * 测试服务的 {@code testOptionalEmpty} 契约。调用方接收 {@code Optional<Integer>} 类型的结果。
     */
    Optional<Integer> testOptionalEmpty();

    /**
     * 测试服务的 {@code testOptionalInteger} 契约。
     * 调用方接收 {@code Optional<Integer>} 类型的结果。
     */
    Optional<Integer> testOptionalInteger();

    /**
     * 测试服务的 {@code testOptionalString} 契约。调用方接收 {@code Optional<String>} 类型的结果。
     */
    Optional<String> testOptionalString();

    /**
     * 测试服务的 {@code testEnum} 契约。调用方接收 {@code Color} 类型的结果。
     */
    Color testEnum();

    /**
     * 测试服务的 {@code testRecord} 契约。调用方接收 {@code Range} 类型的结果。
     */
    Range testRecord();

    /**
     * 测试服务的 {@code testInterface} 契约。调用方接收 {@code Printer} 类型的结果。
     */
    Printer testInterface();

    /**
     * 测试服务的 {@code testObject} 契约。调用方接收 {@code Teacher} 类型的结果。
     */
    Teacher testObject();

    /**
     * 测试服务的 {@code testObjectList} 契约。调用方接收 {@code List<Teacher>} 类型的结果。
     */
    List<Teacher> testObjectList();

    /**
     * 测试服务的 {@code testTemplate} 契约。调用方接收 {@code Student<Integer>} 类型的结果。
     */
    Student<Integer> testTemplate();

    /**
     * 测试服务的 {@code testStream} 契约。调用方接收 {@code InputStream} 类型的结果。
     */
    InputStream testStream() throws FileNotFoundException;

    /**
     * 测试服务的 {@code testIterator} 契约。调用方接收 {@code Iterator<String>} 类型的结果。
     */
    Iterator<String> testIterator();

    /**
     * 测试服务的 {@code testAbstract} 契约。调用方接收 {@code AbstractObject} 类型的结果。
     */
    AbstractObject testAbstract();
}
