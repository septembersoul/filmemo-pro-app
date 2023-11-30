package me.filmemo.filmemopro.activities;

import android.content.res.Resources;
import android.os.Bundle;
import android.view.MenuInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.activities.fragments.ChemistryEditSheetFragment;
import me.filmemo.filmemopro.activities.fragments.ChemistryViewSheetFragment;
import me.filmemo.filmemopro.db.Chemistry;
import me.filmemo.filmemopro.model.ChemistryListViewModel;
import me.filmemo.filmemopro.view.ChemistryListRecyclerAdapter;

/**
 * Shows full chemistry list.
 */
public class ChemistryListActivity extends AbstractTogglePlaceholderActivity implements View.OnClickListener {

    private ChemistryListRecyclerAdapter recyclerViewAdapter;
    private ChemistryListViewModel viewModel;
    private RecyclerView recyclerView;
    private ImageView background;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getLayoutInflater().inflate(R.layout.content_chemistry_list, getContentFrame());

        background = findViewById(R.id.background);

        getFab().setOnClickListener(view -> showEditDialog(""));
        getFab().show();

        recyclerView = findViewById(R.id.list);
        recyclerViewAdapter = new ChemistryListRecyclerAdapter(new ArrayList<>(), this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(recyclerViewAdapter);

        viewModel = new ViewModelProvider(this).get(ChemistryListViewModel.class);
        viewModel.getList().observe(ChemistryListActivity.this, list -> {
            recyclerViewAdapter.setList(list);
            toggleContentView(!list.isEmpty());
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        getNavigationView().setCheckedItem(R.id.nav_chemistry);
    }

//    /**
//     * Dispatch incoming result to the correct fragment.
//     *
//     * @param requestCode
//     * @param resultCode
//     * @param data
//     */
//    @Deprecated
//    @Override
//    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
//        super.onActivityResult(requestCode, resultCode, data);
//        if (resultCode == RESULT_OK) {
//            Toast.makeText(
//                    getApplicationContext(),
//                    R.string.mess_data_saved,
//                    Toast.LENGTH_LONG).show();
//        }
//    }

    /**
     * Called when a view has been clicked.
     *
     * @param v The view that was clicked.
     */
    @Override
    public void onClick(View v) {
        showViewDialog((Chemistry) v.getTag());
    }

    @Override
    protected View getPlaceholderView() {
        return background;
    }

    @Override
    protected View getContentView() {
        return recyclerView;
    }

    private void confirmAndRemove(Chemistry item) {
        Resources resources = getResources();
        new AlertDialog.Builder(this)
                .setTitle(resources.getString(R.string.dlg_remove_entry))
                .setMessage("")
                .setIcon(android.R.drawable.ic_dialog_alert)
                .setPositiveButton(android.R.string.yes, (dialog, whichButton) -> {
                    viewModel.delete(item);
                })
                .setNegativeButton(android.R.string.no, null).show();
    }

    public void showPopup(View v) {
        Chemistry tag = (Chemistry) v.getTag();
        PopupMenu popup = new PopupMenu(this, v);
        popup.setOnMenuItemClickListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.view) {
                showViewDialog(tag);
                return true;
            } else if (itemId == R.id.edit) {
                showEditDialog(tag.getId());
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

    private void showViewDialog(@NonNull Chemistry item) {
        var fr = new ChemistryViewSheetFragment();
        Bundle bundle = new Bundle();
        bundle.putSerializable(ChemistryViewSheetFragment.ARG_OBJECT, item);
        fr.setArguments(bundle);
        fr.show(getSupportFragmentManager(), fr.getTag());
    }

    private void showEditDialog(@NonNull String id) {
        var fr = new ChemistryEditSheetFragment();
        fr.setResultListener( result -> {
            if (result)
                Toast.makeText(
                        getApplicationContext(),
                        R.string.mess_data_saved,
                        Toast.LENGTH_LONG).show();
        });
        Bundle bundle = new Bundle();
        bundle.putString(ChemistryEditSheetFragment.ARG_ID, id);
        fr.setArguments(bundle);
        fr.show(getSupportFragmentManager(), fr.getTag());
    }

}
