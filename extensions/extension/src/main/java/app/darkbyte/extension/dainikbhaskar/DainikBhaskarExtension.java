package app.darkbyte.extension.dainikbhaskar;

import android.content.Context;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.LinearInterpolator;
import android.view.animation.RotateAnimation;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collection;

@SuppressWarnings("unused")
public final class DainikBhaskarExtension {

    private static final int API_BTN_TAG = 0x44420001;
    private static final int API_LABEL_TAG = 0x44420003;
    private static volatile WeakReference<TextView> apiLabelRef = null;
    private static volatile boolean useApiV1 = false;
    private static volatile boolean isPinned = false;
    private static volatile boolean pendingRetry = false;
    private static volatile boolean isLoading = false;
    private static volatile long activeStoryId = Long.MIN_VALUE;
    private static volatile WeakReference<Object> fragmentRef = null;
    private static volatile WeakReference<Object> viewModelRef = null;
    private static volatile WeakReference<ImageView> apiButtonRef = null;
    private static volatile Method refreshMethod = null;
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final Runnable LOADING_TIMEOUT_RUNNABLE = new Runnable() {
        @Override
        public void run() {
            finishLoading();
        }
    };

    private DainikBhaskarExtension() {
    }

    public static void onFetchStarted() {
        isLoading = true;
        MAIN_HANDLER.removeCallbacks(LOADING_TIMEOUT_RUNNABLE);
        MAIN_HANDLER.postDelayed(LOADING_TIMEOUT_RUNNABLE, 6000L);
        updateLoadingStateOnMainThread(true);
    }

    public static void onNewsDetailDtoParsed(Object dtoObj) {
        if (dtoObj == null) {
            finishLoading();
            return;
        }

        WeakReference<Object> ref = fragmentRef;
        if (ref == null || ref.get() == null) {
            finishLoading();
            return;
        }

        try {
            long storyId = extractStoryId(dtoObj);
            if (storyId != Long.MIN_VALUE && storyId != activeStoryId) {
                activeStoryId = storyId;
                useApiV1 = false;
                isPinned = false;
                pendingRetry = false;
            }

            boolean isLocked = isDtoLocked(dtoObj);

            if (!isLocked) {
                // Only clear auto-retry flag if we weren't just completing the API 1.0 fallback
                pendingRetry = false;
                finishLoading();
                updateButtonAppearanceOnMainThread();
                return;
            }

            if (isPinned) {
                finishLoading();
                return;
            }

            if (pendingRetry) {
                // Already switched to API 1.0 for this article — do not revert to 2.0 on secondary reload
                pendingRetry = false;
                finishLoading();
                updateButtonAppearanceOnMainThread();
                return;
            }

            // First lock/incomplete response on API 2.0 for this story -> switch to API 1.0 and reload
            pendingRetry = true;
            setApiVersionAuto(true);
            updateButtonAppearanceOnMainThread();
            MAIN_HANDLER.post(new Runnable() {
                @Override
                public void run() {
                    triggerRefresh();
                }
            });
        } catch (Throwable t) {
            finishLoading();
        }
    }

    private static long extractStoryId(Object dtoObj) {
        Object val = getObjectField(dtoObj, "storyId");
        if (val instanceof Long) {
            return (Long) val;
        }
        return Long.MIN_VALUE;
    }

    private static boolean isDtoLocked(Object dtoObj) {
        String lockType = getStringField(dtoObj, "articleLockType");
        if (lockType != null) {
            String trimmed = lockType.trim();
            if (!trimmed.isEmpty()
                    && !"NONE".equalsIgnoreCase(trimmed)
                    && !"FREE".equalsIgnoreCase(trimmed)
                    && !"UNLOCKED".equalsIgnoreCase(trimmed)
                    && !"NULL".equalsIgnoreCase(trimmed)) {
                return true;
            }
        }

        Object promptObj = getObjectField(dtoObj, "prompt");
        if (promptObj != null) {
            String promptStr = promptObj.toString();
            if (promptStr != null && !promptStr.equals("{}") && !promptStr.equals("null")) {
                String upper = promptStr.toUpperCase();
                if (upper.contains("BLOCKER")
                        || upper.contains("PAYWALL")
                        || upper.contains("LOCK")
                        || upper.contains("PREMIUM")
                        || upper.contains("SUBSCRIBE")) {
                    return true;
                }
            }
        }

        Object templateContent = getObjectField(dtoObj, "templateContent");
        if (templateContent instanceof Collection && ((Collection<?>) templateContent).isEmpty()) {
            return true;
        }

        return false;
    }

    private static String getStringField(Object obj, String fieldName) {
        Object val = getObjectField(obj, fieldName);
        return val instanceof String ? (String) val : null;
    }

    private static Object getObjectField(Object obj, String fieldName) {
        if (obj == null) return null;
        Class<?> cls = obj.getClass();
        while (cls != null && cls != Object.class) {
            try {
                Field f = cls.getDeclaredField(fieldName);
                f.setAccessible(true);
                return f.get(obj);
            } catch (NoSuchFieldException ignored) {
                cls = cls.getSuperclass();
            } catch (Throwable ignored) {
                return null;
            }
        }
        return null;
    }

    public static boolean isApiV1Enabled() {
        return useApiV1;
    }

    public static boolean toggleApiVersion() {
        useApiV1 = !useApiV1;
        isPinned = true;
        pendingRetry = false;
        return useApiV1;
    }

    public static void setApiVersionAuto(boolean v1) {
        useApiV1 = v1;
    }

    public static boolean isPinned() {
        return isPinned;
    }

    public static void clearPin() {
        isPinned = false;
    }

    public static boolean handleMenuItemTap(int itemId) {
        if (itemId != 4) {
            return false;
        }
        toggleApiVersion();
        updateButtonAppearanceOnMainThread();
        triggerRefresh();
        return true;
    }

    public static String getApiVersion() {
        return useApiV1 ? "1.0" : "2.0";
    }

    public static String getApiMenuTitle() {
        return useApiV1 ? "API: 1.0 ✓" : "API: 2.0 ✓";
    }

    public static void setFragmentRef(Object fragment) {
        if (fragment != null) {
            fragmentRef = new WeakReference<>(fragment);
            viewModelRef = null;
            refreshMethod = null;
            prewarmViewModel(fragment);
        }
    }

    public static void onToolbarReady(Object fragment, Object toolbarObj) {
        setFragmentRef(fragment);
        injectApiToggleButton(toolbarObj);
    }

    private static void prewarmViewModel(Object fragment) {
        try {
            Object vm = resolveViewModel(fragment);
            if (vm != null) {
                viewModelRef = new WeakReference<>(vm);
                if (refreshMethod == null) {
                    refreshMethod = vm.getClass().getMethod("refreshNewsDetail", boolean.class);
                }
            }
        } catch (Throwable ignored) {}
    }

    private static Object resolveViewModel(Object fragment) {
        if (fragment == null) return null;
        Class<?> cls = fragment.getClass();
        while (cls != null && cls != Object.class) {
            try {
                Method getVm = cls.getDeclaredMethod("getNewsDetailViewModel");
                getVm.setAccessible(true);
                Object vm = getVm.invoke(fragment);
                if (vm != null) return vm;
            } catch (NoSuchMethodException ignored) {
                cls = cls.getSuperclass();
            } catch (Throwable ignored) {
                break;
            }
        }
        cls = fragment.getClass();
        while (cls != null && cls != Object.class) {
            for (Field f : cls.getDeclaredFields()) {
                try {
                    f.setAccessible(true);
                    Object val = f.get(fragment);
                    if (val != null) {
                        String typeName = val.getClass().getName();
                        if (typeName.contains("NewsDetailViewModel")) {
                            return val;
                        }
                        if (typeName.contains("ViewModelLazy") || typeName.contains("Lazy")) {
                            Method getValue = val.getClass().getMethod("getValue");
                            Object lazyVal = getValue.invoke(val);
                            if (lazyVal != null && lazyVal.getClass().getName().contains("NewsDetailViewModel")) {
                                return lazyVal;
                            }
                        }
                    }
                } catch (Throwable ignored) {}
            }
            cls = cls.getSuperclass();
        }
        return null;
    }

    public static void triggerRefresh() {
        onFetchStarted();
        MAIN_HANDLER.postDelayed(new Runnable() {
            @Override
            public void run() {
                triggerRefreshNow();
            }
        }, 250L);
    }

    private static void triggerRefreshNow() {
        WeakReference<Object> ref = fragmentRef;
        Object fragment = ref != null ? ref.get() : null;

        if (fragment != null) {
            try {
                Method getView = fragment.getClass().getMethod("getView");
                Object rootObj = getView.invoke(fragment);
                if (rootObj instanceof View) {
                    ViewGroup swipeLayout = findViewByClassNameFragment((View) rootObj, "SwipeRefreshLayout");
                    if (swipeLayout != null) {
                        try {
                            Method setRefreshing = swipeLayout.getClass().getMethod("setRefreshing", boolean.class);
                            setRefreshing.invoke(swipeLayout, true);
                        } catch (Throwable ignored) {}

                        Object listener = getObjectField(swipeLayout, "mListener");
                        if (listener != null) {
                            try {
                                Method onRefresh = listener.getClass().getMethod("h");
                                onRefresh.invoke(listener);
                                return;
                            } catch (NoSuchMethodException ignored) {
                                try {
                                    Method onRefresh = listener.getClass().getMethod("onRefresh");
                                    onRefresh.invoke(listener);
                                    return;
                                } catch (Throwable ignored2) {}
                            }
                        }
                    }
                }
            } catch (Throwable ignored) {}
        }

        try {
            Object vm = viewModelRef != null ? viewModelRef.get() : null;
            if (vm == null) {
                vm = resolveViewModel(fragment);
                if (vm != null) {
                    viewModelRef = new WeakReference<>(vm);
                }
            }
            if (vm != null) {
                if (refreshMethod == null) {
                    refreshMethod = vm.getClass().getMethod("refreshNewsDetail", boolean.class);
                }
                refreshMethod.invoke(vm, true);
            }
        } catch (Throwable ignored) {}
    }

    public static void injectApiToggleButton(Object toolbarObj) {
        if (!(toolbarObj instanceof View)) return;
        final View toolbarView = (View) toolbarObj;
        toolbarView.post(new Runnable() {
            @Override
            public void run() {
                injectApiToggleButtonDeferred(toolbarView);
            }
        });
    }

    private static String getShortApiVersionText() {
        return useApiV1 ? "1.0" : "2.0";
    }

    private static void injectApiToggleButtonDeferred(View toolbarView) {
        try {
            if (!(toolbarView instanceof ViewGroup)) return;
            ViewGroup toolbarGroup = (ViewGroup) toolbarView;

            View existingBtnView = toolbarGroup.findViewWithTag(API_BTN_TAG);
            View existingLabelView = toolbarGroup.findViewWithTag(API_LABEL_TAG);
            if (existingBtnView instanceof ImageView) {
                ImageView existingBtn = (ImageView) existingBtnView;
                apiButtonRef = new WeakReference<>(existingBtn);
                updateApiButtonTint(existingBtn);
                applyLoadingSpinner(existingBtn, isLoading);
                if (existingLabelView instanceof TextView) {
                    TextView existingLabel = (TextView) existingLabelView;
                    apiLabelRef = new WeakReference<>(existingLabel);
                    updateApiLabel(existingLabel);
                }
                return;
            }

            ViewGroup actionMenuView = findViewByClassNameFragment(toolbarGroup, "ActionMenuView");
            if (actionMenuView == null) return;

            Context ctx = toolbarGroup.getContext();
            float density = ctx.getResources().getDisplayMetrics().density;
            Drawable syncIcon = ctx.getResources().getDrawable(0x7f080328, ctx.getTheme());

            final ImageView apiBtn = new ImageView(ctx);
            apiBtn.setTag(API_BTN_TAG);
            int btnPad = (int) (8 * density);
            apiBtn.setPadding(btnPad, 0, (int) (4 * density), 0);
            apiBtn.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            if (syncIcon != null) {
                apiBtn.setImageDrawable(syncIcon.mutate());
            }
            updateApiButtonTint(apiBtn);
            apiBtn.setContentDescription(getApiMenuTitle());
            apiBtn.setClickable(true);
            apiBtn.setFocusable(true);

            final TextView apiLabel = new TextView(ctx);
            apiLabel.setTag(API_LABEL_TAG);
            apiLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
            apiLabel.setTypeface(Typeface.DEFAULT_BOLD);
            apiLabel.setGravity(Gravity.CENTER_VERTICAL);
            apiLabel.setPadding((int) (2 * density), 0, (int) (8 * density), 0);
            updateApiLabel(apiLabel);

            View.OnClickListener toggleClickListener = new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    toggleApiVersion();
                    updateButtonAppearanceOnMainThread();
                    Toast.makeText(
                            v.getContext(),
                            "API: " + (useApiV1 ? "1.0" : "2.0"),
                            Toast.LENGTH_SHORT
                    ).show();
                    triggerRefresh();
                }
            };

            apiBtn.setOnClickListener(toggleClickListener);
            apiLabel.setOnClickListener(toggleClickListener);

            ViewGroup.MarginLayoutParams btnLp = new ViewGroup.MarginLayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
            );
            ViewGroup.MarginLayoutParams labelLp = new ViewGroup.MarginLayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
            );

            actionMenuView.addView(apiBtn, 0, btnLp);
            actionMenuView.addView(apiLabel, 1, labelLp);

            apiButtonRef = new WeakReference<>(apiBtn);
            apiLabelRef = new WeakReference<>(apiLabel);
            applyLoadingSpinner(apiBtn, isLoading);
            actionMenuView.requestLayout();
            toolbarGroup.requestLayout();
        } catch (Throwable ignored) {
        }
    }

    private static void updateApiLabel(TextView label) {
        if (label == null) return;
        label.setText(getShortApiVersionText());
        label.setTextColor(useApiV1 ? Color.WHITE : 0xCCFFFFFF);
    }

    private static ViewGroup findViewByClassNameFragment(View root, String nameFragment) {
        if (!(root instanceof ViewGroup)) return null;
        if (root.getClass().getName().contains(nameFragment)) {
            return (ViewGroup) root;
        }
        ViewGroup vg = (ViewGroup) root;
        for (int i = 0; i < vg.getChildCount(); i++) {
            ViewGroup found = findViewByClassNameFragment(vg.getChildAt(i), nameFragment);
            if (found != null) return found;
        }
        return null;
    }

    private static void finishLoading() {
        isLoading = false;
        MAIN_HANDLER.removeCallbacks(LOADING_TIMEOUT_RUNNABLE);
        updateLoadingStateOnMainThread(false);
    }

    private static void updateLoadingStateOnMainThread(final boolean loading) {
        MAIN_HANDLER.post(new Runnable() {
            @Override
            public void run() {
                WeakReference<ImageView> ref = apiButtonRef;
                if (ref == null) return;
                ImageView btn = ref.get();
                if (btn == null) return;
                updateApiButtonTint(btn);
                btn.setContentDescription(getApiMenuTitle());
                applyLoadingSpinner(btn, loading);
            }
        });
    }

    private static void updateButtonAppearanceOnMainThread() {
        MAIN_HANDLER.post(new Runnable() {
            @Override
            public void run() {
                WeakReference<ImageView> btnRef = apiButtonRef;
                if (btnRef != null) {
                    ImageView btn = btnRef.get();
                    if (btn != null) {
                        updateApiButtonTint(btn);
                        btn.setContentDescription(getApiMenuTitle());
                    }
                }
                WeakReference<TextView> lblRef = apiLabelRef;
                if (lblRef != null) {
                    TextView lbl = lblRef.get();
                    if (lbl != null) {
                        updateApiLabel(lbl);
                    }
                }
            }
        });
    }

    private static void applyLoadingSpinner(ImageView btn, boolean loading) {
        if (btn == null) return;
        btn.setEnabled(true);
        if (loading) {
            if (btn.getAnimation() == null) {
                RotateAnimation spin = new RotateAnimation(
                        0f, 360f,
                        Animation.RELATIVE_TO_SELF, 0.5f,
                        Animation.RELATIVE_TO_SELF, 0.5f
                );
                spin.setDuration(700L);
                spin.setRepeatCount(Animation.INFINITE);
                spin.setInterpolator(new LinearInterpolator());
                btn.startAnimation(spin);
            }
        } else {
            btn.clearAnimation();
        }
    }

    private static void updateApiButtonTint(ImageView btn) {
        if (btn == null) return;
        int color = useApiV1 ? Color.WHITE : 0x99FFFFFF;
        btn.setColorFilter(color, PorterDuff.Mode.SRC_IN);
    }
}