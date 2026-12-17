package com.sean.rao.ali_auth.config;

import android.content.pm.ActivityInfo;
import android.os.Build;
import android.view.View;


import com.mobile.auth.gatewayauth.AuthRegisterViewConfig;
import com.sean.rao.ali_auth.common.CustomAuthUIControlClickListener;
import com.sean.rao.ali_auth.utils.AppUtils;


public class DialogPortConfig extends BaseUIConfig {
    /**
     * 应用包名
     */
    private String mPackageName;

    public DialogPortConfig() {
        super();
        mPackageName = AppUtils.getPackageName(mActivity);
    }

    @Override
    public void configAuthPage() {
        int authPageOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT;
        if (Build.VERSION.SDK_INT == 26) {
            authPageOrientation = ActivityInfo.SCREEN_ORIENTATION_BEHIND;
        }
        updateScreenSize(authPageOrientation);

        View thirdView = initSwitchView(420);
        if (thirdView != null) {
            mAuthHelper.addAuthRegistViewConfig("switch_msg", new AuthRegisterViewConfig.Builder()
                    .setView(thirdView)
                    .setRootViewId(AuthRegisterViewConfig.RootViewId.ROOT_VIEW_ID_BODY)
                    .build());
        }

        initDialogPageBackground();
        configSwitchAcc();
        initAlertCloseView();
        mAuthHelper.setUIClickListener(new CustomAuthUIControlClickListener());
        mAuthHelper.setAuthUIConfig(config.setScreenOrientation(authPageOrientation).create());
    }
}
