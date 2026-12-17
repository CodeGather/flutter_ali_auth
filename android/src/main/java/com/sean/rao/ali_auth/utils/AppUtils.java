package com.sean.rao.ali_auth.utils;

import android.content.Context;
import android.graphics.Typeface;
import android.os.Build;
import android.util.DisplayMetrics;
import android.view.WindowManager;

public class AppUtils extends com.nirvana.tools.core.AppUtils {
    public static int dp2px(Context context, float dipValue) {
        try {
            final float scale = context.getResources().getDisplayMetrics().density;
            return (int) (dipValue * scale + 0.5f);
        } catch (Exception e) {
            return (int) dipValue;
        }
    }

    public static int px2dp(Context context, float px) {
        try {
            final float scale = context.getResources().getDisplayMetrics().density;
            return (int) (px / scale + 0.5f);
        } catch (Exception e) {
            return (int) px;
        }
    }

    public static int getPhoneWidthPixels(Context context) {
        WindowManager wm = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
        DisplayMetrics var2 = new DisplayMetrics();
        if (wm != null) {
            wm.getDefaultDisplay().getMetrics(var2);
        }

        return var2.widthPixels;
    }

    public static int getPhoneHeightPixels(Context context) {
        WindowManager wm = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
        DisplayMetrics var2 = new DisplayMetrics();
        if (wm != null) {
            wm.getDefaultDisplay().getMetrics(var2);
        }

        return var2.heightPixels;
    }

    /** Exact 100–900 CSS-style weights used by nav/number/login/switch typography. */
    public static boolean isExactDesignTextWeight(int weight) {
        switch (weight) {
            case 100:
            case 200:
            case 300:
            case 400:
            case 500:
            case 600:
            case 700:
            case 800:
            case 900:
                return true;
            default:
                return false;
        }
    }

    /**
     * Maps a design-spec weight to a Typeface.
     * Invalid values become Regular (400). On API &lt; 28, 600–900 are bold and the rest Regular.
     */
    public static Typeface typefaceForDesignWeight(int weight) {
        int typefaceWeight = isExactDesignTextWeight(weight) ? weight : 400;
        if (Build.VERSION.SDK_INT >= 28) {
            return Typeface.create(Typeface.DEFAULT, typefaceWeight, false);
        } else if (typefaceWeight >= 600) {
            return Typeface.DEFAULT_BOLD;
        } else {
            return Typeface.DEFAULT;
        }
    }
}
