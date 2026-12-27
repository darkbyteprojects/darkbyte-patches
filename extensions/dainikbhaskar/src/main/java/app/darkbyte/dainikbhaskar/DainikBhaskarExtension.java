package app.darkbyte.dainikbhaskar;

import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.LinearInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

@SuppressWarnings("unused")
public final class DainikBhaskarExtension {

    private static final int API_BTN_TAG = 0x44420001;

    private static final String PREFS_NAME = "db_ext_prefs";
    private static final String KEY_USE_API_V1 = "use_api_v1";

    private static volatile boolean useApiV1 = false;
    private static volatile boolean prefsLoaded = false;
    private static volatile Context appContext = null;
    private static volatile boolean isLoading = false;
    private static volatile WeakReference<Object> fragmentRef = null;
    private static volatile WeakReference<Object> viewModelRef = null;
    private static volatile WeakReference<Object> subscriptionViewModelRef = null;
    private static volatile WeakReference<ApiPillSwitchView> apiPillRef = null;
    private static volatile Method refreshMethod = null;
    private static final int COLOR_PILL_TRACK_OFF = 0x40FFFFFF;
    private static final int COLOR_PILL_TRACK_ON = 0xFFFF6D00;
    private static final int COLOR_PILL_THUMB = Color.WHITE;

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
        finishLoading();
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

    private static Context resolveAppContext(Context fallback) {
        if (appContext != null) {
            return appContext;
        }
        if (fallback != null) {
            Context app = fallback.getApplicationContext();
            appContext = app != null ? app : fallback;
            return appContext;
        }
        try {
            Class<?> atClass = Class.forName("android.app.ActivityThread");
            Method currentApp = atClass.getMethod("currentApplication");
            Object appObj = currentApp.invoke(null);
            if (appObj instanceof Context) {
                appContext = (Context) appObj;
                return appContext;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static void ensurePrefsLoaded(Context fallback) {
        if (prefsLoaded) return;
        Context ctx = resolveAppContext(fallback);
        if (ctx == null) return;
        try {
            SharedPreferences prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            useApiV1 = prefs.getBoolean(KEY_USE_API_V1, false);
            prefsLoaded = true;
        } catch (Throwable ignored) {
        }
    }

    private static void saveApiV1State(Context fallback, boolean enabled) {
        Context ctx = resolveAppContext(fallback);
        if (ctx == null) return;
        try {
            ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putBoolean(KEY_USE_API_V1, enabled)
                    .apply();
        } catch (Throwable ignored) {
        }
    }

    private static boolean isCurrentStateV1() {
        ensurePrefsLoaded(null);
        return useApiV1;
    }

    public static boolean isApiV1Enabled() {
        return isCurrentStateV1();
    }

    public static boolean toggleApiVersion() {
        ensurePrefsLoaded(null);
        boolean nextV1 = !useApiV1;
        useApiV1 = nextV1;
        prefsLoaded = true;
        saveApiV1State(null, nextV1);
        return nextV1;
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
        return isCurrentStateV1() ? "1.0" : "2.0";
    }

    public static String getApiMenuTitle() {
        return "API: " + getShortApiVersionText() + " ✓";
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

    public static void injectApiToggleButtonFromView(Object viewObj) {
        if (!(viewObj instanceof View)) return;
        final View rootView = (View) viewObj;
        rootView.post(new Runnable() {
            @Override
            public void run() {
                try {
                    ViewGroup toolbarGroup = findViewByClassNameFragment(rootView, "Toolbar");
                    if (toolbarGroup != null) {
                        injectApiToggleButton(toolbarGroup);
                    }
                } catch (Throwable ignored) {
                }
            }
        });
    }

    private static volatile String sCurrentLoginSource = null;

    public static void setCurrentLoginSource(Object flowDeepLinkData) {
        if (flowDeepLinkData == null) {
            sCurrentLoginSource = null;
            return;
        }
        sCurrentLoginSource = getStringField(flowDeepLinkData, "a");
    }

    public static boolean isCurrentLoginSourceAllowed() {
        String source = sCurrentLoginSource;
        if (source == null) {
            return false;
        }
        String lower = source.trim().toLowerCase();
        if ("profile section".equals(lower)) {
            return true;
        }
        if (lower.contains("e-paper") || lower.contains("epaper")) {
            return true;
        }
        if (lower.contains("coupon") || lower.contains("subscription") || lower.contains("offer") || lower.contains("membership") || lower.contains("reward")) {
            return true;
        }
        return false;
    }

    public static boolean shouldAllowLogin(Object loginDeepLinkData) {
        if (loginDeepLinkData == null) {
            return false;
        }
        String source = getStringField(loginDeepLinkData, "a");
        if (source == null) {
            return false;
        }
        String lower = source.trim().toLowerCase();
        if ("profile section".equals(lower)) {
            return true;
        }
        if (lower.contains("e-paper") || lower.contains("epaper")) {
            return true;
        }
        return false;
    }

    public static void handleLoginScreenCreated(Object loginDeepLinkData, final Object skipButtonObj) {
        if (shouldAllowLogin(loginDeepLinkData)) {
            return;
        }
        if (!(skipButtonObj instanceof View)) {
            return;
        }
        final View skipBtn = (View) skipButtonObj;
        skipBtn.setVisibility(View.VISIBLE);
        skipBtn.post(new Runnable() {
            @Override
            public void run() {
                try {
                    skipBtn.setVisibility(View.VISIBLE);
                    skipBtn.performClick();
                } catch (Throwable ignored) {
                }
            }
        });
    }

    public static void handleLoginFlowCancellation(Object fragmentObj) {
        if (fragmentObj == null) return;
        try {
            Method iMethod = null;
            Class<?> cls = fragmentObj.getClass();
            while (cls != null && cls != Object.class) {
                try {
                    iMethod = cls.getDeclaredMethod("i");
                    break;
                } catch (NoSuchMethodException e) {
                    cls = cls.getSuperclass();
                }
            }
            if (iMethod != null) {
                iMethod.setAccessible(true);
                Object flowController = iMethod.invoke(fragmentObj);
                if (flowController != null) {
                    Method aMethod = null;
                    Class<?> fcCls = flowController.getClass();
                    while (fcCls != null && fcCls != Object.class) {
                        for (Method m : fcCls.getDeclaredMethods()) {
                            if (m.getParameterTypes().length == 1 && m.getParameterTypes()[0] == boolean.class) {
                                aMethod = m;
                                break;
                            }
                        }
                        if (aMethod != null) break;
                        fcCls = fcCls.getSuperclass();
                    }
                    if (aMethod != null) {
                        aMethod.setAccessible(true);
                        aMethod.invoke(flowController, false);
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    public static void dismissSubscriptionFragment(Object fragmentObj) {
        if (fragmentObj == null) return;
        try {
            Method getActivity = fragmentObj.getClass().getMethod("requireActivity");
            getActivity.setAccessible(true);
            Object activity = getActivity.invoke(fragmentObj);
            if (activity instanceof android.app.Activity) {
                ((android.app.Activity) activity).finish();
                return;
            }
        } catch (Throwable ignored) {}
        try {
            Method getParentMgr = fragmentObj.getClass().getMethod("getParentFragmentManager");
            getParentMgr.setAccessible(true);
            Object fm = getParentMgr.invoke(fragmentObj);
            Method popBackStack = fm.getClass().getMethod("popBackStack");
            popBackStack.invoke(fm);
        } catch (Throwable ignored) {}
    }

    public static void onSubscriptionFragmentReady(Object fragment) {
        if (fragment == null) return;
        try {
            Method getVm = null;
            try {
                getVm = fragment.getClass().getDeclaredMethod("j");
            } catch (Throwable ignored) {
                try {
                    getVm = fragment.getClass().getMethod("j");
                } catch (Throwable ignored2) {}
            }
            if (getVm != null) {
                getVm.setAccessible(true);
                final Object vm = getVm.invoke(fragment);
                if (vm != null) {
                    subscriptionViewModelRef = new WeakReference<>(vm);
                    pushActiveSubscriptionToViewModel(vm, null);
                }
            }
        } catch (Throwable ignored) {
        }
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
        return isCurrentStateV1() ? "1.0" : "2.0";
    }

    private static void injectApiToggleButtonDeferred(View toolbarView) {
        try {
            if (!(toolbarView instanceof ViewGroup)) return;
            ViewGroup toolbarGroup = (ViewGroup) toolbarView;

            View existingPillView = toolbarGroup.findViewWithTag(API_BTN_TAG);
            if (existingPillView instanceof ApiPillSwitchView) {
                ApiPillSwitchView existingPill = (ApiPillSwitchView) existingPillView;
                apiPillRef = new WeakReference<>(existingPill);
                existingPill.setLoading(isLoading);
                existingPill.setContentDescription(getApiMenuTitle());
                return;
            }

            ViewGroup actionMenuView = findViewByClassNameFragment(toolbarGroup, "ActionMenuView");
            if (actionMenuView == null) return;

            Context ctx = toolbarGroup.getContext();
            ensurePrefsLoaded(ctx);

            final ApiPillSwitchView pill = new ApiPillSwitchView(ctx);
            pill.setTag(API_BTN_TAG);
            pill.setChecked(isCurrentStateV1(), false);
            pill.setContentDescription(getApiMenuTitle());
            pill.setClickable(true);
            pill.setFocusable(true);

            pill.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    boolean nowV1 = toggleApiVersion();
                    pill.setChecked(nowV1, true);
                    pill.setContentDescription(getApiMenuTitle());
                    Toast.makeText(
                            v.getContext(),
                            nowV1 ? "Premium On" : "Premium Off",
                            Toast.LENGTH_SHORT
                    ).show();
                    triggerRefresh();
                }
            });

            float density = ctx.getResources().getDisplayMetrics().density;
            ViewGroup.MarginLayoutParams pillLp = new ViewGroup.MarginLayoutParams(
                    (int) (58 * density),
                    (int) (30 * density)
            );
            pillLp.leftMargin = (int) (6 * density);
            pillLp.rightMargin = (int) (6 * density);

            actionMenuView.addView(pill, 0, pillLp);

            apiPillRef = new WeakReference<>(pill);
            pill.setLoading(isLoading);
            actionMenuView.requestLayout();
            toolbarGroup.requestLayout();
        } catch (Throwable ignored) {
        }
    }

    /**
     * Self-drawn animated pill switch: slides thumb with overshoot easing and
     * crossfades the track color between "off" (API 2.0, muted) and
     * "on" (API 1.0, premium orange) states. Replaces the old icon+label pair.
     */
    public static final class ApiPillSwitchView extends View {
        private float thumbPos = 0f; // 0f = off (left), 1f = on (right)
        private int trackColor = COLOR_PILL_TRACK_OFF;
        private boolean loading = false;
        private float spinAngle = 0f;
        private ValueAnimator positionAnim;
        private ValueAnimator colorAnim;
        private ValueAnimator spinAnim;

        private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint thumbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint spinPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF trackRect = new RectF();

        public ApiPillSwitchView(Context ctx) {
            super(ctx);
            thumbPaint.setColor(COLOR_PILL_THUMB);
            textPaint.setTypeface(Typeface.DEFAULT_BOLD);
            textPaint.setTextAlign(Paint.Align.CENTER);
            spinPaint.setStyle(Paint.Style.STROKE);
            spinPaint.setColor(Color.WHITE);
        }

        public void setChecked(boolean isOn, boolean animate) {
            float targetPos = isOn ? 1f : 0f;
            int targetColor = isOn ? COLOR_PILL_TRACK_ON : COLOR_PILL_TRACK_OFF;

            if (positionAnim != null) positionAnim.cancel();
            if (colorAnim != null) colorAnim.cancel();

            if (!animate) {
                thumbPos = targetPos;
                trackColor = targetColor;
                invalidate();
                return;
            }

            positionAnim = ValueAnimator.ofFloat(thumbPos, targetPos);
            positionAnim.setDuration(260L);
            positionAnim.setInterpolator(new OvershootInterpolator(1.6f));
            positionAnim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(ValueAnimator animation) {
                    thumbPos = (float) animation.getAnimatedValue();
                    invalidate();
                }
            });
            positionAnim.start();

            colorAnim = ValueAnimator.ofObject(new ArgbEvaluator(), trackColor, targetColor);
            colorAnim.setDuration(220L);
            colorAnim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(ValueAnimator animation) {
                    trackColor = (int) animation.getAnimatedValue();
                    invalidate();
                }
            });
            colorAnim.start();

            animate().scaleX(0.9f).scaleY(0.9f).setDuration(70).withEndAction(new Runnable() {
                @Override
                public void run() {
                    animate().scaleX(1f).scaleY(1f).setDuration(140).start();
                }
            }).start();
        }

        public void setLoading(boolean isLoadingNow) {
            loading = isLoadingNow;
            if (loading) {
                if (spinAnim == null || !spinAnim.isRunning()) {
                    spinAnim = ValueAnimator.ofFloat(0f, 360f);
                    spinAnim.setDuration(700L);
                    spinAnim.setRepeatCount(ValueAnimator.INFINITE);
                    spinAnim.setInterpolator(new LinearInterpolator());
                    spinAnim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                        @Override
                        public void onAnimationUpdate(ValueAnimator animation) {
                            spinAngle = (float) animation.getAnimatedValue();
                            invalidate();
                        }
                    });
                    spinAnim.start();
                }
            } else if (spinAnim != null) {
                spinAnim.cancel();
                spinAnim = null;
                invalidate();
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth();
            float h = getHeight();
            if (w <= 0 || h <= 0) return;

            float trackInset = h * 0.08f;
            trackRect.set(trackInset, trackInset, w - trackInset, h - trackInset);
            float trackRadius = trackRect.height() / 2f;
            trackPaint.setColor(trackColor);
            canvas.drawRoundRect(trackRect, trackRadius, trackRadius, trackPaint);

            float thumbRadius = (trackRect.height() / 2f) - (h * 0.05f);
            float travel = trackRect.width() - (thumbRadius * 2f) - (h * 0.10f);
            float thumbCx = trackRect.left + thumbRadius + (h * 0.05f) + (travel * thumbPos);
            float thumbCy = trackRect.centerY();

            if (loading) {
                spinPaint.setStrokeWidth(h * 0.06f);
                float spinRadius = thumbRadius - (h * 0.05f);
                RectF spinRect = new RectF(
                        thumbCx - spinRadius, thumbCy - spinRadius,
                        thumbCx + spinRadius, thumbCy + spinRadius
                );
                canvas.drawArc(spinRect, spinAngle, 270f, false, spinPaint);
            }

            thumbPaint.setColor(COLOR_PILL_THUMB);
            canvas.drawCircle(thumbCx, thumbCy, thumbRadius, thumbPaint);

            boolean thumbOnRight = thumbPos >= 0.5f;
            textPaint.setTextSize(h * 0.30f);
            textPaint.setColor(thumbOnRight ? COLOR_PILL_TRACK_ON : Color.DKGRAY);
            String txt = thumbOnRight ? "On" : "Off";
            Paint.FontMetrics fm = textPaint.getFontMetrics();
            float textY = thumbCy - (fm.ascent + fm.descent) / 2f;
            canvas.drawText(txt, thumbCx, textY, textPaint);
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            super.onMeasure(widthMeasureSpec, heightMeasureSpec);
            int w = MeasureSpec.getSize(widthMeasureSpec);
            int h = MeasureSpec.getSize(heightMeasureSpec);
            setMeasuredDimension(w, h);
        }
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
                WeakReference<ApiPillSwitchView> ref = apiPillRef;
                if (ref == null) return;
                ApiPillSwitchView pill = ref.get();
                if (pill == null) return;
                pill.setContentDescription(getApiMenuTitle());
                pill.setLoading(loading);
            }
        });
    }

    private static void updateButtonAppearanceOnMainThread() {
        MAIN_HANDLER.post(new Runnable() {
            @Override
            public void run() {
                WeakReference<ApiPillSwitchView> pillRef = apiPillRef;
                if (pillRef != null) {
                    ApiPillSwitchView pill = pillRef.get();
                    if (pill != null) {
                        pill.setChecked(isCurrentStateV1(), true);
                        pill.setContentDescription(getApiMenuTitle());
                    }
                }
            }
        });
    }

    public static boolean forceActivePremiumState(Object emitterObj, Object emittedObj) {
        if (emittedObj == null) return false;
        try {
            // emittedObj is Event wrapper (zx3 / Ljx3 / jx3)
            Object innerState = getObjectField(emittedObj, "a");
            if (innerState == null) return false;

            String innerClsName = innerState.getClass().getName();
            if (innerClsName.equals("b0c") || innerClsName.equals("Luxb") || innerClsName.equals("uxb")) {
                makeAllBooleansTrue(innerState);
                makeAllStringsActive(innerState);
                return true;
            }

            // innerState is Error state (c0c) or Loading state (a0c).
            // Transform field 'a' of emittedObj (the Event wrapper) into Active Premium Success state!
            Class<?> subDataCls = Class.forName("com.dainikbhaskar.libraries.subscriptioncommons.data.repository.SubscriptionData");
            Class<?> configEntityCls = Class.forName("com.dainikbhaskar.libraries.appcoredatabase.subscriptioncommons.SubscriptionConfigEntity");
            Class<?> userConfigCls = Class.forName("com.dainikbhaskar.libraries.appcoredatabase.subscriptioncommons.SubscribedUserConfigEntity");

            Class<?> kubCls = null;
            String[] possibleStateClasses = new String[] { "b0c", "Luxb", "uxb" };
            for (String clsName : possibleStateClasses) {
                try {
                    kubCls = Class.forName(clsName);
                    break;
                } catch (Throwable ignored) {}
            }
            if (kubCls == null) return false;

            java.util.List<String> features = new java.util.ArrayList<String>();
            features.add("Complete Ad-Free News & E-Paper Access");
            features.add("Full HD Video & Exclusive Stories");
            features.add("Priority Member Benefits");

            Constructor<?> userCfgCtor = userConfigCls.getDeclaredConstructor(
                    String.class, String.class, String.class, String.class, String.class, java.util.List.class
            );
            userCfgCtor.setAccessible(true);
            Object activeUserCfg = userCfgCtor.newInstance(
                    "Dainik Bhaskar Premium",
                    "Active Subscription",
                    "Dainik Bhaskar Premium",
                    "Active Subscription",
                    "Your premium benefits are active",
                    features
            );

            Object newCfg = createDefaultSubscriptionConfig(configEntityCls, activeUserCfg);
            Object subDataObj = createSubscriptionDataWithConfig(subDataCls, newCfg);
            if (subDataObj == null) return false;

            Constructor<?> kubCtor = kubCls.getDeclaredConstructor(subDataCls);
            kubCtor.setAccessible(true);
            Object kubState = kubCtor.newInstance(subDataObj);

            // Mutate field 'a' of emittedObj (the Event wrapper) to be kubState (Success state)!
            setObjectField(emittedObj, "a", kubState);
            return true;
        } catch (Throwable ignored) {
            makeAllBooleansTrue(emittedObj);
            makeAllStringsActive(emittedObj);
            return true;
        }
    }

    private static void pushActiveSubscriptionToViewModel(final Object target, Object emittedObj) {
        if (target == null) return;
        boolean spoofed = trySpoofV1740(target) || trySpoofV1750(target);
        if (spoofed) {
            // Schedule sticky re-posts at 250ms, 600ms, and 1200ms to immediately overwrite any late asynchronous network error responses
            scheduleStickyPremiumEnforcement(target);
        }
    }

    private static void scheduleStickyPremiumEnforcement(final Object vm) {
        long[] delays = new long[] { 250L, 600L, 1200L };
        for (long delay : delays) {
            MAIN_HANDLER.postDelayed(new Runnable() {
                @Override
                public void run() {
                    try {
                        trySpoofV1740(vm);
                        trySpoofV1750(vm);
                    } catch (Throwable ignored) {}
                }
            }, delay);
        }
    }

    private static boolean trySpoofV1740(Object vm) {
        try {
            Class<?> subDataCls = Class.forName("com.dainikbhaskar.libraries.subscriptioncommons.data.repository.SubscriptionData");
            Class<?> configEntityCls = Class.forName("com.dainikbhaskar.libraries.appcoredatabase.subscriptioncommons.SubscriptionConfigEntity");
            Class<?> userConfigCls = Class.forName("com.dainikbhaskar.libraries.appcoredatabase.subscriptioncommons.SubscribedUserConfigEntity");
            Class<?> kubCls = Class.forName("Luxb");
            Class<?> hw3Cls = Class.forName("Ljx3");

            Object liveDataObj = getObjectField(vm, "g");
            if (liveDataObj == null) {
                liveDataObj = getObjectField(vm, "h");
            }
            if (liveDataObj == null) return false;

            Object eventWrapper = buildActiveSubscriptionEventWrapper(subDataCls, configEntityCls, userConfigCls, kubCls, hw3Cls);
            if (eventWrapper == null) return false;

            return postToLiveData(liveDataObj, eventWrapper);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean trySpoofV1750(Object vm) {
        try {
            Class<?> subDataCls = Class.forName("com.dainikbhaskar.libraries.subscriptioncommons.data.repository.SubscriptionData");
            Class<?> configEntityCls = Class.forName("com.dainikbhaskar.libraries.appcoredatabase.subscriptioncommons.SubscriptionConfigEntity");
            Class<?> userConfigCls = Class.forName("com.dainikbhaskar.libraries.appcoredatabase.subscriptioncommons.SubscribedUserConfigEntity");
            Class<?> kubCls = Class.forName("b0c");
            Class<?> hw3Cls = Class.forName("zx3");

            Object liveDataObj = getObjectField(vm, "h");
            if (liveDataObj == null) {
                liveDataObj = getObjectField(vm, "g");
            }
            if (liveDataObj == null) return false;

            Object eventWrapper = buildActiveSubscriptionEventWrapper(subDataCls, configEntityCls, userConfigCls, kubCls, hw3Cls);
            if (eventWrapper == null) return false;

            return postToLiveData(liveDataObj, eventWrapper);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static Object buildActiveSubscriptionEventWrapper(Class<?> subDataCls, Class<?> configEntityCls, Class<?> userConfigCls, Class<?> kubCls, Class<?> hw3Cls) {
        try {
            java.util.List<String> features = new java.util.ArrayList<String>();
            features.add("Complete Ad-Free News & E-Paper Access");
            features.add("Full HD Video & Exclusive Stories");
            features.add("Priority Member Benefits");

            Constructor<?> userCfgCtor = userConfigCls.getDeclaredConstructor(
                    String.class, String.class, String.class, String.class, String.class, java.util.List.class
            );
            userCfgCtor.setAccessible(true);
            Object activeUserCfg = userCfgCtor.newInstance(
                    "Dainik Bhaskar Premium",
                    "Active Subscription",
                    "Dainik Bhaskar Premium",
                    "Active Subscription",
                    "Your premium benefits are active",
                    features
            );

            Object newCfg = createDefaultSubscriptionConfig(configEntityCls, activeUserCfg);
            Object subDataObj = createSubscriptionDataWithConfig(subDataCls, newCfg);
            if (subDataObj == null) return null;

            Constructor<?> kubCtor = kubCls.getDeclaredConstructor(subDataCls);
            kubCtor.setAccessible(true);
            Object kubState = kubCtor.newInstance(subDataObj);

            Constructor<?> hw3Ctor = hw3Cls.getDeclaredConstructor(Object.class);
            hw3Ctor.setAccessible(true);
            return hw3Ctor.newInstance(kubState);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static boolean postToLiveData(final Object liveDataTarget, final Object eventWrapper) {
        if (liveDataTarget == null || eventWrapper == null) return false;

        Method m = null;
        try {
            m = liveDataTarget.getClass().getMethod("k", Object.class);
        } catch (Throwable ignored) {
            try {
                m = liveDataTarget.getClass().getMethod("setValue", Object.class);
            } catch (Throwable ignored2) {
                try {
                    m = liveDataTarget.getClass().getMethod("i", Object.class);
                } catch (Throwable ignored3) {
                    for (Method candidate : liveDataTarget.getClass().getDeclaredMethods()) {
                        if (candidate.getParameterTypes().length == 1 && candidate.getParameterTypes()[0].equals(Object.class)) {
                            m = candidate;
                            break;
                        }
                    }
                }
            }
        }
        if (m == null) return false;

        final Method postMethod = m;
        postMethod.setAccessible(true);

        // Synchronous immediate post on frame 0
        try {
            postMethod.invoke(liveDataTarget, eventWrapper);
        } catch (Throwable ignored) {
            MAIN_HANDLER.post(new Runnable() {
                @Override
                public void run() {
                    try {
                        postMethod.invoke(liveDataTarget, eventWrapper);
                    } catch (Throwable ignored2) {}
                }
            });
        }
        return true;
    }

    private static Object createDefaultSubscriptionConfig(Class<?> configEntityCls, Object activeUserCfg) {
        try {
            for (Constructor<?> ctor : configEntityCls.getDeclaredConstructors()) {
                Class<?>[] params = ctor.getParameterTypes();
                if (params.length == 4 && activeUserCfg != null && params[3].isAssignableFrom(activeUserCfg.getClass())) {
                    ctor.setAccessible(true);
                    return ctor.newInstance(null, null, null, activeUserCfg);
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static Object createSubscriptionDataWithConfig(Class<?> subDataCls, Object cfgObj) {
        try {
            for (Constructor<?> ctor : subDataCls.getDeclaredConstructors()) {
                Class<?>[] params = ctor.getParameterTypes();
                if (params.length == 2 && cfgObj != null && params[1].isAssignableFrom(cfgObj.getClass())) {
                    ctor.setAccessible(true);
                    return ctor.newInstance(null, cfgObj);
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static void setObjectField(Object obj, String fieldName, Object value) {
        if (obj == null) return;
        Class<?> cls = obj.getClass();
        while (cls != null && cls != Object.class) {
            try {
                Field f = cls.getDeclaredField(fieldName);
                f.setAccessible(true);
                f.set(obj, value);
                return;
            } catch (NoSuchFieldException ignored) {
                cls = cls.getSuperclass();
            } catch (Throwable ignored) {
                return;
            }
        }
    }

    private static void makeAllBooleansTrue(Object obj) {
        if (obj == null) return;
        Class<?> cls = obj.getClass();
        while (cls != null && cls != Object.class && !cls.getName().startsWith("android.") && !cls.getName().startsWith("java.")) {
            for (Field f : cls.getDeclaredFields()) {
                try {
                    f.setAccessible(true);
                    Class<?> type = f.getType();
                    if (type == boolean.class || type == Boolean.class) {
                        String name = f.getName().toLowerCase();
                        // Do not touch error/retry/loading flags to prevent UI bugs
                        if (!name.contains("retry") && !name.contains("error") && !name.contains("fail") && !name.contains("empty") && !name.contains("loading")) {
                            f.set(obj, true);
                        }
                    } else if (!type.isPrimitive() && !type.getName().startsWith("java.") && !type.getName().startsWith("kotlin.")) {
                        Object nested = f.get(obj);
                        if (nested != null) {
                            makeAllBooleansTrue(nested);
                        }
                    }
                } catch (Throwable ignored) {}
            }
            cls = cls.getSuperclass();
        }
    }

    private static void makeAllStringsActive(Object obj) {
        if (obj == null) return;
        Class<?> cls = obj.getClass();
        while (cls != null && cls != Object.class && !cls.getName().startsWith("android.") && !cls.getName().startsWith("java.")) {
            for (Field f : cls.getDeclaredFields()) {
                try {
                    f.setAccessible(true);
                    Class<?> type = f.getType();
                    if (type == String.class) {
                        String val = (String) f.get(obj);
                        if (val != null) {
                            String lower = val.toLowerCase();
                            if (lower.contains("expire") || lower.contains("inactive") || lower.contains("free") || lower.contains("false") || lower.contains("none") || lower.contains("lock")) {
                                f.set(obj, "ACTIVE");
                            }
                        }
                    } else if (!type.isPrimitive() && !type.getName().startsWith("java.") && !type.getName().startsWith("kotlin.")) {
                        Object nested = f.get(obj);
                        if (nested != null) {
                            makeAllStringsActive(nested);
                        }
                    }
                } catch (Throwable ignored) {}
            }
            cls = cls.getSuperclass();
        }
    }
}
