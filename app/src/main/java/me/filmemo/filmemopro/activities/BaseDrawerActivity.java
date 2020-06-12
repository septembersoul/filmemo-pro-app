package me.filmemo.filmemopro.activities;


import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.ViewGroup;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;

import me.filmemo.filmemopro.R;

/**
 * @author Taras Kortunov 2019-08-02
 */
public abstract class BaseDrawerActivity extends BaseActivity
        implements NavigationView.OnNavigationItemSelectedListener
{

//    public static final int MENU_INDEX_FILMS = 0;
//    public static final int MENU_INDEX_CAMS = 1;
//    public static final int MENU_INDEX_LENS = 2;
//    public static final int MENU_INDEX_FILTERS = 3;
//    public static final int MENU_INDEX_ABOUT = 4;

    private NavigationView navigationView;
    private ActionBarDrawerToggle toggle;
    private FloatingActionButton fab;
    private ViewGroup contentFrame;

//    @Override
//    public void finish() {
//        super.finish();
//        overridePendingTransitionExit();
//    }
//
//    @Override
//    public void startActivity(Intent intent) {
//        super.startActivity(intent);
//        overridePendingTransitionEnter();
//    }

    @Override
    public void onBackPressed() {
        DrawerLayout drawer = findViewById(R.id.drawer_layout);
        if(drawer != null) {
            if (drawer.isDrawerOpen(GravityCompat.START)) {
                drawer.closeDrawer(GravityCompat.START);
            } else {
                super.onBackPressed();
            }
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_base_drawer);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setupToolbar(toolbar);

        contentFrame = findViewById(R.id.content_frame);

        DrawerLayout drawer =  findViewById(R.id.drawer_layout);
        toggle = new ActionBarDrawerToggle(
                this, drawer, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawer.addDrawerListener(toggle);
        toggle.syncState();

        navigationView =  findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(this);

        fab = findViewById(R.id.fab);
        fab.hide();
    }

    @Override
    public boolean onNavigationItemSelected(MenuItem item) {
        // Handle navigation view item clicks here.
        int id = item.getItemId();

        Intent intent = null;
        if (id == R.id.nav_cameras) {
            intent = new Intent(this, CameraListActivity.class);
//            intent.setAction(Intent.ACTION_VIEW);
        } else if (id == R.id.nav_lenses) {
            intent = new Intent(this, LensListActivity.class);
        } else if (id == R.id.nav_filters) {
            intent = new Intent(this, FilterListActivity.class);
        } else if (id == R.id.nav_film_rolls) {
            intent = new Intent(this, MainActivity.class);
        } else if(id == R.id.nav_about) {
            intent = new Intent(this, AboutApp.class);
        } else if(id == R.id.nav_chemistry) {
            intent = new Intent(this, ChemistryListActivity.class);
        }
//        else if(id == R.id.nav_settings) {
//            intent = new Intent(this, SettingsActivity.class);
//        }
        else if(id == R.id.nav_backup) {
            intent = new Intent(this, BackupManagerActivity.class);
        }
        else if(id == R.id.nav_export) {
            intent = new Intent(this, ExportManagerActivity.class);
        }

        if (intent != null && intent.resolveActivity(getPackageManager()) != null) {
            startActivity(intent);
        }

        DrawerLayout drawer = findViewById(R.id.drawer_layout);
        drawer.closeDrawer(GravityCompat.START);
        return true;
    }

    protected ViewGroup getContentFrame() {
        return contentFrame;
    }

    /**
     * Shows/hides back arrow in action bar.
     */
    protected void enableBackActionArrow() {
        getToggle().setDrawerIndicatorEnabled(false);
        getToggle().setToolbarNavigationClickListener(v -> onBackPressed());
        // To disable
//        getToggle().setDrawerIndicatorEnabled(true);
//        getToggle().setToolbarNavigationClickListener(null);
    }

    protected NavigationView getNavigationView() {
        return navigationView;
    }

    protected ActionBarDrawerToggle getToggle() {
        return toggle;
    }

    protected FloatingActionButton getFab() {
        return fab;
    }
}
