package com.sean.rao.ali_auth.login;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;
import android.util.Log;

import androidx.annotation.IntRange;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.mobile.auth.gatewayauth.AuthUIConfig;
import com.mobile.auth.gatewayauth.PhoneNumberAuthHelper;
import com.mobile.auth.gatewayauth.PreLoginResultListener;
import com.mobile.auth.gatewayauth.ResultCode;
import com.mobile.auth.gatewayauth.TokenResultListener;
import com.mobile.auth.gatewayauth.model.TokenRet;
import com.sean.rao.ali_auth.common.LoginParams;
import com.sean.rao.ali_auth.config.BaseUIConfig;
import com.sean.rao.ali_auth.utils.AppUtils;
import com.sean.rao.ali_auth.utils.UtilTool;

import java.util.Map;

import io.flutter.plugin.common.EventChannel;

/**
 * 进app直接登录的场景
 */
public class OneKeyLoginPublic extends LoginParams {
    private static final String TAG = OneKeyLoginPublic.class.getSimpleName();

    public OneKeyLoginPublic(Activity activity, EventChannel.EventSink _eventSink, Object arguments){
        mActivity = activity;
        mContext = activity.getBaseContext();
        eventSink = _eventSink;
        jsonObject = formatParmas(arguments);
        config = getFormatConfig(jsonObject);

        // 初始化SDK
        sdkInit();
        mUIConfig = BaseUIConfig.init(jsonObject.getIntValue("pageType"));
        if (jsonObject.getBooleanValue("isDelay")) {
        } else {
            // 非延时的情况下需要判断是否给予登录
            mAuthHelper.quitLoginPage();
            oneKeyLogin();
        }
    }

    /**
     * 重复初始化时刷新UI
     */
    public void refreshUiConfig(Object arguments) {
        jsonObject = formatParmas(arguments);
        config = getFormatConfig(jsonObject);
        mUIConfig = BaseUIConfig.init(jsonObject.getIntValue("pageType"));
    }

    /**
     * 初始化SDK
     */
    private void sdkInit() {
        mTokenResultListener=new TokenResultListener() {
            @Override
            public void onTokenSuccess(String s) {
                sdkAvailable = true;
                try {
                    Log.i(TAG, "checkEnvAvailable：" + s);
                    TokenRet tokenRet = TokenRet.fromJson(s);
                    if (ResultCode.CODE_ERROR_ENV_CHECK_SUCCESS.equals(tokenRet.getCode())) {
                        /// 延时登录的情况下加速拉起一键登录页面
                        if (jsonObject.getBooleanValue("isDelay")) {
                            accelerateLoginPage(5000);
                        }
                    }

                    if (ResultCode.CODE_SUCCESS.equals(tokenRet.getCode())) {
                        Log.i("TAG", "获取token成功：" + s);
                        mAuthHelper.setAuthListener(null);
                    }
                    showResult(tokenRet.getCode(), null, tokenRet.getToken());
                } catch (Exception e) {
                    e.fillInStackTrace();
                }
            }

            @Override
            public void onTokenFailed(String s) {
                mAuthHelper.hideLoginLoading();
                Log.e(TAG, "获取token失败：" + s);
                try {
                    TokenRet tokenRet = TokenRet.fromJson(s);
                    // Switching methods or cancelling is not an environment failure.
                    if (!ResultCode.CODE_ERROR_USER_CANCEL.equals(tokenRet.getCode())
                            && !ResultCode.CODE_ERROR_USER_SWITCH.equals(tokenRet.getCode())) {
                        sdkAvailable = false;
                    }
                    showResult(tokenRet.getCode(), tokenRet.getMsg(),null);
                } catch (Exception e) {
                    sdkAvailable = false;
                    e.fillInStackTrace();
                }
                mAuthHelper.setAuthListener(null);
            }
        };
        mAuthHelper=PhoneNumberAuthHelper.getInstance(mContext, mTokenResultListener);
        mAuthHelper.getReporter().setLoggerEnable(jsonObject.getBooleanValue("isDebug"));
        mAuthHelper.setAuthSDKInfo(jsonObject.getString("androidSk"));

        // 授权页是否跟随系统深色模式
        mAuthHelper.setAuthPageUseDayLight(jsonObject.getBooleanValue("authPageUseDayLight", false));
        // 横屏水滴屏全屏适配
        mAuthHelper.keepAuthPageLandscapeFullSreen(jsonObject.getBooleanValue("autoQuitPage", false));
        // 用户控制返回键及左上角返回按钮效果, 是否自动退出授权页面，false时由用户自己控制
        if (!jsonObject.getBooleanValue("autoQuitPage", false)) {
            mAuthHelper.userControlAuthPageCancel();
        }
        // SDK内置所有界面隐藏底部导航栏
        if (jsonObject.getBooleanValue("keepAllPageHideNavigationBar", false)) {
            mAuthHelper.keepAllPageHideNavigationBar();
        }
        // 授权页物理返回键禁用
        mAuthHelper.closeAuthPageReturnBack(jsonObject.getBooleanValue("closeAuthPageReturnBack", false));
        /// 延时的情况下进行预取号，加快拉取授权页面

        if (jsonObject.getBooleanValue("isDelay")) {
            mAuthHelper.checkEnvAvailable(PhoneNumberAuthHelper.SERVICE_TYPE_LOGIN);
        }
    }

    /**
     * 延时登录操作。授权页关掉后可以再次拉起，每次先重新预取号。
     * 预取号失败仍继续 getLoginToken，不影响拉起授权页。
     * @param timeout
     */
    public void startLogin(int timeout){
        if (sdkAvailable) {
            mAuthHelper.quitLoginPage();
            mAuthHelper.accelerateLoginPage(timeout, new PreLoginResultListener() {
                @Override
                public void onTokenSuccess(String s) {
                    Log.i(TAG, "预取号成功: " + s);
                    showResult("600016", null, s);
                    getLoginToken(timeout);
                }
                @Override
                public void onTokenFailed(String s, String s1) {
                    Log.e(TAG, "预取号失败：" + s + ", " + s1);
                    JSONObject jsonDataObj = new JSONObject();
                    jsonDataObj.put("name", s);
                    jsonDataObj.put("name1", s1);
                    showResult("600012", null, jsonDataObj);
                    getLoginToken(timeout);
                }
            });
        } else {
            //如果环境检查失败 使用其他登录方式
        }
    }

    /**
     * 返回默认上网卡运营商
     * @param
     * @return CMCC(移动)、CUCC(联通)、CTCC(电信)
     */
    public String getCurrentCarrierName(){
        return mAuthHelper.getCurrentCarrierName();
    }

    /**
     * 进入app就需要登录的场景使用
     */
    private void oneKeyLogin() {
        mUIConfig.configAuthPage();
        mAuthHelper.getLoginToken(mActivity, 5000);
    }

    /**
     * 在不是一进app就需要登录的场景 建议调用此接口 加速拉起一键登录页面
     * 等到用户点击登录的时候 授权页可以秒拉
     * 预取号的成功与否不影响一键登录功能，所以不需要等待预取号的返回。
     * @param timeout
     */
    private void accelerateLoginPage(int timeout) {
        mAuthHelper.accelerateLoginPage(timeout, new PreLoginResultListener() {
            @Override
            public void onTokenSuccess(String s) {
                Log.e(TAG, "预取号成功: " + s);
                showResult("600016", null, s);
            }
            @Override
            public void onTokenFailed(String s, String s1) {
                Log.e(TAG, "预取号失败：" + ", " + s1);
                JSONObject jsonDataObj = new JSONObject();
                jsonDataObj.put("name", s);
                jsonDataObj.put("name1", s1);
                showResult("600012", null, jsonDataObj);
            }
        });
    }

    /**
     * 拉起授权页
     * @param timeout 超时时间
     */
    public void getLoginToken(int timeout) {
        mUIConfig.configAuthPage();
        mTokenResultListener = new TokenResultListener() {
            @Override
            public void onTokenSuccess(String s) {
                TokenRet tokenRet = TokenRet.fromJson(s);
                try {
                    if (ResultCode.CODE_START_AUTHPAGE_SUCCESS.equals(tokenRet.getCode())) {
                        Log.i(TAG, "唤起授权页成功：" + s);
                    }
                    showResult(tokenRet.getCode(), tokenRet.getMsg(),tokenRet.getToken());
                    if (ResultCode.CODE_SUCCESS.equals(tokenRet.getCode())) {
                        Log.i(TAG, "获取token成功：" + s);
                        mAuthHelper.setAuthListener(null);
                    }
                } catch (Exception e) {
                    e.fillInStackTrace();
                }
            }

            @Override
            public void onTokenFailed(String s) {
                Log.e(TAG, "获取token失败：" + s);
                //如果环境检查失败 使用其他登录方式
                try {
                    TokenRet tokenRet = TokenRet.fromJson(s);
                    showResult(tokenRet.getCode(), tokenRet.getMsg(),null);
                } catch (Exception e) {
                    e.fillInStackTrace();
                }
                // 失败时也不关闭
                mAuthHelper.setAuthListener(null);
            }
        };
        mAuthHelper.setAuthListener(mTokenResultListener);
        mAuthHelper.getLoginToken(mActivity, timeout);
    }


    /**
     * SDK环境检查函数，检查终端是否⽀持号码认证，通过TokenResultListener返回code
     * type 1：本机号码校验 2: ⼀键登录
     * 600024 终端⽀持认证
     * 600013 系统维护，功能不可⽤
     */
    public void checkEnvAvailable(@IntRange(from = 1, to = 2) int type){
        // 环境检查失败时 sdkInit 会把监听置空。重新检查前再挂上，否则结果回不到 Flutter。
        mAuthHelper.setAuthListener(mTokenResultListener);
        mAuthHelper.checkEnvAvailable(type);
    }


    /**
     * 获取授权页协议勾选框选中状态
     */
    public boolean queryCheckBoxIsChecked(){
        return mAuthHelper.queryCheckBoxIsChecked();
    }


    /**
     * 设置授权页协议勾选框选中状态
     *
     * @param paramBoolean勾选框选中状态
     */
    public boolean setCheckBoxIsChecked(){
        mAuthHelper.setProtocolChecked(true);
        return true;
    }

    /**
     * 退出授权页面
     */
    public void quitPage(){
        mAuthHelper.quitLoginPage();
    }

    /**
     * 结束授权页loading dialog
     */
    public void hideLoading(){
        mAuthHelper.hideLoginLoading();
    }

    /**
     * 处理参数，对参数进行处理包含color、Path
     * @param parmas
     * @return
     */
    private JSONObject formatParmas(Object parmas){
        JSONObject formatData = JSONObject.parseObject(JSONObject.toJSONString(parmas));
        for (Map.Entry<String, Object> entry : formatData.entrySet()) {
            // System.out.println(entry.getKey() + "----" + entry.getValue());
            // 判断是否使眼色代码
            if (entry.getKey().toLowerCase().contains("color") && String.valueOf(entry.getValue()).contains("#")) {
                System.out.println(entry.getKey() + "----" + entry.getValue());
                formatData.put(entry.getKey(), Color.parseColor(formatData.getString(entry.getKey())));
            }
            // 判断是否时路径字段
            // 排除按钮状态的背景logBtnBackgroundPath
            else if (
                    !entry.getKey().contains("logBtnBackgroundPath") &&
                    entry.getKey().toLowerCase().contains("path") &&
                    !formatData.getString(entry.getKey()).isEmpty() &&
                    !formatData.getString(entry.getKey()).contains("http")
            ) {
                formatData.put(entry.getKey(), UtilTool.flutterToPath(formatData.getString(entry.getKey())));
            } else {
                System.out.println(entry.getKey() + "--------------" + entry.getValue());
                formatData.put(entry.getKey(), entry.getValue());
            }
        }

        return formatData;
    }


    /**
     * 对配置参数进行格式化并且转换
     * @param jsonObject
     * @return
     */
    private AuthUIConfig.Builder getFormatConfig(JSONObject jsonObject){
        AuthUIConfig.Builder config = JSON.parseObject(JSONObject.toJSONString(jsonObject), AuthUIConfig.Builder.class);

        if (jsonObject.get("navTextWeight") instanceof Number) {
            int typefaceWeight = ((Number) jsonObject.get("navTextWeight")).intValue();
            switch (typefaceWeight) {
                case 100:
                case 200:
                case 300:
                case 400:
                case 500:
                case 600:
                case 700:
                case 800:
                case 900:
                    break;
                default:
                    typefaceWeight = 400;
                    break;
            }
            if (Build.VERSION.SDK_INT >= 28) {
                config.setNavTypeface(Typeface.create(Typeface.DEFAULT, typefaceWeight, false));
            } else if (typefaceWeight == 600 || typefaceWeight == 700
                    || typefaceWeight == 800 || typefaceWeight == 900) {
                config.setNavTypeface(Typeface.DEFAULT_BOLD);
            } else {
                config.setNavTypeface(Typeface.DEFAULT);
            }
        }

        if (jsonObject.get("numberTextWeight") instanceof Number) {
            int typefaceWeight = ((Number) jsonObject.get("numberTextWeight")).intValue();
            switch (typefaceWeight) {
                case 100:
                case 200:
                case 300:
                case 400:
                case 500:
                case 600:
                case 700:
                case 800:
                case 900:
                    break;
                default:
                    typefaceWeight = 400;
                    break;
            }
            if (Build.VERSION.SDK_INT >= 28) {
                config.setNumberTypeface(Typeface.create(Typeface.DEFAULT, typefaceWeight, false));
            } else if (typefaceWeight >= 600) {
                config.setNumberTypeface(Typeface.DEFAULT_BOLD);
            } else {
                config.setNumberTypeface(Typeface.DEFAULT);
            }
        }
        if (jsonObject.get("numberTextSpace") instanceof Number) {
            config.setNumberTextSpace(((Number) jsonObject.get("numberTextSpace")).floatValue());
        }

        // Dart maps deprecated logBtnTextBold=true to 600 and defaults missing weight to 400.
        // Keep the same mapping here in case an older JSON payload still has only logBtnTextBold.
        if (jsonObject.get("logBtnTextWeight") instanceof Number
                && AppUtils.isExactDesignTextWeight(((Number) jsonObject.get("logBtnTextWeight")).intValue())) {
            config.setLogBtnTypeface(AppUtils.typefaceForDesignWeight(
                    ((Number) jsonObject.get("logBtnTextWeight")).intValue()));
        } else if (jsonObject.getBooleanValue("logBtnTextBold")) {
            config.setLogBtnTypeface(AppUtils.typefaceForDesignWeight(600));
        } else {
            config.setLogBtnTypeface(AppUtils.typefaceForDesignWeight(400));
        }

        if (jsonObject.get("switchAccTextWeight") instanceof Number) {
            config.setSwitchTypeface(AppUtils.typefaceForDesignWeight(
                    ((Number) jsonObject.get("switchAccTextWeight")).intValue()));
        }

        // 设置按钮的背景
        // 20230518 修正错误 setLoadingBackgroundPath -> setLogBtnBackgroundPath
        String logBtnBackgroundPath = jsonObject.getString("logBtnBackgroundPath");
        if (logBtnBackgroundPath != null && logBtnBackgroundPath.contains(",")) {
            config.setLogBtnBackgroundDrawable(UtilTool.getStateListDrawable(mContext, logBtnBackgroundPath));
        } else if (logBtnBackgroundPath != null && !logBtnBackgroundPath.isEmpty()) {
            config.setLogBtnBackgroundPath(UtilTool.flutterToPath(logBtnBackgroundPath));
        } else if (jsonObject.get("logBtnBackgroundColor") instanceof Number) {
            android.graphics.drawable.GradientDrawable background = new android.graphics.drawable.GradientDrawable();
            background.setColor(((Number) jsonObject.get("logBtnBackgroundColor")).intValue());
            background.setCornerRadius(AppUtils.dp2px(mContext, jsonObject.getIntValue("logBtnCornerRadius")));
            config.setLogBtnBackgroundDrawable(background);
        }
        /**
         *  authPageActIn = var1;
         *  activityOut = var2;
         */
        if(UtilTool.dataStatus(jsonObject, "authPageActIn") && UtilTool.dataStatus(jsonObject, "activityOut")){
            config.setAuthPageActIn(jsonObject.getString("authPageActIn"), jsonObject.getString("activityOut"));
        }
        /**
         *  authPageActOut = var1;
         *  activityIn = var2;
         */
        if(UtilTool.dataStatus(jsonObject, "authPageActOut") && UtilTool.dataStatus(jsonObject, "activityIn")){
            config.setAuthPageActOut(jsonObject.getString("authPageActOut"), jsonObject.getString("activityIn"));
        }
        /**
         *  protocolOneName = var1;
         *  protocolOneURL = var2;
         */
        if(UtilTool.dataStatus(jsonObject, "protocolOneName") && UtilTool.dataStatus(jsonObject, "protocolOneURL")){
            config.setAppPrivacyOne(jsonObject.getString("protocolOneName"), jsonObject.getString("protocolOneURL"));
        }
        /**
         *  protocolTwoName = var1;
         *  protocolTwoURL = var2;
         */
        if(UtilTool.dataStatus(jsonObject, "protocolTwoName") && UtilTool.dataStatus(jsonObject, "protocolTwoURL")){
            config.setAppPrivacyTwo(jsonObject.getString("protocolTwoName"), jsonObject.getString("protocolTwoURL"));
        }
        /**
         *  protocolThreeName = var1;
         *  protocolThreeURL = var2;
         */
        if(UtilTool.dataStatus(jsonObject, "protocolThreeName") && UtilTool.dataStatus(jsonObject, "protocolThreeURL")){
            config.setAppPrivacyThree(jsonObject.getString("protocolThreeName"), jsonObject.getString("protocolThreeURL"));
        }
        /**
         *  protocolColor = var1;
         *  protocolOneColor = var2;
         *  protocolTwoColor = var2;
         *  protocolThreeColor = var2;
         */
        if(UtilTool.dataStatus(jsonObject, "protocolColor") && UtilTool.dataStatus(jsonObject, "protocolCustomColor")){
            config.setAppPrivacyColor(jsonObject.getIntValue("protocolColor"), jsonObject.getIntValue("protocolCustomColor"));
        }
        // 弹窗蒙层透明度。官方接口是 setDialogAlpha，最终走 Window.setDimAmount。
        // 优先用 dialogAlpha；没传时用 alertBlurViewAlpha，兼容 iOS 字段名。
        // Fastjson 也会映射 dialogAlpha，这里再显式处理一次，避免 null 把官方默认 -1 冲掉。
        if (jsonObject.get("dialogAlpha") instanceof Number) {
            config.setDialogAlpha(((Number) jsonObject.get("dialogAlpha")).floatValue());
        } else if (jsonObject.get("alertBlurViewAlpha") instanceof Number) {
            config.setDialogAlpha(((Number) jsonObject.get("alertBlurViewAlpha")).floatValue());
        }
        // alertBlurViewColor、alertContentViewAlpha：
        // 官方 Android AuthUIConfig 没有蒙层颜色和弹窗内容透明度接口
        //（setDimAmount 固定为黑色，弹窗卡片也没有 setAlpha 配置），
        // 这两个字段在 Android 上无法透传给 SDK。
        return config;
    }
}
