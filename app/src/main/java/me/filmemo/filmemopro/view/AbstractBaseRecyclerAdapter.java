package me.filmemo.filmemopro.view;

import android.content.res.Resources;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import me.filmemo.filmemopro.util.UIUtil;

/**
 * @author Taras Kortunov 2019-05-27
 */
public abstract class AbstractBaseRecyclerAdapter<VH extends RecyclerView.ViewHolder> extends RecyclerView.Adapter<VH> {

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        if (position + 1 == getItemCount()) {
            // set bottom margin for last item.
            UIUtil.setBottomMargin(holder.itemView, (int) (80 * Resources.getSystem().getDisplayMetrics().density));
        } else {
            // reset bottom margin back to zero. (your value may be different)
            UIUtil.setBottomMargin(holder.itemView, 0);
        }
    }

}
