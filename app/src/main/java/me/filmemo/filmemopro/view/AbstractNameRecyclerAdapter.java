package me.filmemo.filmemopro.view;
/*
 * Created by Taras Kortunov on 2018-05-22.
 */

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import me.filmemo.filmemopro.R;

/**
 * @author The New Medical Product Server LLC
 */
public abstract class AbstractNameRecyclerAdapter<T> extends AbstractBaseRecyclerAdapter<AbstractNameRecyclerAdapter.NameViewHolder> {

    private List<T> list;
    private View.OnClickListener clickListener;

    public AbstractNameRecyclerAdapter(List<T> list, View.OnClickListener clickListener) {
        this.list = list;
        this.clickListener = clickListener;
    }

    @NonNull
    @Override
    public NameViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new NameViewHolder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.name_recycler_item, parent, false));
    }

    @Override
    public int getItemCount() {
        return list != null ? list.size() : 0;
    }

    @Override
    public void onBindViewHolder(@NonNull NameViewHolder holder, int position) {
        super.onBindViewHolder(holder, position);
        if(getList() != null) {
            T tag = getList().get(position);
            holder.getMenuButton().setTag(tag);
            holder.itemView.setTag(tag);
            holder.itemView.setOnClickListener(getClickListener());
        }
    }

    public void setItems(List<T> list) {
        this.list = list;
        notifyDataSetChanged();
    }

    protected List<T> getList() {
        return list;
    }

    protected View.OnClickListener getClickListener() {
        return clickListener;
    }

    static class NameViewHolder extends RecyclerView.ViewHolder {

        private TextView nameTextView;
        private ImageButton menuButton;

        NameViewHolder(View view) {
            super(view);
            nameTextView = view.findViewById(R.id.itemName);
            menuButton = view.findViewById(R.id.menuButton);
        }

        TextView getNameTextView() {
            return nameTextView;
        }

        public ImageButton getMenuButton() {
            return menuButton;
        }
    }

}
