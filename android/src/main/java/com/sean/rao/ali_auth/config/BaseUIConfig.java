package com.sean.rao.ali_auth.config;

import android.content.pm.ActivityInfo;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.Surface;
import android.view.View;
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
            // 创建一个最大宽度和适量高度的布局
            LinearLayout.LayoutParams LayoutParams = new LinearLayout.LayoutParams(
                    customThirdView.getFloatValue("width") > 0 ? AppUtils.dp2px(mContext, customThirdView.getFloatValue("width")) : LinearLayout.LayoutParams.MATCH_PARENT,
                    customThirdView.getFloatValue("height") > 0 ? AppUtils.dp2px(mContext, customThirdView.getFloatValue("height")) : LinearLayout.LayoutParams.WRAP_CONTENT
            );

            // 居中边距
            LayoutParams.setMargins(
                    AppUtils.dp2px(mContext, customThirdView.getFloatValue("left") > 0 ? customThirdView.getFloatValue("left") : 10),
                    AppUtils.dp2px(mContext, customThirdView.getFloatValue("top") > 0 ? customThirdView.getFloatValue("top") : marginTop),
                    AppUtils.dp2px(mContext, customThirdView.getFloatValue("right") > 0 ? customThirdView.getFloatValue("right") : 10),
                    AppUtils.dp2px(mContext, customThirdView.getFloatValue("bottom") > 0 ? customThirdView.getFloatValue("bottom") : 10)
            );
            linearLayout.setLayoutParams(LayoutParams);
            linearLayout.setOrientation(LinearLayout.HORIZONTAL);
            if (customThirdView.getFloatValue("left") > 0) {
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
