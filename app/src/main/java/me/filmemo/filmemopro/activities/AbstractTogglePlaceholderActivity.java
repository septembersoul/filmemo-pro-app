package me.filmemo.filmemopro.activities;

import android.view.View;

public abstract class AbstractTogglePlaceholderActivity extends BaseDrawerActivity {

    /**
     * Returns view which is used as a placeholder when no content is available.
     * @return Placeholder
     */
    protected abstract View getPlaceholderView();

    /**
     * Returns root view which holds activity content.
     * @return Root view
     */
    protected abstract View getContentView();

    protected void toggleContentView(boolean show) {
        if(show) {
            getPlaceholderView().setVisibility(View.GONE);
            getContentView().setVisibility(View.VISIBLE);
        } else {
            getPlaceholderView().setVisibility(View.VISIBLE);
            getContentView().setVisibility(View.GONE);
        }
    }

}
