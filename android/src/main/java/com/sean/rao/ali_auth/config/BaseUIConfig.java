package com.sean.rao.ali_auth.config;

import android.content.pm.ActivityInfo;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;

import androidx.core.graphics.drawable.RoundedBitmapDrawable;
import androidx.core.graphics.drawable.RoundedBitmapDrawableFactory;
import android.os.Build;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.Surface;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.Space;
import android.widget.TextView;


import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.mobile.auth.gatewayauth.AuthRegisterViewConfig;
import com.sean.rao.ali_auth.common.Constant;

import com.sean.rao.ali_auth.common.LoginParams;
import com.sean.rao.ali_auth.utils.AppUtils;
import com.sean.rao.ali_auth.utils.UtilTool;

import java.io.IOException;

import io.flutter.plugin.common.EventChannel;

public abstract class BaseUIConfig extends LoginParams {
    public int mScreenWidthDp;
    public int mScreenHeightDp;

    public static BaseUIConfig init(int type) {
        isChecked = false;
        switch (type) {
            case Constant.FULL_PORT:
                return new FullPortConfig();
            case Constant.FULL_LAND:
                return new FullLandConfig();
            case Constant.DIALOG_PORT:
                return new DialogPortConfig();
            case Constant.DIALOG_LAND:
                return new DialogLandConfig();
            case Constant.DIALOG_BOTTOM:
                return new DialogBottomConfig();
            case Constant.CUSTOM_XML:
                return new CustomXmlConfig();
            default:
                if (jsonObject.getString("pageBackgroundPath") != null && !jsonObject.getString("pageBackgroundPath").isEmpty()) {
                    if (jsonObject.getString("pageBackgroundPath").equals("xml")) {
                        return new CustomXmlConfig();
                    } else if (jsonObject.getString("pageBackgroundPath").equals("view")) {
                        return new CustomViewConfig();
                    } else {
                        return new CustomAssetsConfig();
                    }
                }
                return null;
        }
    }


    /**
     * 删除自定义布局参数，防止内存溢出
     */
    public BaseUIConfig() {
        // 防止内存泄漏
        mAuthHelper.removeAuthRegisterXmlConfig();
        mAuthHelper.removeAuthRegisterViewConfig();
    }

    /**
     * 第三方布局设置
     * @param marginTop
     * @return
     */
    protected View initSwitchView(int marginTop) {
        JSONObject customThirdView = jsonObject.getJSONObject("customThirdView");
        if (customThirdView == null) {
            return null;
        }
        /// 名称列表
        JSONArray customThirdViewName = customThirdView.getJSONArray("viewItemName");
        /// 图片路径列表
        JSONArray customThirdViewItem = customThirdView.getJSONArray("viewItemPath");
        if (customThirdViewName != null && customThirdViewItem != null) {
            LinearLayout linearLayout = new LinearLayout(mContext);
            int viewWidth = customThirdView.getFloatValue("width") > 0
                    ? AppUtils.dp2px(mContext, customThirdView.getFloatValue("width"))
                    : RelativeLayout.LayoutParams.MATCH_PARENT;
            int viewHeight = customThirdView.getFloatValue("height") > 0
                    ? AppUtils.dp2px(mContext, customThirdView.getFloatValue("height"))
                    : RelativeLayout.LayoutParams.WRAP_CONTENT;
            RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(viewWidth, viewHeight);

            int topDp = customThirdView.containsKey("top") ? customThirdView.getIntValue("top") : -1;
            int bottomDp = customThirdView.containsKey("bottom") ? customThirdView.getIntValue("bottom") : -1;
            int leftDp = customThirdView.containsKey("left") ? customThirdView.getIntValue("left") : 10;
            int rightDp = customThirdView.containsKey("right") ? customThirdView.getIntValue("right") : 10;
            // 只传距底时贴底部对齐，不要把 0 改成默认 10，否则会和官方登录按钮错开。
            if (bottomDp > 0 && topDp <= 0) {
                layoutParams.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
                layoutParams.bottomMargin = AppUtils.dp2px(mContext, bottomDp);
            } else {
                int usedTop = topDp >= 0 ? topDp : marginTop;
                layoutParams.topMargin = AppUtils.dp2px(mContext, usedTop);
                if (bottomDp > 0) {
                    layoutParams.bottomMargin = AppUtils.dp2px(mContext, bottomDp);
                }
            }
            layoutParams.leftMargin = AppUtils.dp2px(mContext, Math.max(leftDp, 0));
            layoutParams.rightMargin = AppUtils.dp2px(mContext, Math.max(rightDp, 0));
            if (leftDp > 0) {
                layoutParams.addRule(RelativeLayout.ALIGN_PARENT_LEFT);
            }
            linearLayout.setLayoutParams(layoutParams);
            linearLayout.setOrientation(LinearLayout.HORIZONTAL);
            if (leftDp > 0) {
                linearLayout.setGravity(Gravity.START);
            } else {
                linearLayout.setGravity(Gravity.CENTER_HORIZONTAL);
            }

            for (int i = 0; i < customThirdViewItem.size(); i++) {
                if (customThirdViewItem.get(i) != null && !String.valueOf(customThirdViewItem.get(i)).isEmpty()) {
                    int finalI = i;
                    /// 每个item布局
                    LinearLayout itemLinearLayout = new LinearLayout(mContext);
                    /// 按钮和文字布局
                    itemLinearLayout.setOrientation(LinearLayout.VERTICAL);
                    /// 按钮控件。ImageButton 默认背景是灰色按钮框，点按后焦点高亮也会铺成一块灰框。
                    ImageButton itemButton = new ImageButton(mActivity);
                    itemButton.setPadding(0, 0, 0, 0);
                    itemButton.setBackgroundColor(Color.TRANSPARENT);
                    itemButton.setScaleType(ImageView.ScaleType.FIT_CENTER);
                    itemButton.setStateListAnimator(null);
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                        itemButton.setBackgroundTintList(null);
                    }
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        itemButton.setForeground(null);
                    }
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        itemButton.setDefaultFocusHighlightEnabled(false);
                    }
                    /// 需要转化路径
                    try {
                        itemButton.setImageDrawable(
                                UtilTool.getBitmapToBitmapDrawable(
                                        mContext,
                                        UtilTool.flutterToPath(String.valueOf(customThirdViewItem.get(i)))
                                )
                        );
                    } catch (IOException e) {
                        // eventSink.success(UtilTool.resultFormatData("500000", null, e.getMessage()));
                        showResult("500000", "出现错误", e.getMessage());
                    }
                    ViewGroup.LayoutParams buttonLayoutParams = new ViewGroup.LayoutParams(
                            AppUtils.dp2px(mContext, customThirdView.getFloatValue("itemWidth") > 0 ? customThirdView.getFloatValue("itemWidth") : 60),
                            AppUtils.dp2px(mContext, customThirdView.getFloatValue("itemHeight") > 0 ? customThirdView.getFloatValue("itemHeight") : 60)
                    );
                    itemButton.setLayoutParams(buttonLayoutParams);

                    /// 第三方按钮的点击事件
                    itemButton.setOnClickListener(v -> {
                        // 判断是否隐藏toast
                        showResult("700005", "点击第三方登录按钮", finalI);
                        // eventSink.success(UtilTool.resultFormatData("600019", null, finalI));
//                        if (!jsonObject.getBooleanValue("isHideToast") && !isChecked) {
//                            Toaster.show(jsonObject.getString("toastText"));
//                            return;
//                        }
                        if (jsonObject.getBooleanValue("autoQuitPage")) {
                            mAuthHelper.quitLoginPage();
                        }
                    });
                    itemLinearLayout.addView(itemButton);

                    Object itemName = customThirdViewName.get(i);
                    if (itemName != null && !String.valueOf(itemName).isEmpty()) {
                        // 按钮下文字控件
                        TextView textView = new TextView(mContext);
                        textView.setText(String.valueOf(itemName));
                        // 文字颜色
                        textView.setTextColor(customThirdView.getString("color") != null && !customThirdView.getString("color").isEmpty() ? Color.parseColor(customThirdView.getString("color")) : Color.BLACK);
                        textView.setTextSize(
                                TypedValue.COMPLEX_UNIT_SP,
                                customThirdView.getFloatValue("size") > 0 ? customThirdView.getFloatValue("size") : 14F
                        );
                        textView.setGravity(Gravity.CENTER);
                        itemLinearLayout.addView(textView);
                    }

                    /// 新增按钮间距控件
                    if (i > 0 && i < customThirdViewItem.size()) {
                        Space space = new Space(mContext);
                        space.setLayoutParams(new ViewGroup.LayoutParams(
                                AppUtils.dp2px(mContext, customThirdView.getFloatValue("space") > 0 ? customThirdView.getFloatValue("space") : 10),
                                LinearLayout.LayoutParams.MATCH_PARENT)
                        );
                        linearLayout.addView(space);
                    }
                    /// 将item放入布局中
                    linearLayout.addView(itemLinearLayout);
                }
            }

            return linearLayout;
        } else {
            return null;
        }
    }

    /**
     * Official AuthUIConfig has no switch-button background API.
     * When {@code switchAccBackgroundColor} is set, hide the default text
     * control and register a same-size button. The existing full-port
     * larger hit-area path is preserved when {@code switchCheck} is false.
     *
     * @return true when the official switch was replaced
     */
    protected boolean configSwitchAcc() {
        if (jsonObject.getBooleanValue("switchAccHidden")) {
            return false;
        }
        Object backgroundValue = jsonObject.get("switchAccBackgroundColor");
        boolean hasBackground = backgroundValue instanceof Number;
        int switchHeight = jsonObject.getIntValue("switchAccButtonHeight");
        boolean expandHit = switchHeight > 0 && !jsonObject.getBooleanValue("switchCheck", true);
        if (!hasBackground && !expandHit) {
            return false;
        }

        config.setSwitchAccHidden(true);
        Button alternate = new Button(mActivity);
        alternate.setText(jsonObject.getString("switchAccText") == null
                ? "其他登录方式" : jsonObject.getString("switchAccText"));
        alternate.setTextSize(TypedValue.COMPLEX_UNIT_SP,
                jsonObject.getIntValue("switchAccTextSize", 14));
        // formatParmas has already converted top-level colors to ARGB ints.
        int color = jsonObject.getIntValue("switchAccTextColor", Color.DKGRAY);
        alternate.setTextColor(color);
        int switchWeight = 400;
        if (jsonObject.get("switchAccTextWeight") instanceof Number) {
            switchWeight = ((Number) jsonObject.get("switchAccTextWeight")).intValue();
        }
        alternate.setTypeface(AppUtils.typefaceForDesignWeight(switchWeight));
        alternate.setAllCaps(false);
        alternate.setGravity(Gravity.CENTER);
        alternate.setPadding(0, 0, 0, 0);
        alternate.setStateListAnimator(null);

        int height;
        int topMargin;
        if (expandHit && !hasBackground) {
            height = Math.max(48, switchHeight);
            // Keep the original label center while expanding above and below.
            topMargin = (int) (jsonObject.getIntValue("switchOffsetY")
                    + (19 - height) / 2f);
        } else {
            height = switchHeight > 0 ? switchHeight : 30;
            topMargin = jsonObject.getIntValue("switchOffsetY");
        }

        if (hasBackground) {
            GradientDrawable background = new GradientDrawable();
            background.setColor(((Number) backgroundValue).intValue());
            background.setCornerRadius(AppUtils.dp2px(mContext,
                    jsonObject.getIntValue("switchAccCornerRadius")));
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                alternate.setBackground(new RippleDrawable(
                        ColorStateList.valueOf((color & 0x00ffffff) | 0x20000000),
                        background, null));
            } else {
                alternate.setBackground(background);
            }
        } else {
            GradientDrawable mask = new GradientDrawable();
            mask.setColor(Color.WHITE);
            mask.setCornerRadius(AppUtils.dp2px(mContext, 24));
            alternate.setBackground(new RippleDrawable(
                    ColorStateList.valueOf((color & 0x00ffffff) | 0x20000000), null, mask));
        }

        RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(
                AppUtils.dp2px(mContext, jsonObject.getIntValue("switchAccButtonWidth", 200)),
                AppUtils.dp2px(mContext, height));
        params.addRule(RelativeLayout.CENTER_HORIZONTAL);
        params.topMargin = AppUtils.dp2px(mContext, topMargin);
        alternate.setLayoutParams(params);
        alternate.setOnClickListener(view -> {
            view.setEnabled(false);
            // Notify before dismissal so Flutter can prepare the next
            // frame. Native code owns this close, with no second request.
            showResult("700001", "用户切换其他登录方式", "");
            mAuthHelper.quitLoginPage();
        });
        mAuthHelper.addAuthRegistViewConfig("auth_alternate", new AuthRegisterViewConfig.Builder()
                .setView(alternate)
                .setRootViewId(AuthRegisterViewConfig.RootViewId.ROOT_VIEW_ID_BODY)
                .build());
        return true;
    }



    /**
     * 弹窗卡片背景和圆角。
     * 官方 Android AuthUIConfig 没有 setDialogCornerRadiusArray（那是 iOS 的 alertCornerRadiusArray）。
     * 默认背景是 SDK 的 authsdk_dialog_shape_corner，固定 10dp 圆角。
     * 要改圆角或纯色背景，只能走 setPageBackgroundDrawable。
     * 有 pageBackgroundPath 时仍用图片 + pageBackgroundRadius；
     * 没有图片时，用 backgroundColor 和 dialogCornerRadiusArray（优先，单位 dp）
     * 或 pageBackgroundRadius 生成圆角色块。
     * formatParmas 会把带 # 的 *Color 转成 int，这里两种都要能读。
     */
    protected void initDialogPageBackground() {
        if (jsonObject == null || config == null) return;
        String path = jsonObject.getString("pageBackgroundPath");
        if (path != null && !path.isEmpty()) {
            try {
                RoundedBitmapDrawable pageBackgroundDrawable = RoundedBitmapDrawableFactory.create(
                        mContext.getResources(), UtilTool.getPathToBitmap(mContext, path));
                pageBackgroundDrawable.setCornerRadius(
                        AppUtils.dp2px(mContext, jsonObject.getIntValue("pageBackgroundRadius")));
                config.setPageBackgroundDrawable(pageBackgroundDrawable);
            } catch (IOException e) {
                showResult("500000", "背景处理时出现错误", e.getMessage());
            }
            return;
        }

        JSONArray radiusArray = jsonObject.getJSONArray("dialogCornerRadiusArray");
        boolean hasArray = radiusArray != null && radiusArray.size() >= 4;
        boolean hasUniform = jsonObject.get("pageBackgroundRadius") instanceof Number;
        boolean hasColor = jsonObject.get("backgroundColor") != null;
        if (!hasArray && !hasUniform && !hasColor) {
            return;
        }

        float[] radiiPx = new float[8];
        if (hasArray) {
            // 顺序与文档一致：左上、右上、右下、左下。
            for (int i = 0; i < 4; i++) {
                float px = AppUtils.dp2px(mContext, radiusArray.getFloatValue(i));
                radiiPx[i * 2] = px;
                radiiPx[i * 2 + 1] = px;
            }
        } else {
            float radiusDp = hasUniform ? ((Number) jsonObject.get("pageBackgroundRadius")).floatValue() : 10f;
            float px = AppUtils.dp2px(mContext, radiusDp);
            java.util.Arrays.fill(radiiPx, px);
        }

        int colorInt = Color.WHITE;
        Object colorValue = jsonObject.get("backgroundColor");
        if (colorValue instanceof Number) {
            colorInt = ((Number) colorValue).intValue();
        } else if (colorValue instanceof String && !((String) colorValue).isEmpty()) {
            try {
                colorInt = Color.parseColor((String) colorValue);
            } catch (IllegalArgumentException ignored) {
                colorInt = Color.WHITE;
            }
        }

        // 官方历史上按图片 + RoundedBitmapDrawable 消费页面背景，GradientDrawable 可能不会画到卡片上。
        float radiusPx = radiiPx[0];
        int widthDp = Math.max(jsonObject.getIntValue("dialogWidth", 300), 1);
        int heightDp = Math.max(jsonObject.getIntValue("dialogHeight", 400), 1);
        Bitmap bitmap = Bitmap.createBitmap(
                Math.max(AppUtils.dp2px(mContext, widthDp), 1),
                Math.max(AppUtils.dp2px(mContext, heightDp), 1),
                Bitmap.Config.ARGB_8888);
        bitmap.eraseColor(colorInt);
        RoundedBitmapDrawable drawable = RoundedBitmapDrawableFactory.create(mContext.getResources(), bitmap);
        drawable.setAntiAlias(true);
        drawable.setCornerRadius(radiusPx);
        config.setPageBackgroundDrawable(drawable);
        // 官方弹窗卡片实际用的是 authsdk_dialog_shape_corner（固定 10dp），
        // setPageBackgroundDrawable 不一定会替换那张卡片，授权页起来后再改一次。
        applyDialogCardBackground(colorInt, radiusPx);
    }

    private boolean isLoginAuthActivity(android.app.Activity activity) {
        return activity != null && activity.getClass().getName().contains("LoginAuthActivity");
    }

    private void applyDialogCardBackground(final int colorInt, final float radiusPx) {
        if (mActivity == null) return;
        final android.app.Application app = mActivity.getApplication();
        if (app == null) return;
        app.registerActivityLifecycleCallbacks(new android.app.Application.ActivityLifecycleCallbacks() {
            private boolean applied;
            private boolean listening;
            private boolean unregistered;

            private void tryApply(android.app.Activity activity) {
                if (applied || listening || !isLoginAuthActivity(activity) || activity.getWindow() == null) return;
                listening = true;
                final View root = activity.getWindow().getDecorView();
                if (root == null) return;
                ViewTreeObserver observer = root.getViewTreeObserver();
                observer.addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
                    @Override
                    public void onGlobalLayout() {
                        if (applied) {
                            if (root.getViewTreeObserver().isAlive()) {
                                root.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                            }
                            return;
                        }
                        GradientDrawable card = new GradientDrawable();
                        card.setColor(colorInt);
                        card.setCornerRadius(radiusPx);
                        if (replaceOfficialDialogCard(root, card)) {
                            applied = true;
                            if (root.getViewTreeObserver().isAlive()) {
                                root.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                            }
                        }
                    }
                });
            }

            private void unregister() {
                if (unregistered) return;
                unregistered = true;
                app.unregisterActivityLifecycleCallbacks(this);
            }

            @Override public void onActivityCreated(android.app.Activity activity, android.os.Bundle savedInstanceState) {}
            @Override public void onActivityStarted(android.app.Activity activity) { tryApply(activity); }
            @Override public void onActivityResumed(android.app.Activity activity) { tryApply(activity); }
            @Override public void onActivityPaused(android.app.Activity activity) {}
            @Override public void onActivityStopped(android.app.Activity activity) {}
            @Override public void onActivitySaveInstanceState(android.app.Activity activity, android.os.Bundle outState) {}
            @Override public void onActivityDestroyed(android.app.Activity activity) {
                if (isLoginAuthActivity(activity)) unregister();
            }
        });
    }

    private boolean replaceOfficialDialogCard(View view, GradientDrawable card) {
        float tenPx = AppUtils.dp2px(view.getContext(), 10);
        int minW = AppUtils.dp2px(view.getContext(), 200);
        return replaceOfficialDialogCardWalk(view, card, tenPx, minW);
    }

    private boolean replaceOfficialDialogCardWalk(View view, GradientDrawable card, float tenPx, int minW) {
        android.graphics.drawable.Drawable bg = view.getBackground();
        boolean match = false;
        if (bg instanceof GradientDrawable && view.getWidth() >= minW) {
            try {
                float radius = ((GradientDrawable) bg).getCornerRadius();
                if (Math.abs(radius - tenPx) < 2f) {
                    match = true;
                }
            } catch (Exception ignored) {
            }
        }
        if (match) {
            view.setBackground(card);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                view.setClipToOutline(true);
            }
            return true;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                if (replaceOfficialDialogCardWalk(group.getChildAt(i), card, tenPx, minW)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * iOS 弹窗关闭用的是 alertClose*；Android 原先没有对接，绑定弹框会缺关闭按钮。
     * 把同一组参数画到标题栏上，点击后发 700000 并关闭授权页。
     */
    protected void initAlertCloseView() {
        if (jsonObject == null) return;
        if (jsonObject.getBooleanValue("alertCloseItemIsHidden", false)) return;
        String path = jsonObject.getString("alertCloseImagePath");
        if (path == null || path.isEmpty()) return;
        try {
            ImageButton button = new ImageButton(mActivity);
            button.setPadding(0, 0, 0, 0);
            button.setBackground(null);
            // ImageButton 默认最小 48dp，不关掉的话 20×20 对不齐标题。
            button.setMinimumWidth(0);
            button.setMinimumHeight(0);
            // formatParmas 已经把 *Path 转成 Flutter 资源 lookup key，这里不能再转一次。
            button.setImageDrawable(UtilTool.getBitmapToBitmapDrawable(mContext, path));
            button.setScaleType(ImageView.ScaleType.FIT_CENTER);
            button.setContentDescription("关闭");
            int widthDp = jsonObject.getIntValue("alertCloseImageW", 20);
            int heightDp = jsonObject.getIntValue("alertCloseImageH", 20);
            int xDp = jsonObject.getIntValue("alertCloseImageX", 0);
            int widthPx = AppUtils.dp2px(mContext, widthDp);
            int heightPx = AppUtils.dp2px(mContext, heightDp);
            button.setMaxWidth(widthPx);
            button.setMaxHeight(heightPx);
            RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(widthPx, heightPx);
            params.leftMargin = AppUtils.dp2px(mContext, xDp);
            // Android 标题栏高度是 50dp，官方标题垂直居中；alertTitleOffsetY 只在 iOS 生效。
            // 关闭按钮跟标题栏垂直居中，才能和「绑定手机号」对齐。
            params.addRule(RelativeLayout.CENTER_VERTICAL);
            button.setLayoutParams(params);
            button.setOnClickListener(view -> {
                showResult("700000", "用户取消登录", "");
                mAuthHelper.quitLoginPage();
            });
            mAuthHelper.addAuthRegistViewConfig("alert_close", new AuthRegisterViewConfig.Builder()
                    .setView(button)
                    .setRootViewId(AuthRegisterViewConfig.RootViewId.ROOT_VIEW_ID_TITLE_BAR)
                    .build());
        } catch (IOException error) {
            // 图片缺失时不要让授权页配置失败，只是没有关闭按钮。
        }
    }

    /**
     * Custom title / subtitle / text buttons on the official auth page.
     * Coordinates are in dp. A positive {@code right} or {@code bottom}
     * pins that edge; otherwise {@code left} / {@code top} are used.
     */
    protected void initCustomTextViews() {
        if (jsonObject == null) return;
        Object raw = jsonObject.get("customTextViews");
        if (!(raw instanceof com.alibaba.fastjson2.JSONArray)) return;
        com.alibaba.fastjson2.JSONArray items = (com.alibaba.fastjson2.JSONArray) raw;
        for (int i = 0; i < items.size(); i++) {
            Object entry = items.get(i);
            if (!(entry instanceof JSONObject)) continue;
            JSONObject item = (JSONObject) entry;
            String title = item.getString("text");
            if (title == null || title.isEmpty()) continue;

            android.widget.TextView view;
            String action = item.getString("action");
            boolean clickable = "otherPhone".equals(action);
            if (clickable) {
                android.widget.Button button = new android.widget.Button(mActivity);
                button.setAllCaps(false);
                button.setStateListAnimator(null);
                button.setBackground(null);
                button.setPadding(0, 0, 0, 0);
                button.setOnClickListener(v -> {
                    v.setEnabled(false);
                    showResult("700001", "用户切换其他登录方式", "");
                    mAuthHelper.quitLoginPage();
                });
                view = button;
            } else {
                view = new android.widget.TextView(mContext);
            }
            view.setText(title);
            view.setIncludeFontPadding(false);
            int fontSize = item.getIntValue("fontSize", 14);
            view.setTextSize(TypedValue.COMPLEX_UNIT_DIP, fontSize);
            Object colorValue = item.get("color");
            if (colorValue instanceof Number) {
                view.setTextColor(((Number) colorValue).intValue());
            } else if (colorValue instanceof String && ((String) colorValue).startsWith("#")) {
                view.setTextColor(Color.parseColor((String) colorValue));
            } else {
                view.setTextColor(Color.parseColor("#292929"));
            }
            int weight = item.getIntValue("fontWeight", 400);
            if (Build.VERSION.SDK_INT >= 28) {
                view.setTypeface(Typeface.create(Typeface.DEFAULT, weight, false));
            } else if (weight >= 600) {
                view.setTypeface(Typeface.DEFAULT_BOLD);
            } else {
                view.setTypeface(Typeface.DEFAULT);
            }

            int widthDp = item.getIntValue("width");
            int heightDp = item.getIntValue("height");
            int widthPx = widthDp > 0 ? AppUtils.dp2px(mContext, widthDp) : RelativeLayout.LayoutParams.WRAP_CONTENT;
            int heightPx = heightDp > 0 ? AppUtils.dp2px(mContext, heightDp) : RelativeLayout.LayoutParams.WRAP_CONTENT;
            RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(widthPx, heightPx);
            boolean hasRight = item.get("right") instanceof Number;
            boolean hasBottom = item.get("bottom") instanceof Number;
            if (hasRight) {
                params.addRule(RelativeLayout.ALIGN_PARENT_END);
                params.rightMargin = AppUtils.dp2px(mContext, item.getIntValue("right"));
            } else if (item.get("left") instanceof Number) {
                params.leftMargin = AppUtils.dp2px(mContext, item.getIntValue("left"));
            }
            if (hasBottom) {
                params.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
                params.bottomMargin = AppUtils.dp2px(mContext, item.getIntValue("bottom"));
            } else if (item.get("top") instanceof Number) {
                params.topMargin = AppUtils.dp2px(mContext, item.getIntValue("top"));
            }
            view.setLayoutParams(params);
            view.setGravity(hasRight ? Gravity.END | Gravity.CENTER_VERTICAL : Gravity.START | Gravity.CENTER_VERTICAL);
            mAuthHelper.addAuthRegistViewConfig("custom_text_" + i, new AuthRegisterViewConfig.Builder()
                    .setView(view)
                    .setRootViewId(AuthRegisterViewConfig.RootViewId.ROOT_VIEW_ID_BODY)
                    .build());
        }
    }

    /**
     * 更新屏幕
     * @param authPageScreenOrientation
     */
    protected void updateScreenSize(int authPageScreenOrientation) {
        int screenHeightDp = AppUtils.px2dp(mContext, AppUtils.getPhoneHeightPixels(mContext));
        int screenWidthDp = AppUtils.px2dp(mContext, AppUtils.getPhoneWidthPixels(mContext));
        int rotation = mActivity.getWindowManager().getDefaultDisplay().getRotation();
        if (authPageScreenOrientation == ActivityInfo.SCREEN_ORIENTATION_BEHIND) {
            authPageScreenOrientation = mActivity.getRequestedOrientation();
        }
        if (authPageScreenOrientation == ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                || authPageScreenOrientation == ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                || authPageScreenOrientation == ActivityInfo.SCREEN_ORIENTATION_USER_LANDSCAPE) {
            rotation = Surface.ROTATION_90;
        } else if (authPageScreenOrientation == ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                || authPageScreenOrientation == ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT
                || authPageScreenOrientation == ActivityInfo.SCREEN_ORIENTATION_USER_PORTRAIT) {
            rotation = Surface.ROTATION_180;
        }
        switch (rotation) {
            case Surface.ROTATION_0:
            case Surface.ROTATION_180:
                mScreenWidthDp = screenWidthDp;
                mScreenHeightDp = screenHeightDp;
                break;
            case Surface.ROTATION_90:
            case Surface.ROTATION_270:
                mScreenWidthDp = screenHeightDp;
                mScreenHeightDp = screenWidthDp;
                break;
            default:
                break;
        }
    }

    public abstract void configAuthPage();

    private void configBuild(){}

    /**
     *  在横屏APP弹竖屏一键登录页面或者竖屏APP弹横屏授权页时处理特殊逻辑
     *  Android8.0只能启动SCREEN_ORIENTATION_BEHIND模式的Activity
     */
    public void onResume() {}
}
