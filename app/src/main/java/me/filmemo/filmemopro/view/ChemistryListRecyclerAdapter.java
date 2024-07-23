package me.filmemo.filmemopro.view;
/*
 * Created by Taras Kortunov on 2020-02-22.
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
import me.filmemo.filmemopro.db.Chemistry;
import me.filmemo.filmemopro.util.DataUtil;

public class ChemistryListRecyclerAdapter extends RecyclerView.Adapter<ChemistryListRecyclerAdapter.ChemistryViewHolder> {

    private List<Chemistry> list;
    private final View.OnClickListener clickListener;

    public ChemistryListRecyclerAdapter(List<Chemistry> list, View.OnClickListener clickListener) {
        this.list = list;
        this.clickListener = clickListener;
    }

    @NonNull
    @Override
    public ChemistryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ChemistryViewHolder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.recycler_chemistry_item, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ChemistryViewHolder holder, int position) {
        if(list != null) {
            Chemistry tag = list.get(position);
            if(tag != null) {
                holder.getMenuButton().setTag(tag);
                holder.itemView.setTag(tag);
                holder.itemView.setOnClickListener(clickListener);
                holder.updateUI();
            }
        }
    }

    @Override
    public int getItemCount() {
        return list != null ? list.size() : 0;
    }

    public void setList(List<Chemistry> list) {
        this.list = list;
        notifyDataSetChanged();
    }

    static class ChemistryViewHolder extends RecyclerView.ViewHolder {

        private TextView brand;
        private TextView type;
        private ImageButton menuButton;

        ChemistryViewHolder(View itemView) {
            super(itemView);
            brand = itemView.findViewById(R.id.brand);
            type = itemView.findViewById(R.id.type);
            menuButton = itemView.findViewById(R.id.menuButton);
        }

        void updateUI () {
            Chemistry object = (Chemistry) itemView.getTag();
            brand.setText(object.getBrand());
            type.setText(DataUtil.chemistryTypeToTranslatedString(object.getType(), itemView.getResources()));
        }

        ImageButton getMenuButton() {
            return menuButton;
        }

    }
}
