package me.filmemo.filmemopro.activities;

import android.os.Bundle;

/**
 * @author Taras Kortunov 2019-08-07
 */
public class SecondaryDrawerActivity extends BaseDrawerActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        enableBackActionArrow();
    }

//    protected void disableAllNvigationMenuItems() {
//        Menu menu = getNavigationView().getMenu();
//        int size = menu.size();
//        for (int i=0; i<size; i++) {
//            menu.getItem(i).setChecked(false);
//        }
//    }

}
