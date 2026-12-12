package de.robv.android.xposed;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

public final class XposedHelpers {
    private XposedHelpers() {}

    public static Class<?> findClass(String className, ClassLoader classLoader) throws ClassNotFoundException {
        return Class.forName(className, true, classLoader);
    }

    public static Class<?> findClassIfExists(String className, ClassLoader classLoader) {
        try {
            return Class.forName(className, true, classLoader);
        } catch (ClassNotFoundException e) {
            return null;
        }
    }

    public static XC_MethodHook.Unhook findAndHookMethod(Class<?> clazz, String methodName, Object... parameterTypesAndCallback) throws NoSuchMethodException {
        XC_MethodHook callback = null;
        List<Class<?>> parameterTypes = new ArrayList<>();

        for (Object obj : parameterTypesAndCallback) {
            if (obj instanceof XC_MethodHook) {
                callback = (XC_MethodHook) obj;
            } else if (obj instanceof Class) {
                parameterTypes.add((Class<?>) obj);
            } else {
                throw new IllegalArgumentException("Invalid parameter: " + obj);
            }
        }

        if (callback == null) {
            throw new IllegalArgumentException("No callback specified");
        }

        Method method = findMethodExact(clazz, methodName, parameterTypes.toArray(new Class[0]));
        return hookMethod(method, callback);
    }

    public static XC_MethodHook.Unhook findAndHookMethod(String className, ClassLoader classLoader, String methodName, Object... parameterTypesAndCallback) throws NoSuchMethodException, ClassNotFoundException {
        return findAndHookMethod(findClass(className, classLoader), methodName, parameterTypesAndCallback);
    }

    public static List<XC_MethodHook.Unhook> hookAllMethods(Class<?> clazz, String methodName, XC_MethodHook callback) {
        List<XC_MethodHook.Unhook> unhooks = new ArrayList<>();
        for (Method method : clazz.getDeclaredMethods()) {
            if (method.getName().equals(methodName)) {
                unhooks.add(hookMethod(method, callback));
            }
        }
        if (unhooks.isEmpty()) {
            for (Method method : clazz.getMethods()) {
                if (method.getName().equals(methodName)) {
                    unhooks.add(hookMethod(method, callback));
                }
            }
        }
        return unhooks;
    }

    public static List<XC_MethodHook.Unhook> hookAllConstructors(Class<?> clazz, XC_MethodHook callback) {
        List<XC_MethodHook.Unhook> unhooks = new ArrayList<>();
        for (Constructor<?> constructor : clazz.getDeclaredConstructors()) {
            unhooks.add(hookConstructor(constructor, callback));
        }
        return unhooks;
    }

    public static XC_MethodHook.Unhook hookMethod(Method method, XC_MethodHook callback) {
        return hookMethodInternal(method, callback);
    }

    public static XC_MethodHook.Unhook hookConstructor(Constructor<?> constructor, XC_MethodHook callback) {
        return hookConstructorInternal(constructor, callback);
    }

    private static XC_MethodHook.Unhook hookMethodInternal(Method method, XC_MethodHook callback) {
        method.setAccessible(true);
        return new XC_MethodHook.Unhook() {
            @Override
            public void unhook() {}
        };
    }

    private static XC_MethodHook.Unhook hookConstructorInternal(Constructor<?> constructor, XC_MethodHook callback) {
        constructor.setAccessible(true);
        return new XC_MethodHook.Unhook() {
            @Override
            public void unhook() {}
        };
    }

    public static Method findMethodExact(Class<?> clazz, String methodName, Class<?>... parameterTypes) throws NoSuchMethodException {
        return clazz.getDeclaredMethod(methodName, parameterTypes);
    }

    public static Method findMethodBestMatch(Class<?> clazz, String methodName, Class<?>... parameterTypes) throws NoSuchMethodException {
        return findMethodExact(clazz, methodName, parameterTypes);
    }

    public static Constructor<?> findConstructorExact(Class<?> clazz, Class<?>... parameterTypes) throws NoSuchMethodException {
        return clazz.getDeclaredConstructor(parameterTypes);
    }

    public static Constructor<?> findConstructorBestMatch(Class<?> clazz, Class<?>... parameterTypes) throws NoSuchMethodException {
        return findConstructorExact(clazz, parameterTypes);
    }

    public static Field findField(Class<?> clazz, String fieldName) throws NoSuchFieldException {
        return clazz.getDeclaredField(fieldName);
    }

    public static Field findFirstFieldByExactType(Class<?> clazz, Class<?> type) throws NoSuchFieldException {
        for (Field field : clazz.getDeclaredFields()) {
            if (field.getType() == type) {
                return field;
            }
        }
        throw new NoSuchFieldException("No field of type " + type.getName() + " in " + clazz.getName());
    }

    public static Object getObjectField(Object obj, Field field) {
        try {
            field.setAccessible(true);
            return field.get(obj);
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    public static void setObjectField(Object obj, Field field, Object value) {
        try {
            field.setAccessible(true);
            field.set(obj, value);
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    public static Object getStaticObjectField(Class<?> clazz, Field field) {
        try {
            field.setAccessible(true);
            return field.get(null);
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    public static void setStaticObjectField(Class<?> clazz, Field field, Object value) {
        try {
            field.setAccessible(true);
            field.set(null, value);
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    public static Object callMethod(Object obj, String methodName, Object... args) {
        try {
            Class<?>[] argTypes = new Class[args.length];
            for (int i = 0; i < args.length; i++) {
                argTypes[i] = args[i] != null ? args[i].getClass() : Object.class;
            }
            Method method = obj.getClass().getDeclaredMethod(methodName, argTypes);
            method.setAccessible(true);
            return method.invoke(obj, args);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static Object callStaticMethod(Class<?> clazz, String methodName, Object... args) {
        try {
            Class<?>[] argTypes = new Class[args.length];
            for (int i = 0; i < args.length; i++) {
                argTypes[i] = args[i] != null ? args[i].getClass() : Object.class;
            }
            Method method = clazz.getDeclaredMethod(methodName, argTypes);
            method.setAccessible(true);
            return method.invoke(null, args);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static Object newInstance(Class<?> clazz, Object... args) {
        try {
            Class<?>[] argTypes = new Class[args.length];
            for (int i = 0; i < args.length; i++) {
                argTypes[i] = args[i] != null ? args[i].getClass() : Object.class;
            }
            Constructor<?> constructor = clazz.getDeclaredConstructor(argTypes);
            constructor.setAccessible(true);
            return constructor.newInstance(args);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static class Unhook {
        public void unhook() {}
    }
}