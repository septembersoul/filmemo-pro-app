package me.filmemo.filmemopro.view;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.db.Frame;

/**
 * @author Taras Kortunov 2019-03-12
 */
public class FrameListRecyclerAdapter extends AbstractBaseRecyclerAdapter<FrameListRecyclerAdapter.FrameViewHolder> {

    private List<Frame> frames;
    private View.OnClickListener clickListener;

    public FrameListRecyclerAdapter(List<Frame> frames, View.OnClickListener clickListener) {
        this.frames = frames;
        this.clickListener = clickListener;
    }

    @NonNull
    @Override
    public FrameViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new FrameViewHolder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.frame_recycler_item, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull FrameViewHolder holder, int position) {
        super.onBindViewHolder(holder, position);
        if(getList() != null) {
            Frame tag = getList().get(position);
            holder.getMenuButton().setTag(tag);
            holder.itemView.setTag(tag);
            holder.itemView.setOnClickListener(getClickListener());
            holder.updateUI();
        }
    }

    @Override
    public int getItemCount() {
        return frames != null ? frames.size() : 0;
    }

    protected List<Frame> getList() {
        return frames;
    }

    public void setFrames(List<Frame> frames) {
        this.frames = frames;
        notifyDataSetChanged();
    }

    protected View.OnClickListener getClickListener() {
        return clickListener;
    }

    static class FrameViewHolder extends RecyclerView.ViewHolder {

        private TextView frameNumber;
        private TextView focalLength;
        private TextView shutterSpeed;
        private TextView aperture;
        private ImageButton menuButton;

        public FrameViewHolder(View itemView) {
            super(itemView);
            frameNumber = itemView.findViewById(R.id.frameNumber);
            focalLength = itemView.findViewById(R.id.valFocalLen);
            shutterSpeed = itemView.findViewById(R.id.valShutter);
            aperture = itemView.findViewById(R.id.valApert);
            menuButton = itemView.findViewById(R.id.menuButton);
        }

        void updateUI () {
            Frame frame = (Frame) itemView.getTag();
            frameNumber.setText(String.valueOf(frame.getNumber()));
            focalLength.setText(frame.getFocus() + "mm");
            shutterSpeed.setText(frame.getShutterSpeed());
            aperture.setText("f/"+frame.getAperture());
        }

        ImageButton getMenuButton() {
            return menuButton;
        }

    }

}
