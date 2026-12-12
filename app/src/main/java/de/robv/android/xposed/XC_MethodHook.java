package de.robv.android.xposed;

public abstract class XC_MethodHook {
    public static class MethodHookParam {
        public Object thisObject;
        public Object[] args;
        public Object result;
        public Throwable throwable;
        public boolean hasResult = false;
        public boolean hasThrowable = false;

        public Object getResult() { return result; }
        public void setResult(Object result) { this.result = result; hasResult = true; }
        public Throwable getThrowable() { return throwable; }
        public void setThrowable(Throwable throwable) { this.throwable = throwable; hasThrowable = true; }
    }

    public static class Unhook {
        public void unhook() {}
    }

    public void beforeHookedMethod(MethodHookParam param) throws Throwable {}
    public void afterHookedMethod(MethodHookParam param) throws Throwable {}
}