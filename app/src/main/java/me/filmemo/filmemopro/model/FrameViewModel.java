package me.filmemo.filmemopro.model;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import me.filmemo.filmemopro.db.DB;
import me.filmemo.filmemopro.db.Frame;
import me.filmemo.filmemopro.util.DateUtil;
import me.filmemo.filmemopro.util.StringUtil;

/**
 * View model for single frame viewer.
 *
 * @author Taras Kortunov 2019-04-27
 */
public class FrameViewModel extends AndroidViewModel {

    private LiveData<Frame> liveFrame;

    private final MutableLiveData<String> filter1 = new MutableLiveData<>();
    private final MutableLiveData<String> filter2 = new MutableLiveData<>();
    private final MutableLiveData<String> filter3 = new MutableLiveData<>();
    private final MutableLiveData<String> filter4 = new MutableLiveData<>();

    private final MutableLiveData<Boolean> filter1Visible = new MutableLiveData<>();
    private final MutableLiveData<Boolean> filter2Visible = new MutableLiveData<>();
    private final MutableLiveData<Boolean> filter3Visible = new MutableLiveData<>();
    private final MutableLiveData<Boolean> filter4Visible = new MutableLiveData<>();

    private final MutableLiveData<String> date = new MutableLiveData<>();

    private final DB database;

    public FrameViewModel(@NonNull Application application) {
        super(application);
        database = DB.getDatabase(application);
    }

    public void init(String frameId) {
        if(!StringUtil.isBlank(frameId)) {
            liveFrame = database.frameDao().loadById(frameId);
        }
    }

    public void onFrameLoaded() {
        Frame frame = liveFrame.getValue();
        if(frame != null) {
            splitFilters(frame.getFilters());
            formatDateTime(frame);
        }
    }

    public LiveData<Frame> getLiveFrame() {
        return liveFrame;
    }

    public MutableLiveData<String> getFilter1() {
        return filter1;
    }

    public MutableLiveData<String> getFilter2() {
        return filter2;
    }

    public MutableLiveData<String> getFilter3() {
        return filter3;
    }

    public MutableLiveData<String> getFilter4() {
        return filter4;
    }

    public MutableLiveData<Boolean> getFilter1Visible() {
        return filter1Visible;
    }

    public MutableLiveData<Boolean> getFilter2Visible() {
        return filter2Visible;
    }

    public MutableLiveData<Boolean> getFilter3Visible() {
        return filter3Visible;
    }

    public MutableLiveData<Boolean> getFilter4Visible() {
        return filter4Visible;
    }

    public MutableLiveData<String> getDate() {
        return date;
    }

    private void splitFilters(String filters) {
        String[] split = filters.split(Frame.FILTER_DELIMITER_REGEX);
        if(split.length > 0) {
            if(!StringUtil.isBlank(split[0])) {
                filter1.setValue(split[0]);
                filter1Visible.setValue(true);
            }
        } else {
            clearFilters(0);
        }
        if(split.length > 1) {
            if(!StringUtil.isBlank(split[1])) {
                filter2.setValue(split[1]);
                filter2Visible.setValue(true);
            }
        } else {
            clearFilters(1);
        }
        if(split.length > 2) {
            if(!StringUtil.isBlank(split[2])) {
                filter3.setValue(split[2]);
                filter3Visible.setValue(true);
            }
        } else {
            clearFilters(2);
        }
        if(split.length > 3) {
            if(!StringUtil.isBlank(split[3])) {
                filter4.setValue(split[3]);
                filter4Visible.setValue(true);
            }
        } else {
            clearFilters(3);
        }
    }

    private void clearFilters(int startIndex) {
        MutableLiveData[] filters = {filter1, filter2, filter3, filter4};
        MutableLiveData[] visibs = {filter1Visible, filter2Visible, filter3Visible, filter4Visible};
        for (int i = startIndex; i < filters.length; i++) {
            filters[i].setValue("");
            visibs[i].setValue(false);
        }
    }

    private void formatDateTime(Frame frame) {
        date.setValue(DateUtil.formatDate(frame.getCreated(), DateUtil.FORMAT_DATE_TIME_DEFAULT, frame.getTimeZoneId()));
    }

}
