package me.filmemo.filmemopro.activities;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.os.Build;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.SearchView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.preference.PreferenceManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.codemybrainsout.ratingdialog.RatingDialog;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.activities.fragments.FilmEditSheetFragment;
import me.filmemo.filmemopro.activities.fragments.FilmFilterDialogFragment;
import me.filmemo.filmemopro.activities.fragments.FilmViewSheetFragment;
import me.filmemo.filmemopro.async.DefaultDataRemoveTaskListener;
import me.filmemo.filmemopro.async.DefaultDataSaveTaskListener;
import me.filmemo.filmemopro.db.FilmRoll;
import me.filmemo.filmemopro.db.FilmState;
import me.filmemo.filmemopro.model.FilmListViewModel;
import me.filmemo.filmemopro.util.FilmExporter;
import me.filmemo.filmemopro.util.StringUtil;
import me.filmemo.filmemopro.view.FilmListRecyclerAdapter;
import me.filmemo.filmemopro.vo.FilmFilterData;

public class MainActivity extends AbstractTogglePlaceholderActivity
        implements View.OnClickListener, FilmFilterDialogFragment.FilmFilterDialogListener {

    public static String STATUS_CHANNEL = "status_messages";
    private static boolean CHANNELS_CREATED = false;
    private static boolean RATE_DIALOG_SHOWN = false;
    private static boolean PERMISSIONS_CHECKED = false;
    //private static final int PERM_REQ_CODE_WRITE_STORAGE = 1;
    private static final int PERM_REQ_CODE_WAKE_LOCK = 2;
    private static final int PERM_REQ_CODE_POST_NOTIFICATIONS = 3;
    private static final String STATE_FILM_FILTER = "filmListFilter";

    private FilmListRecyclerAdapter recyclerViewAdapter;
    private FilmListViewModel viewModel;
    private ImageView background;
    private RecyclerView recyclerView;
    private FilmExporter filmExporter;

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putSerializable(STATE_FILM_FILTER, viewModel.getCurrentFilter().getValue());
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        FilmFilterData filmFilterData;
        if (savedInstanceState != null) {
            filmFilterData = (FilmFilterData) savedInstanceState.getSerializable(STATE_FILM_FILTER);
        } else {
            filmFilterData = new FilmFilterData();
        }

        setTitle(R.string.my_films);
        createChannels();
        // Setup default preferences
        PreferenceManager.setDefaultValues(this, R.xml.preferences, false);

        getLayoutInflater().inflate(R.layout.content_main, getContentFrame());

        background = findViewById(R.id.background);

        getFab().setOnClickListener(view -> {
//            Intent intent = new Intent(this, EditFilmRollActivity.class);
//            if (intent.resolveActivity(getPackageManager()) != null) {
//                startActivityForResult(intent, StdExtras.CREATE_ENTITY_REQ_CODE);
//            }
            showEditDialog(null);
        });
        getFab().show();

        recyclerView = findViewById(R.id.filmList);
        recyclerViewAdapter = new FilmListRecyclerAdapter(new ArrayList<>(), this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(recyclerViewAdapter);

        viewModel = new ViewModelProvider(this).get(FilmListViewModel.class);
        viewModel.getList().observe(this, films -> {
            recyclerViewAdapter.setItems(films);
            toggleContentView(!films.isEmpty());
        });
        setModelFilter(filmFilterData);

        filmExporter = new FilmExporter(MainActivity.this, findViewById(R.id.coordinator));
        initRatingDialog();
        checkPermissions();
    }

    @Override
    protected void onDestroy() {
        filmExporter.destroy();
        super.onDestroy();
    }

    @Override
    protected void onResume() {
        super.onResume();
        getNavigationView().setCheckedItem(R.id.nav_film_rolls);
    }

    public void showPopup(View v) {
        FilmRoll tag = (FilmRoll) v.getTag();
        PopupMenu popup = new PopupMenu(this, v);
        popup.setOnMenuItemClickListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.view) {
                showViewDialog(tag.getId());
                return true;
            } else if (itemId == R.id.edit) {
                showEditDialog(tag.getId());
                return true;
            } else if (itemId == R.id.remove) {
                confirmAndRemove(tag);
                return true;
            } else if (itemId == R.id.viewFrames) {
                showFrameList(tag);
                return true;
            } else if (itemId == R.id.editFrames) {
                editFrames(tag);
                return true;
            } else if (itemId == R.id.editDevelopment) {
                viewDevelopment(tag);
                return true;
            } else if (itemId == R.id.pdf_export) {
                testAndPickStorageDir(new StoragePickedCallback() {
                    @Override
                    public void call() {
                        filmExporter.exportToPDF(tag.getId());
                    }
                });
                return true;
            } else if (itemId == R.id.to_archive) {
                updateState(tag, FilmState.ARCHIVED);
                return true;
            } else if (itemId == R.id.from_archive) {
                updateState(tag, FilmState.ACTIVE);
                return true;
            }
            return false;
        });
        MenuInflater inflater = popup.getMenuInflater();
        inflater.inflate(R.menu.menu_film_list_item, popup.getMenu());
        if(tag.getState() == FilmState.ACTIVE) {
            popup.getMenu().findItem(R.id.from_archive).setVisible(false);
        } else {
            popup.getMenu().findItem(R.id.to_archive).setVisible(false);
        }
        popup.show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu_film_list, menu);
        SearchView searchView = (SearchView) menu.findItem(R.id.action_search).getActionView();
        if (searchView != null) {
            searchView.setImeOptions(EditorInfo.IME_ACTION_DONE);
            searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                @Override
                public boolean onQueryTextSubmit(String query) {
                    // Called when user hits search button on keyboard
                    return false;
                }

                @Override
                public boolean onQueryTextChange(String newText) {
                    recyclerViewAdapter.getFilter().filter(newText);
                    return false;
                }
            });
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_filter) {
            FilmFilterDialogFragment newFragment =
                    FilmFilterDialogFragment.getInstance(viewModel.getCurrentFilter().getValue());
            newFragment.show(getSupportFragmentManager(), "filmListFilterDialog");
        }
        return super.onOptionsItemSelected(item);
    }

    /**
     * Called when a view has been clicked.
     *
     * @param v The view that was clicked.
     */
    @Override
    public void onClick(View v) {
        FilmRoll film = (FilmRoll) v.getTag();
        showFrameList(film);
    }

    @Override
    protected View getPlaceholderView() {
        return background;
    }

    @Override
    protected View getContentView() {
        return recyclerView;
    }

    /**
     * Dispatch incoming result to the correct fragment.
     *
     * @param requestCode Request code
     * @param resultCode  Result code
     * @param data        Intent data
     */
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK) {
            Toast.makeText(
                    getApplicationContext(),
                    R.string.mess_data_saved,
                    Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onFilterApplied(FilmFilterData.Relevance relevance, String year) {
        FilmFilterData filmFilterData = new FilmFilterData();
        filmFilterData.setRelevance(relevance);
        filmFilterData.setYear(year);
        setModelFilter(filmFilterData);
    }

    private void setModelFilter(FilmFilterData filmFilterData) {
        try {
            viewModel.setCurrentFilter(filmFilterData);
        } catch (Exception ex) {
            showStatusMessage("Failed to load film list", STATUS_ERROR);
        }
    }

    private void showFrameList(FilmRoll film) {
        Intent intent = new Intent(MainActivity.this, FrameListActivity.class);
        intent.putExtra(FrameListActivity.EXTRA_FILM_ID, film.getId());
        if (intent.resolveActivity(getPackageManager()) != null) {
            startActivity(intent);
        }
    }

    private void editFrames(FilmRoll film) {
        Intent intent = new Intent(MainActivity.this, EditFramesActivity.class);
        intent.putExtra(EditFramesActivity.EXTRA_FILM_ID, film.getId());
        intent.putExtra(EditFramesActivity.EXTRA_DEFAULT_CAMERA, film.getCamera());
        if (intent.resolveActivity(getPackageManager()) != null) {
            startActivity(intent);
        }
    }

//    private void editDevelopment(FilmRoll film) {
//        Intent intent = new Intent(MainActivity.this, EditDevelopmentActivity.class);
//        intent.putExtra(StdExtras.EXTRA_ID, film.getId());
//        intent.putExtra(EditDevelopmentActivity.EXTRA_DEFAULT_ISO, film.getIso());
//        if (intent.resolveActivity(getPackageManager()) != null) {
//            startActivityForResult(intent, StdExtras.UPDATE_ENTITY_REQ_CODE);
//        }
//    }

    private void viewDevelopment(FilmRoll film) {
        Intent intent = new Intent(MainActivity.this, DevelopmentViewActivity.class);
        intent.putExtra(StdExtras.EXTRA_ID, film.getId());
        intent.putExtra(EditDevelopmentActivity.EXTRA_DEFAULT_ISO, film.getIso());
        if (intent.resolveActivity(getPackageManager()) != null) {
            startActivity(intent);
        }
    }

    private void confirmAndRemove(FilmRoll film) {
        Resources resources = getResources();
        new MaterialAlertDialogBuilder(this)
                .setTitle(resources.getString(R.string.dlg_remove_film))
                .setMessage(resources.getString(R.string.dlg_remove_film_msg))
                .setIcon(R.drawable.mat_warning_24dp)
                .setPositiveButton(android.R.string.yes, (dialog, whichButton)
                        -> viewModel.delete(film, new DefaultDataRemoveTaskListener(getApplicationContext())))
                .setNegativeButton(android.R.string.no, null).show();
    }

    private void showEditDialog(String id) {
        var fr = new FilmEditSheetFragment();
        if (!StringUtil.isBlank(id)) {
            Bundle bundle = new Bundle();
            bundle.putString(FilmEditSheetFragment.ARG_ID, id);
            fr.setArguments(bundle);
        }
        fr.show(getSupportFragmentManager(), fr.getTag());
    }

    private void showViewDialog(String id) {
        var fr = new FilmViewSheetFragment();
        if (!StringUtil.isBlank(id)) {
            Bundle bundle = new Bundle();
            bundle.putString(FilmViewSheetFragment.ARG_ID, id);
            fr.setArguments(bundle);
        }
        fr.show(getSupportFragmentManager(), fr.getTag());
    }

    private void updateState(FilmRoll film, int state) {
        if(film.getState() != state) {
            film.setState(state);
            viewModel.update(film, new DefaultDataSaveTaskListener(getApplicationContext()));
        }
    }

    /**
     * Registers required notification channels.
     */
    private void createChannels() {
        if (!CHANNELS_CREATED) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                CharSequence name = getString(R.string.status_channel_name);
//                String description = getString(R.string.channel_description);
                int importance = NotificationManager.IMPORTANCE_DEFAULT;
                NotificationChannel channel = new NotificationChannel(STATUS_CHANNEL, name, importance);
//                channel.setDescription(description);
                NotificationManager notificationManager = getSystemService(NotificationManager.class);
                if (notificationManager != null) {
                    notificationManager.createNotificationChannel(channel);
                }
            }
            CHANNELS_CREATED = true;
        }
    }

    private void initRatingDialog() {
        if (!RATE_DIALOG_SHOWN) {
            final RatingDialog ratingDialog = new RatingDialog.Builder(this)
//                .threshold(3)
                    .session(10)
                    .title(getResources().getString(R.string.rate_message))
                    .positiveButtonText(getResources().getString(R.string.not_now))
                    .negativeButtonText(getResources().getString(R.string.never))
//                .onRatingBarFormSumbit(feedback -> { })
                    .build();
            ratingDialog.show();
            RATE_DIALOG_SHOWN = true;
        }
    }

    private void checkPermissions() {
        if (!PERMISSIONS_CHECKED) {
//            if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
//                    != PackageManager.PERMISSION_GRANTED) {
//                ActivityCompat.requestPermissions(this,
//                        new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE},
//                        PERM_REQ_CODE_WRITE_STORAGE);
//            }
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.WAKE_LOCK)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.WAKE_LOCK},
                        PERM_REQ_CODE_WAKE_LOCK);
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                        != PackageManager.PERMISSION_GRANTED) {
                    ActivityCompat.requestPermissions(this,
                            new String[]{Manifest.permission.POST_NOTIFICATIONS},
                            PERM_REQ_CODE_POST_NOTIFICATIONS);
                }
            }
            PERMISSIONS_CHECKED = true;
        }
    }

//    @Override
//    public void onRequestPermissionsResult(int requestCode,
//                                           String[] permissions, int[] grantResults) {
//        switch (requestCode) {
//            case PERM_REQ_CODE_WRITE_STORAGE: {
//                // If request is cancelled, the result arrays are empty.
//                if (grantResults.length > 0
//                        && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
//
//                } else {
//
//                }
//                return;
//            }
//        }
//    }

}
