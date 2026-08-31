package com.ogawa.sleepstagetcpserver.util;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author yaozhenyang
 * @fileName GsonUtil
 * @createTime 2020/12/3 15:11
 * @email yzy.tao@ogawatech.com.cn
 * @describe GSON 工具类
 */
@Slf4j
public class GsonUtil {
    private static final Gson gson = new GsonBuilder().create();

    public static String bean2Json(Object obj) {
        return gson.toJson(obj);
    }

    /**
     * 将对象转json，空值字段输出
     */
    public static String bean2Json2(Object obj) {
        Gson gson1 = new GsonBuilder().serializeNulls().create();
        return gson1.toJson(obj);
    }

    public static Object json2Bean(String jsonStr, Class<?> clazz) {
        return gson.fromJson(jsonStr, clazz);
    }

    /**
     * Gson字符串数组转成List对象[泛型操作]
     */
    public static <T> List<T> parseString2List(String json, Class<?> clazz) {
        //泛型转换
        Type type = new ParameterizedTypeImpl(clazz);
        return new Gson().fromJson(json, type);
    }

    /**
     * Gson解析不支持泛型，利用ParameterizedType获取泛型参数类型
     */
    private static class ParameterizedTypeImpl implements ParameterizedType {
        Class<?> clazz;

        public ParameterizedTypeImpl(Class<?> clz) {
            clazz = clz;
        }

        @Override
        public Type[] getActualTypeArguments() {
            //返回实际类型组成的数据
            return new Type[]{clazz};
        }

        @Override
        public Type getRawType() {
            //返回原生类型，即HashMap
            return List.class;
        }

        @Override
        public Type getOwnerType() {
            //返回Type对象
            return null;
        }
    }

    public static String jsonFormatter(String uglyJsonStr) {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        JsonParser jp = new JsonParser();
        JsonElement je = jp.parse(uglyJsonStr);
        return gson.toJson(je);
    }

    /**
     * Gson字符串直接转JSONObject对象
     */
//    public static JSONObject uglyJsonToBean(String uglyJsonStr) {
//        return JSONArray.parseObject(uglyJsonStr);
//    }

    static GsonBuilder gsonBuilder = null;

    static {
        gsonBuilder = new GsonBuilder();
        gsonBuilder.setDateFormat("yyyy-MM-dd HH:mm:ss");
    }

    public static Gson getGson() {
        return gsonBuilder.create();
    }

    /**
     * Gson字符串数组转成List对象[泛型操作]
     */
    public static List<Object> jsonToList(String s) {
        return gson.fromJson(s, new TypeToken<List<Object>>() {
        }.getType());
    }

    public static <T> T fromJson(String json, Type type) {
        return getGson().fromJson(json, type);
    }

    public static JsonObject getAsJsonObject(String s) {
        if (validate(s)) {
            JsonParser parser = new JsonParser();
            return parser.parse(s).getAsJsonObject();
        } else {
            return new JsonObject();
        }
    }

    public static JsonArray getAsJsonArray(String s) {
        JsonParser parser = new JsonParser();
        return parser.parse(s).getAsJsonArray();
    }

    /**
     * Google Gson
     * 判断是否合法
     *
     * @param jsonStr String
     * @return boolean
     */
    public static boolean validate(String jsonStr) {
        JsonElement jsonElement;
        try {
            jsonElement = new JsonParser().parse(jsonStr);
        } catch (Exception e) {
            return false;
        }
        if (jsonElement == null) {
            return false;
        }
        return jsonElement.isJsonObject();
    }

    /**
     * 转成Json字符串
     */
    public static String toJson(Object object) {
        return gson.toJson(object);
    }

    /**
     * Json转Java对象
     */
    public static <T> T fromJson(String json, Class<T> clz) {
        return gson.fromJson(json, clz);
    }

    /**
     * Json转List集合
     */
    public static <T> List<T> jsonToList(String json, Class<T> clz) {
        Type type = new TypeToken<List<T>>() {
        }.getType();
        return gson.fromJson(json, type);
    }

    /**
     * Json转List集合,遇到解析不了的，就使用这个
     */
    public static <T> List<T> fromJsonList(String json, Class<T> cls) {
        List<T> mList = new ArrayList<T>();
        JsonArray array = new JsonParser().parse(json).getAsJsonArray();
        Gson mGson = new Gson();
        for (final JsonElement elem : array) {
            mList.add(mGson.fromJson(elem, cls));
        }
        return mList;
    }

    /**
     * Json转换成Map的List集合对象
     */
    public static <T> List<Map<String, T>> toListMap(String json, Class<T> clz) {
        Type type = new TypeToken<List<Map<String, T>>>() {
        }.getType();
        return gson.fromJson(json, type);
    }

    /**
     * Json转Map对象
     */
    public static <T> Map<String, T> toMap(String json, Class<T> clz) {
        Type type = new TypeToken<Map<String, T>>() {
        }.getType();
        return gson.fromJson(json, type);
    }
}
