package me.filmemo.filmemopro.model;
/*
 * Created by Taras Kortunov on 2019-02-27.
 */

import android.app.Application;
import android.text.TextUtils;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.databinding.Observable;
import androidx.databinding.ObservableInt;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import me.filmemo.filmemopro.db.Camera;
import me.filmemo.filmemopro.db.DB;
import me.filmemo.filmemopro.db.Filter;
import me.filmemo.filmemopro.db.Frame;
import me.filmemo.filmemopro.db.Lens;
import me.filmemo.filmemopro.util.DataUtil;

/**
 * View model for "Edit Frame" fragment.
 *
 * @author Taras Kortunov
 */
public class FrameEditViewModel extends AndroidViewModel {

    public interface OnLensSelectedListener {
        void onLensSelected(Lens lens);
    }

    private DB database;
//    private String defaultCamera = "";
    private MutableLiveData<Frame> liveFrame = new MutableLiveData<>();
    private final LiveData<List<Camera>> cameras;
    private final LiveData<List<Lens>> lenses;
    private final LiveData<List<Filter>> filters;

    private OnLensSelectedListener onLensSelectedListener;

    //// Spinner adapters. Used for data binding in XML layout ///////
    private final MutableLiveData<ArrayAdapter<CharSequence>> liveCamerasAdapter = new MutableLiveData<>();
    private final MutableLiveData<ArrayAdapter<CharSequence>> liveLensesAdapter = new MutableLiveData<>();
    private final MutableLiveData<ArrayAdapter<CharSequence>> liveApertureAdapter = new MutableLiveData<>();
    private final MutableLiveData<ArrayAdapter<CharSequence>> liveFilter1Adapter = new MutableLiveData<>();
    private final MutableLiveData<ArrayAdapter<CharSequence>> liveFilter2Adapter = new MutableLiveData<>();
    private final MutableLiveData<ArrayAdapter<CharSequence>> liveFilter3Adapter = new MutableLiveData<>();
    private final MutableLiveData<ArrayAdapter<CharSequence>> liveFilter4Adapter = new MutableLiveData<>();
    ///////////////////////////

    //// Observable variables used for data binding in XML layout ///////
    private final ObservableInt selectedCamera = new ObservableInt();
    private final ObservableInt selectedLens = new ObservableInt();
    private final ObservableInt selectedAperture = new ObservableInt();
    private final ObservableInt selectedFilter1 = new ObservableInt();
    private final ObservableInt selectedFilter2 = new ObservableInt();
    private final ObservableInt selectedFilter3 = new ObservableInt();
    private final ObservableInt selectedFilter4 = new ObservableInt();
    ////////////////////////////////////////


    public FrameEditViewModel(@NonNull Application application) {
        super(application);
        database = DB.getDatabase(getApplication());
        cameras = database.cameraDao().loadAll();
        lenses = database.lensDao().loadAll();
        filters = database.filterDao().loadAll();
        setupPropChangeCallbacks();
    }

    public MutableLiveData<Frame> getLiveFrame() {
        return liveFrame;
    }

    public void setFrame(Frame frame) {
        liveFrame.setValue(frame);
        refreshSpinners();
    }

    public void setOnLensSelectedListener(OnLensSelectedListener listerner) {
        this.onLensSelectedListener = listerner;
    }

    public LiveData<List<Camera>> getCameras() {
        return cameras;
    }

    public LiveData<List<Lens>> getLenses() {
        return lenses;
    }

    public LiveData<List<Filter>> getFilters() {
        return filters;
    }

    public ObservableInt getSelectedCamera() {
        return selectedCamera;
    }

    public ObservableInt getSelectedLens() {
        return selectedLens;
    }

    public ObservableInt getSelectedAperture() {
        return selectedAperture;
    }

    public ObservableInt getSelectedFilter1() {
        return selectedFilter1;
    }

    public ObservableInt getSelectedFilter2() {
        return selectedFilter2;
    }

    public ObservableInt getSelectedFilter3() {
        return selectedFilter3;
    }

    public ObservableInt getSelectedFilter4() {
        return selectedFilter4;
    }

    public MutableLiveData<ArrayAdapter<CharSequence>> getLiveCamerasAdapter() {
        return liveCamerasAdapter;
    }

    public void setCamerasAdapter(ArrayAdapter<CharSequence> camerasAdapter) {
        this.liveCamerasAdapter.setValue(camerasAdapter);
    }

    public MutableLiveData<ArrayAdapter<CharSequence>> getLiveLensesAdapter() {
        return liveLensesAdapter;
    }

    public void setLensesAdapter(ArrayAdapter<CharSequence> camerasAdapter) {
        this.liveLensesAdapter.setValue(camerasAdapter);
    }

    public MutableLiveData<ArrayAdapter<CharSequence>> getLiveApertureAdapter() {
        return liveApertureAdapter;
    }

    public void setApertureAdapter(ArrayAdapter<CharSequence> adapter) {
        this.liveApertureAdapter.setValue(adapter);
    }

    public MutableLiveData<ArrayAdapter<CharSequence>> getLiveFilter1Adapter() {
        return liveFilter1Adapter;
    }

    public void setFilter1Adapter(ArrayAdapter<CharSequence> adapter) {
        this.liveFilter1Adapter.setValue(adapter);
    }

    public MutableLiveData<ArrayAdapter<CharSequence>> getLiveFilter2Adapter() {
        return liveFilter2Adapter;
    }

    public void setFilter2Adapter(ArrayAdapter<CharSequence> adapter) {
        this.liveFilter2Adapter.setValue(adapter);
    }

    public MutableLiveData<ArrayAdapter<CharSequence>> getLiveFilter3Adapter() {
        return liveFilter3Adapter;
    }

    public void setFilter3Adapter(ArrayAdapter<CharSequence> adapter) {
        this.liveFilter3Adapter.setValue(adapter);
    }

    public MutableLiveData<ArrayAdapter<CharSequence>> getLiveFilter4Adapter() {
        return liveFilter4Adapter;
    }

    public void setFilter4Adapter(ArrayAdapter<CharSequence> adapter) {
        this.liveFilter4Adapter.setValue(adapter);
    }

    private void refreshSpinners() {
        updateCameraSelection();
        updateLensSelection();
        updateApertureSelection();
        updateFilterSelection();
    }

    public void updateCameraSelection() {
        if(getFrame() != null) {
            int selectedIndex = DataUtil.getSelectedIndexFromAdapter(liveCamerasAdapter.getValue(), getFrame().getCamera());
            if(selectedIndex != selectedCamera.get()) {
                selectedCamera.set(selectedIndex);
            }
        }
    }

    private void updateCamera(int index) {
        if(getFrame() != null) {
            String selectedValue = DataUtil.getSelectedValueFromAdapter(liveCamerasAdapter.getValue(), index);
            if(!getFrame().getCamera().equals(selectedValue)) {
                getFrame().setCamera(selectedValue);
            }
        }
    }

    public void updateLensSelection() {
        if(getFrame() != null) {
            int selectedIndex = DataUtil.getSelectedIndexFromAdapter(liveLensesAdapter.getValue(), getFrame().getLens());
            if(selectedIndex != selectedLens.get()) {
                selectedLens.set(selectedIndex);
            }
        }
    }

    private void updateLens(int index) {
        Frame frame = getFrame();
        if(frame != null) {
            String selectedValue = DataUtil.getSelectedValueFromAdapter(liveLensesAdapter.getValue(), index);
            if(!frame.getLens().equals(selectedValue)) {
                frame.setLens(selectedValue);
                List<Lens> lenses = getLenses().getValue();
                if(onLensSelectedListener != null && lenses != null && index > 0) {
                    // index = 0 represents empty value which does not exist in lens list.
                    Lens l = lenses.get(index - 1);
                    onLensSelectedListener.onLensSelected(l);
                }
            }
        }
    }

    /**
     * Updates selected item for aperture select box
     */
    public void updateApertureSelection() {
        if(getFrame() != null) {
            int selectedIndex = DataUtil.getSelectedIndexFromAdapter(liveApertureAdapter.getValue(), getFrame().getAperture());
            if(selectedIndex != selectedAperture.get()) {
                selectedAperture.set(selectedIndex);
            }
        }
    }

    /**
     * Updates aperture value in frame object
     * @param index Selected aperture index
     */
    private void updateAperture(int index) {
        if(getFrame() != null) {
            String selectedValue = DataUtil.getSelectedValueFromAdapter(liveApertureAdapter.getValue(), index);
            if(!getFrame().getAperture().equals(selectedValue)) {
                getFrame().setAperture(selectedValue);
            }
        }
    }

    /**
     * Updates selected item for all filter select boxes.
     */
    public void updateFilterSelection() {
        if(getFrame() != null) {
//            resetFilterSelectBoxes();
            List<String> filterList;
            String filtersStr = getFrame().getFilters();
            if(filtersStr != null) {
                // If filtersStr is empty split array will contain single element with empty string
                String[] split = filtersStr.split(Frame.FILTER_DELIMITER_REGEX, -1);
                filterList = Arrays.asList(split);
            } else {
                filterList = new ArrayList<>(0);
            }

            if(filterList.size() > 0) {
                int selectedIndex = DataUtil.getSelectedIndexFromAdapter(liveFilter1Adapter.getValue(), filterList.get(0));
                if(selectedIndex != selectedFilter1.get()) {
                    selectedFilter1.set(selectedIndex);
                }
            } else {
                resetFilterSelectBoxes(0);
            }

            if (filterList.size() > 1) {
                int selectedIndex = DataUtil.getSelectedIndexFromAdapter(liveFilter2Adapter.getValue(), filterList.get(1));
                if(selectedIndex != selectedFilter2.get()) {
                    selectedFilter2.set(selectedIndex);
                }
            } else {
                resetFilterSelectBoxes(1);
            }

            if (filterList.size() > 2) {
                int selectedIndex = DataUtil.getSelectedIndexFromAdapter(liveFilter3Adapter.getValue(), filterList.get(2));
                if(selectedIndex != selectedFilter3.get()) {
                    selectedFilter3.set(selectedIndex);
                }
            } else {
                resetFilterSelectBoxes(2);
            }

            if (filterList.size() > 3) {
                int selectedIndex = DataUtil.getSelectedIndexFromAdapter(liveFilter4Adapter.getValue(), filterList.get(3));
                if(selectedIndex != selectedFilter4.get()) {
                    selectedFilter4.set(selectedIndex);
                }
            } else {
                resetFilterSelectBoxes(3);
            }
        }
    }

    /**
     * Updates "filters" property in frame object.
     * @param index1 Selected index for filter #1
     * @param index2 Selected index for filter #2
     * @param index3 Selected index for filter #3
     * @param index4 Selected index for filter #4
     */
    private void updateFilters(int index1, int index2, int index3, int index4) {
        if(getFrame() != null) {
            List<String> selectedFilters = new ArrayList<>();
            selectedFilters.add(DataUtil.getSelectedValueFromAdapter(liveFilter1Adapter.getValue(), index1));
            selectedFilters.add(DataUtil.getSelectedValueFromAdapter(liveFilter2Adapter.getValue(), index2));
            selectedFilters.add(DataUtil.getSelectedValueFromAdapter(liveFilter3Adapter.getValue(), index3));
            selectedFilters.add(DataUtil.getSelectedValueFromAdapter(liveFilter4Adapter.getValue(), index4));
            String value = TextUtils.join(Frame.FILTER_DELIMITER, selectedFilters);
            if(!getFrame().getFilters().equals(value)) {
                getFrame().setFilters(value);
            }
        }
    }

//    private int getSelectedIndexFromAdapter(ArrayAdapter<CharSequence> adapter, CharSequence value) {
//        int position = 0;
//        if(adapter != null && !StringUtil.isBlank(value)) {
//            position = adapter.getPosition(value);
//            if(position < 0 ) position = 0;
//        }
//        return position;
//    }
//
//    private String getSelectedValueFromAdapter(ArrayAdapter<CharSequence> adapter, int index) {
//        if(adapter != null) {
//            return (String) adapter.getItem(index);
//        }
//        return "";
//    }

    private Frame getFrame() {
        return liveFrame.getValue();
    }

    private void setupPropChangeCallbacks() {
        selectedCamera.addOnPropertyChangedCallback(new Observable.OnPropertyChangedCallback() {
            @Override
            public void onPropertyChanged(Observable sender, int propertyId) {
                updateCamera(selectedCamera.get());
            }
        });
        selectedLens.addOnPropertyChangedCallback(new Observable.OnPropertyChangedCallback() {
            @Override
            public void onPropertyChanged(Observable sender, int propertyId) {
                updateLens(selectedLens.get());
            }
        });
        selectedAperture.addOnPropertyChangedCallback(new Observable.OnPropertyChangedCallback() {
            @Override
            public void onPropertyChanged(Observable sender, int propertyId) {
                updateAperture(selectedAperture.get());
            }
        });

        Observable.OnPropertyChangedCallback filterCallback = new Observable.OnPropertyChangedCallback() {
            @Override
            public void onPropertyChanged(Observable sender, int propertyId) {
                updateFilters(selectedFilter1.get(), selectedFilter2.get(), selectedFilter3.get(), selectedFilter4.get());
            }
        };
        selectedFilter1.addOnPropertyChangedCallback(filterCallback);
        selectedFilter2.addOnPropertyChangedCallback(filterCallback);
        selectedFilter3.addOnPropertyChangedCallback(filterCallback);
        selectedFilter4.addOnPropertyChangedCallback(filterCallback);
    }

    private void resetFilterSelectBoxes(int startIndex) {
        ObservableInt[] values = {selectedFilter1, selectedFilter2, selectedFilter3, selectedFilter4};
        for (int i = startIndex; i < values.length; i++) {
            values[i].set(0);
        }
    }

}
