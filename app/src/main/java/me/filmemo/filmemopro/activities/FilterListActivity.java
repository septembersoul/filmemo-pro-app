package me.filmemo.filmemopro.activities;

import android.content.Intent;
import android.content.res.Resources;
import android.os.Bundle;
import android.view.MenuInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.activities.fragments.FilterEditDialogFragment;
import me.filmemo.filmemopro.db.Filter;
import me.filmemo.filmemopro.model.FilterListViewModel;
import me.filmemo.filmemopro.util.StringUtil;
import me.filmemo.filmemopro.view.FilterListRecyclerAdapter;

public class FilterListActivity extends AbstractTogglePlaceholderActivity implements View.OnClickListener {

    private FilterListRecyclerAdapter recyclerViewAdapter;
    private FilterListViewModel viewModel;
    private ImageView background;
    private RecyclerView recyclerView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_filter_list);
//        setupToolbar(findViewById(R.id.toolbar));

        getLayoutInflater().inflate(R.layout.content_filter_list, getContentFrame());

        background = findViewById(R.id.background);

        getFab().setOnClickListener(view -> showEditFilterDialog(""));
        getFab().show();

        recyclerView = findViewById(R.id.filterList);
        recyclerViewAdapter = new FilterListRecyclerAdapter(new ArrayList<>(), this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(recyclerViewAdapter);

        viewModel = new ViewModelProvider(this).get(FilterListViewModel.class);
        viewModel.getFilterList().observe(FilterListActivity.this, filters -> {
            recyclerViewAdapter.setItems(filters);
            toggleContentView(!filters.isEmpty());
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        getNavigationView().setCheckedItem(R.id.nav_filters);
    }

    /**
     * Dispatch incoming result to the correct fragment.
     *
     * @param requestCode
     * @param resultCode
     * @param data
     */
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if(resultCode == RESULT_OK) {
            Toast.makeText(
                    getApplicationContext(),
                    R.string.mess_data_saved,
                    Toast.LENGTH_LONG).show();
        }
    }

    /**
     * Called when a view has been clicked.
     *
     * @param v The view that was clicked.
     */
    @Override
    public void onClick(View v) {
        Filter filter = (Filter) v.getTag();
        openFilter(filter);
    }

    @Override
    protected View getPlaceholderView() {
        return background;
    }

    @Override
    protected View getContentView() {
        return recyclerView;
    }

    private void editFilter(Filter filter) {
        showEditFilterDialog(filter.getId());
    }

    private void openFilter(Filter filter) {
        Intent intent = new Intent(this, FilterViewActivity.class);
        intent.putExtra(StdExtras.EXTRA_ID, filter.getId());
        if (intent.resolveActivity(getPackageManager()) != null) {
            startActivity(intent);
        }
    }

    public void showPopup(View v) {
        Filter tag = (Filter) v.getTag();
        PopupMenu popup = new PopupMenu(this, v);
        popup.setOnMenuItemClickListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.view) {
                openFilter(tag);
                return true;
            } else if (itemId == R.id.edit) {
                editFilter(tag);
                return true;
            } else if (itemId == R.id.remove) {
                confirmAndRemove(tag);
                return true;
            }
            return false;
        });
        MenuInflater inflater = popup.getMenuInflater();
        inflater.inflate(R.menu.menu_edit_list_item, popup.getMenu());
        popup.show();
    }

    private void confirmAndRemove(Filter filter) {
        Resources resources = getResources();
        new AlertDialog.Builder(this)
                .setTitle(resources.getString(R.string.dlg_remove_filter))
                .setMessage("")
                .setIcon(android.R.drawable.ic_dialog_alert)
                .setPositiveButton(android.R.string.yes, (dialog, whichButton) -> {
                    viewModel.delete(filter);
                })
                .setNegativeButton(android.R.string.no, null).show();
    }

    private void showEditFilterDialog(String filterId) {
        FilterEditDialogFragment fr = new FilterEditDialogFragment();
        if (!StringUtil.isBlank(filterId)) {
            Bundle bundle = new Bundle();
            bundle.putString(FilterEditDialogFragment.ARG_FILTER_ID, filterId);
            fr.setArguments(bundle);
        }
        fr.show(getSupportFragmentManager(), fr.getTag());
    }

}
