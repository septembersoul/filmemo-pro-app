package me.filmemo.filmemopro.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.fragment.app.FragmentManager;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.activities.fragments.NameDescViewFragment;
import me.filmemo.filmemopro.db.Filter;
import me.filmemo.filmemopro.model.FilterViewModel;
import me.filmemo.filmemopro.util.StringUtil;

public class FilterViewActivity extends SecondaryDrawerActivity {

    private String filterId;
    private FilterViewModel model;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_filter_view);
//        setupToolbar(findViewById(R.id.toolbar));

        getLayoutInflater().inflate(R.layout.content_filter_view, getContentFrame());

        filterId = getIntent().getStringExtra(StdExtras.EXTRA_ID);
        model = new FilterViewModel(getApplication());
        model.init(filterId);
        model.getFilter().observe(this, this::updateFragment);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu_entry_details, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        int id = item.getItemId();
        //noinspection SimplifiableIfStatement
        if (id == R.id.edit) {
            Intent intent = new Intent(FilterViewActivity.this, EditFilterActivity.class);
            intent.putExtra(StdExtras.EXTRA_ID, filterId);
            if (intent.resolveActivity(getPackageManager()) != null) {
                startActivityForResult(intent, StdExtras.UPDATE_ENTITY_REQ_CODE);
            }
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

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

    private void updateFragment(Filter filter) {
        FragmentManager fm = getSupportFragmentManager();
        NameDescViewFragment fragment = (NameDescViewFragment) fm.findFragmentById(R.id.nameDescFragment);
        if(filter != null) {
            if(!StringUtil.isBlank(filter.getTitle()))
                fragment.setTitleValue(filter.getTitle());
            if(!StringUtil.isBlank(filter.getDescription()))
                fragment.setDescriptionValue(filter.getDescription());
        }
    }

}
