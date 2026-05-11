package com.youlu.util;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.youlu.domain.BasePojo;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
 
public class QueryWrapperUtil {
    public static <T extends BasePojo> QueryWrapper<T> getWrapper(T entity) {
        QueryWrapper<T> wrapper = new QueryWrapper<>();
        Class<? extends BasePojo> entityClass = entity.getClass();
        Field[] declaredFields = entityClass.getDeclaredFields();
        for (Field declaredField : declaredFields) {
            String name = declaredField.getName();
            if (!name.equals("serialVersionUID")) {
                String getName = StrUtil.upperFirstAndAddPre(name, "get");
                Method method = null;
                try {
                    method = entityClass.getMethod(getName);
                    Object obj = method.invoke(entity);
                    String column = StrUtil.toSymbolCase(name, '_');
                    wrapper.eq(ObjectUtil.isNotEmpty(obj), column, obj);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
 
        }
        return wrapper;
    }
 
    public static <T extends BasePojo> QueryWrapper<T> getWrapper(T entity, Map<String, String> map) {
        QueryWrapper<T> wrapper = new QueryWrapper<>();
        Class<? extends BasePojo> entityClass = entity.getClass();
        Field[] declaredFields = entityClass.getDeclaredFields();
        for (Field declaredField : declaredFields) {
            String name = declaredField.getName();
            if (!name.equals("serialVersionUID")) {
                String getName = StrUtil.upperFirstAndAddPre(name, "get");
                Method method = null;
                try {
                    method = entityClass.getMethod(getName);
                    Object obj = method.invoke(entity);
                    String column = StrUtil.toSymbolCase(name, '_');
                    String mybatisValue = map.get(name);
                    if (StrUtil.isNotEmpty(mybatisValue)) {
                        switch (mybatisValue) {
                            case "isNull":
                                wrapper.isNull(column);
                                break;
                            case "isNotNull":
                                wrapper.isNotNull(column);
                                break;
                            case "eq":
                                wrapper.eq(ObjectUtil.isNotEmpty(obj), column, obj);
                                break;
                            case "ne":
                                wrapper.ne(ObjectUtil.isNotEmpty(obj), column, obj);
                                break;
                            case "like":
                                wrapper.like(ObjectUtil.isNotEmpty(obj), column, obj);
                                break;
                            case "notLike":
                                wrapper.notLike(ObjectUtil.isNotEmpty(obj), column, obj);
                                break;
                            case "likeRight":
                                wrapper.likeRight(ObjectUtil.isNotEmpty(obj), column, obj);
                                break;
                            case "likeLeft":
                                wrapper.likeLeft(ObjectUtil.isNotEmpty(obj), column, obj);
                                break;
                            case "lt":
                                wrapper.lt(ObjectUtil.isNotEmpty(obj), column, obj);
                                break;
                            case "le":
                                wrapper.le(ObjectUtil.isNotEmpty(obj), column, obj);
                                break;
                            case "gt":
                                wrapper.gt(ObjectUtil.isNotEmpty(obj), column, obj);
                                break;
                            case "ge":
                                wrapper.ge(ObjectUtil.isNotEmpty(obj), column, obj);
                                break;
                            default:
                                break;
                        }
                    }
 
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
 
        }
        return wrapper;
    }
}