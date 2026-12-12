package de.robv.android.xposed;

import android.util.Log;

public final class XposedBridge {
    private static final String TAG = "XposedBridge";

    private XposedBridge() {}

    public static void log(String text) {
        Log.d(TAG, text);
    }

    public static void log(Throwable t) {
        Log.e(TAG, "", t);
    }

    public static <T> T findAndHookMethod(Class<?> clazz, String methodName, Object... parameterTypesAndCallback) throws NoSuchMethodException {
        return (T) XposedHelpers.findAndHookMethod(clazz, methodName, parameterTypesAndCallback);
    }

    public static <T> T findAndHookMethod(String className, ClassLoader classLoader, String methodName, Object... parameterTypesAndCallback) throws NoSuchMethodException, ClassNotFoundException {
        return (T) XposedHelpers.findAndHookMethod(className, classLoader, methodName, parameterTypesAndCallback);
    }

    public static void hookAllMethods(Class<?> clazz, String methodName, XC_MethodHook callback) {
        XposedHelpers.hookAllMethods(clazz, methodName, callback);
    }

    public static void hookAllConstructors(Class<?> clazz, XC_MethodHook callback) {
        XposedHelpers.hookAllConstructors(clazz, callback);
    }

    public static Class<?> getClassByName(String className, ClassLoader classLoader) throws ClassNotFoundException {
        return Class.forName(className, true, classLoader);
    }
}