package me.filmemo.filmemopro.util;

import android.view.View;
import android.view.ViewGroup;

/**
 * @author Taras Kortunov 2019-05-27
 */
public class UIUtil {

    public static void setBottomMargin(View view, int bottomMargin) {
        if (view.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) view.getLayoutParams();
            params.setMargins(params.leftMargin, params.topMargin, params.rightMargin, bottomMargin);
            view.requestLayout();
        }
    }

}
