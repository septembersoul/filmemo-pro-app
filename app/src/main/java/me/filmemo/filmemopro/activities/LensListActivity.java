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
import me.filmemo.filmemopro.activities.fragments.LensEditSheetFragment;
import me.filmemo.filmemopro.activities.fragments.LensViewSheetFragment;
import me.filmemo.filmemopro.db.Lens;
import me.filmemo.filmemopro.model.LensListViewModel;
import me.filmemo.filmemopro.util.StringUtil;
import me.filmemo.filmemopro.view.LensListRecyclerAdapter;

public class LensListActivity extends AbstractTogglePlaceholderActivity implements View.OnClickListener {

    private LensListRecyclerAdapter recyclerAdapter;
    private LensListViewModel viewModel;
    private ImageView background;
    private RecyclerView recyclerView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_lens_list);
//        setupToolbar(findViewById(R.id.toolbar));

        getLayoutInflater().inflate(R.layout.content_lens_list_acitivty, getContentFrame());

        background = findViewById(R.id.background);

        getFab().setOnClickListener(view -> {
//            Intent intent = new Intent(LensListActivity.this, EditLensActivity.class);
//            if (intent.resolveActivity(getPackageManager()) != null) {
//                startActivityForResult(intent, StdExtras.CREATE_ENTITY_REQ_CODE);
//            }
            showEditLensDialog("");
        });
        getFab().show();

        recyclerView = findViewById(R.id.lensList);
        recyclerAdapter = new LensListRecyclerAdapter(new ArrayList<>(), this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(recyclerAdapter);

        viewModel = new ViewModelProvider(this).get(LensListViewModel.class);
        viewModel.getLensList().observe(LensListActivity.this, lenses -> {
            recyclerAdapter.setItems(lenses);
            toggleContentView(!lenses.isEmpty());
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        getNavigationView().setCheckedItem(R.id.nav_lenses);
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
        if (resultCode == RESULT_OK) {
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
        Lens lens = (Lens) v.getTag();
        showViewLensDialog(lens.getId());
    }

    @Override
    protected View getPlaceholderView() {
        return background;
    }

    @Override
    protected View getContentView() {
        return recyclerView;
    }

//    private void editLens(Lens lens) {
//        Intent intent = new Intent(LensListActivity.this, EditLensActivity.class);
//        intent.putExtra(StdExtras.EXTRA_ID, lens.getId());
//        if (intent.resolveActivity(getPackageManager()) != null) {
//            startActivityForResult(intent, StdExtras.UPDATE_ENTITY_REQ_CODE);
//        }
//    }

//    private void openLens(Lens lens) {
//        Intent intent = new Intent(LensListActivity.this, LensViewActivity.class);
//        intent.putExtra(StdExtras.EXTRA_ID, lens.getId());
//        if (intent.resolveActivity(getPackageManager()) != null) {
//            startActivity(intent);
//        }
//    }

    public void showPopup(View v) {
        Lens tag = (Lens) v.getTag();
        PopupMenu popup = new PopupMenu(this, v);
        popup.setOnMenuItemClickListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.view) {
                showViewLensDialog(tag.getId());
                return true;
            } else if (itemId == R.id.edit) {
                showEditLensDialog(tag.getId());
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

    private void confirmAndRemove(Lens lens) {
        Resources resources = getResources();
        new AlertDialog.Builder(this)
                .setTitle(resources.getString(R.string.dlg_remove_lens))
                .setMessage("")
                .setIcon(android.R.drawable.ic_dialog_alert)
                .setPositiveButton(android.R.string.yes, (dialog, whichButton) -> {
                    viewModel.delete(lens);
                })
                .setNegativeButton(android.R.string.no, null).show();
    }

    private void showEditLensDialog(String id) {
        LensEditSheetFragment fr = new LensEditSheetFragment();
        fr.setResultListener( result -> {
            if (result)
                Toast.makeText(
                        getApplicationContext(),
                        R.string.mess_data_saved,
                        Toast.LENGTH_SHORT).show();
        });
        if (!StringUtil.isBlank(id)) {
            Bundle bundle = new Bundle();
            bundle.putString(LensEditSheetFragment.ARG_LENS_ID, id);
            fr.setArguments(bundle);
        }
        fr.show(getSupportFragmentManager(), fr.getTag());
    }

    private void showViewLensDialog(String id) {
        LensViewSheetFragment fr = new LensViewSheetFragment();
        if (!StringUtil.isBlank(id)) {
            Bundle bundle = new Bundle();
            bundle.putString(LensViewSheetFragment.ARG_LENS_ID, id);
            fr.setArguments(bundle);
        }
        fr.show(getSupportFragmentManager(), fr.getTag());
    }

}
