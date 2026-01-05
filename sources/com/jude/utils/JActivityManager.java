package com.jude.utils;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;
import android.text.TextUtils;
import java.util.Stack;

/* loaded from: classes2.dex */
public class JActivityManager {
    private static Stack<Activity> activityStack = new Stack<>();
    private static final JActivityLifecycleCallbacks instance = new JActivityLifecycleCallbacks();

    private static class JActivityLifecycleCallbacks implements Application.ActivityLifecycleCallbacks {
        private JActivityLifecycleCallbacks() {
        }

        @Override // android.app.Application.ActivityLifecycleCallbacks
        public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
        }

        @Override // android.app.Application.ActivityLifecycleCallbacks
        public void onActivityStarted(Activity activity) {
        }

        @Override // android.app.Application.ActivityLifecycleCallbacks
        public void onActivityResumed(Activity activity) {
            JActivityManager.activityStack.remove(activity);
            JActivityManager.activityStack.push(activity);
        }

        @Override // android.app.Application.ActivityLifecycleCallbacks
        public void onActivityPaused(Activity activity) {
        }

        @Override // android.app.Application.ActivityLifecycleCallbacks
        public void onActivityStopped(Activity activity) {
        }

        @Override // android.app.Application.ActivityLifecycleCallbacks
        public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
        }

        @Override // android.app.Application.ActivityLifecycleCallbacks
        public void onActivityDestroyed(Activity activity) {
            JActivityManager.activityStack.remove(activity);
        }
    }

    public static Application.ActivityLifecycleCallbacks getActivityLifecycleCallbacks() {
        return instance;
    }

    public static Activity currentActivity() {
        if (activityStack.isEmpty()) {
            return null;
        }
        Activity activity = activityStack.peek();
        return activity;
    }

    public static void closeActivity(Activity activity) {
        if (activity != null) {
            activityStack.remove(activity);
            activity.finish();
        }
    }

    public void closeAllActivity() {
        while (true) {
            Activity activity = currentActivity();
            if (activity != null) {
                closeActivity(activity);
            } else {
                return;
            }
        }
    }

    public static void closeActivityByName(String name) {
        int index = activityStack.size() - 1;
        do {
            Activity activity = activityStack.get(index);
            if (activity != null) {
                String activityName = activity.getComponentName().getClassName();
                if (!TextUtils.equals(name, activityName)) {
                    index--;
                } else {
                    closeActivity(activity);
                    return;
                }
            } else {
                return;
            }
        } while (index >= 0);
    }

    public static String getCurrentActivityName() {
        Activity activity = currentActivity();
        if (activity == null) {
            return "";
        }
        String name = activity.getComponentName().getClassName().toString();
        return name;
    }

    public static Stack<Activity> getActivityStack() {
        Stack<Activity> stack = new Stack<>();
        stack.addAll(activityStack);
        return stack;
    }
}
