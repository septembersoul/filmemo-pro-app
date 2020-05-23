package me.filmemo.filmemopro.activities;

import android.content.Intent;
import android.content.res.Resources;
import android.os.Bundle;
import android.text.Html;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.databinding.DataBindingUtil;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModelProvider;

import java.io.File;

import io.github.lucasfsc.html2pdf.Html2Pdf;
import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.databinding.ContentDevelopmentViewBinding;
import me.filmemo.filmemopro.db.DevelopmentInfo;
import me.filmemo.filmemopro.model.DevelopmentInfoViewModel;
import me.filmemo.filmemopro.util.StorageUtil;

public class DevelopmentViewActivity extends SecondaryDrawerActivity {

    private String filmId;
    private DevelopmentInfoViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ContentDevelopmentViewBinding binding = DataBindingUtil.inflate(getLayoutInflater(), R.layout.content_development_view, getContentFrame(), true);
        binding.setLifecycleOwner(this);

        viewModel = new ViewModelProvider(this).get(DevelopmentInfoViewModel.class);
        filmId = getIntent().getStringExtra(StdExtras.EXTRA_ID);
        viewModel.init(filmId);
        binding.setModel(viewModel);

        binding.getRoot().findViewById(R.id.editButton).setOnClickListener(v -> edit());
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu_dev_view, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        switch (id) {
            case R.id.edit:
                edit();
                return true;
            case R.id.remove:
                remove();
                return true;
            case R.id.pdf:
                testPdfExport();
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

    private void edit() {
        Intent intent = new Intent(DevelopmentViewActivity.this, EditDevelopmentActivity.class);
        intent.putExtra(StdExtras.EXTRA_ID, filmId);
        intent.putExtra(EditDevelopmentActivity.EXTRA_DEFAULT_ISO, getIntent().getStringExtra(EditDevelopmentActivity.EXTRA_DEFAULT_ISO));
        if (intent.resolveActivity(getPackageManager()) != null) {
            startActivityForResult(intent, StdExtras.UPDATE_ENTITY_REQ_CODE);
        }
    }

    private void remove() {
        LiveData<DevelopmentInfo> developmentInfoLiveData = viewModel.getDevelopmentInfoLiveData();
        if(developmentInfoLiveData != null && developmentInfoLiveData.getValue() != null) {
            Resources resources = getResources();
            new AlertDialog.Builder(this)
                    .setTitle(resources.getString(R.string.dlg_remove_dev_info))
                    .setMessage("")
                    .setIcon(android.R.drawable.ic_dialog_alert)
                    .setPositiveButton(android.R.string.yes, (dialog, whichButton) -> {
                        viewModel.delete(developmentInfoLiveData.getValue());
                        finish();
                    })
                    .setNegativeButton(android.R.string.no, null).show();
        }
    }

    private void testPdfExport() {
        Html2Pdf.Companion.Builder builder = new Html2Pdf.Companion.Builder();
        Html2Pdf converter = builder.context(this)
                .file(new File(StorageUtil.getBackupDirPath() + "/pdftest.pdf"))
                .html("<style>\n" +
                        "        table,\n" +
                        "        th,\n" +
                        "        td {\n" +
                        "            border: 1px solid black;\n" +
                        "            border-spacing: 0;\n" +
                        "            font-size: 12px;\n" +
                        "        }\n" +
                        "        td {\n" +
                        "            padding: 4px;\n" +
                        "        }\n" +
                        "\n" +
                        "    </style>\n" +
                        "    <div style='font-size: 16px;'>\n" +
                        "        <div style='text-align: center;'>\n" +
                        "            <h1>Balaklava Mayak</h1>\n" +
                        "        </div>\n" +
                        "        <div style='text-align: center;'>\n" +
                        "            <h3>2020-01-01 12:00</h3>\n" +
                        "        </div>\n" +
                        "        <div style='text-align: center;'>\n" +
                        "            <span style='margin-right: 20px'><b>Ilford PANF</b></span>\n" +
                        "            <span style='margin-right: 20px'><b>ISO: </b>50(100)</span>\n" +
                        "            <span><b>135</b></span>\n" +
                        "        </div>\n" +
                        "        <hr/>\n" +
                        "\n" +
                        "        <div style='margin-top: 40px'>\n" +
                        "            <h3 style='text-transform: uppercase; text-align: center'>frames</h3>\n" +
                        "            <table style='border: 1px solid black;'>\n" +
                        "                <thead>\n" +
                        "                    <tr>\n" +
                        "                        <th>#</th>\n" +
                        "                        <th>Shutter Speed</th>\n" +
                        "                        <th>Aperture</th>\n" +
                        "                        <th>Focus Length</th>\n" +
                        "                        <th>Camera</th>\n" +
                        "                        <th>Lens</th>\n" +
                        "                        <th>Filters</th>\n" +
                        "                    </tr>\n" +
                        "                </thead>\n" +
                        "                <tbody>\n" +
                        "                    <tr>\n" +
                        "                        <td>22</td>\n" +
                        "                        <td>1/2000</td>\n" +
                        "                        <td>f/16</td>\n" +
                        "                        <td>50mm</td>\n" +
                        "                        <td>Minolta Dynax 7</td>\n" +
                        "                        <td>Rokkor 50mm f/1.4</td>\n" +
                        "                        <td>Manfrotto ND500<br/>Marumi ND8</td>\n" +
                        "                    </tr>\n" +
                        "                </tbody>\n" +
                        "            </table>\n" +
                        "        </div>\n" +
                        "\n" +
                        "        <div style='margin-top: 40px'>\n" +
                        "            <h3 style='text-transform: uppercase; text-align: center'>notes</h3>\n" +
                        "            Lorem ipsum dolor sit amet, consectetur adipiscing elit, sed do eiusmod tempor incididunt ut labore et dolore magna aliqua. Ut enim ad minim veniam, quis nostrud exercitation ullamco laboris nisi ut aliquip ex ea commodo consequat. Duis aute irure dolor in reprehenderit in voluptate velit esse cillum. In culpa qui officia deserunt mollit anim id est laborum.\n" +
                        "        </div>\n" +
                        "    </div>" + "<div>"+ Html.escapeHtml("<> <span>asdasd</span>") +"</div>")
                .build();
        converter.convertToPdf();
    }

}
