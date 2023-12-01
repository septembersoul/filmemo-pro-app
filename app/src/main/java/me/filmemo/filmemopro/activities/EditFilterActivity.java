package me.filmemo.filmemopro.activities;

import android.os.Bundle;

import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.ViewModelProvider;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.activities.fragments.NameDescFormFragment;
import me.filmemo.filmemopro.async.DefaultDataSaveTaskListener;
import me.filmemo.filmemopro.db.Filter;
import me.filmemo.filmemopro.model.FilterViewModel;
import me.filmemo.filmemopro.util.StringUtil;

/**
 * @deprecated
 */
@Deprecated
public class EditFilterActivity extends SecondaryDrawerActivity implements NameDescFormFragment.OnFormSubmitListener {

    private FilterViewModel model;
    private NameDescFormFragment fragment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_edit_filter);
//        setupToolbar(findViewById(R.id.toolbar));

        getLayoutInflater().inflate(R.layout.content_edit_filter, getContentFrame());

        FragmentManager fm = getSupportFragmentManager();
        fragment = (NameDescFormFragment) fm.findFragmentById(R.id.nameDescFragment);

        String filterId = getIntent().getStringExtra(StdExtras.EXTRA_ID);
        if(StringUtil.isBlank(filterId)) {
            setTitle(R.string.add_filter);
        } else {
            setTitle(R.string.edit_filter);
        }
        model = new ViewModelProvider(this).get(FilterViewModel.class);
        model.init(filterId);
        model.getFilter().observe(this, filter -> {
            if(filter != null) {
                fragment.setTitleValue(filter.getTitle());
                fragment.setDescriptionValue(filter.getDescription());
            }
        });
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        updateFilter();
    }

    @Override
    public void onFormSubmit(String title, String description) {
        updateFilter();
        model.saveFilter(new DefaultDataSaveTaskListener(getApplicationContext()));
        setResult(RESULT_OK);
        finish();
    }

    private void updateFilter() {
        Filter filter = model.getFilter().getValue();
        if(filter != null) {
            filter.setTitle(fragment.getTitleValue());
            filter.setDescription(fragment.getDescriptionValue());
        }
    }

}
