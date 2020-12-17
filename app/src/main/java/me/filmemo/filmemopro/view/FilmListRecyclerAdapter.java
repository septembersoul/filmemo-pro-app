package me.filmemo.filmemopro.view;
/*
 * Created by Taras Kortunov on 2019-01-21.
 */

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.db.FilmRoll;
import me.filmemo.filmemopro.util.DateUtil;
import me.filmemo.filmemopro.util.StringUtil;

/**
 * @author Taras Kortunov
 */
public class FilmListRecyclerAdapter extends AbstractBaseRecyclerAdapter<FilmListRecyclerAdapter.FilmViewHolder>
        implements Filterable
{

    private List<FilmRoll> films;
    private List<FilmRoll> filmsFullList;
    private final View.OnClickListener clickListener;

    public FilmListRecyclerAdapter(List<FilmRoll> films, View.OnClickListener clickListener) {
        this.films = new ArrayList<>(films);
        filmsFullList = new ArrayList<>(films);
        this.clickListener = clickListener;
    }

    @NonNull
    @Override
    public FilmViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new FilmViewHolder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.film_recycler_item, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull FilmViewHolder holder, int position) {
        super.onBindViewHolder(holder, position);
        if(getList() != null) {
            FilmRoll tag = getList().get(position);
            holder.getMenuButton().setTag(tag);
            holder.itemView.setTag(tag);
            holder.itemView.setOnClickListener(getClickListener());
            holder.updateUI();
        }
    }

    @Override
    public Filter getFilter() {
        return filmFilter;
    }

    public void setItems(List<FilmRoll> list) {
        this.films = new ArrayList<>(list);
        filmsFullList = new ArrayList<>(list);
        notifyDataSetChanged();
    }

    protected List<FilmRoll> getList() {
        return films;
    }

    protected View.OnClickListener getClickListener() {
        return clickListener;
    }

    @Override
    public int getItemCount() {
        return films != null ? films.size() : 0;
    }

    static class FilmViewHolder extends RecyclerView.ViewHolder {

        private final TextView dateView;
        private final TextView descriptionView;
        private final TextView typeView;
        private final TextView nameView;
        private final TextView isoView;
        private final ImageButton menuButton;

        public FilmViewHolder(View itemView) {
            super(itemView);
            dateView = itemView.findViewById(R.id.filmDateText);
            descriptionView = itemView.findViewById(R.id.filmDescText);
            typeView = itemView.findViewById(R.id.filmTypeText);
            nameView = itemView.findViewById(R.id.filmNameText);
            isoView = itemView.findViewById(R.id.filmIsoText);
            menuButton = itemView.findViewById(R.id.menuButton);
        }

        void updateUI () {
            FilmRoll r = (FilmRoll) itemView.getTag();
            dateView.setText(DateUtil.formatDate(r.getCreated(), DateUtil.FORMAT_DATE_DEFAULT, r.getTimeZoneId()));
            descriptionView.setText(r.getDescription());
            typeView.setText(r.getType());
            nameView.setText(r.getName());
            String iso = r.getIso();
            String exposedIso = r.getIsoExposed();
            if(StringUtil.isBlank(iso)) {
                isoView.setText(exposedIso);
            } else if(!StringUtil.isBlank(exposedIso) && !exposedIso.equals(iso)) {
                isoView.setText(iso + " ("+exposedIso+")");
            } else {
                isoView.setText(iso);
            }
        }


        TextView getDateView() {
            return dateView;
        }

        TextView getDescriptionView() {
            return descriptionView;
        }

        TextView getTypeView() {
            return typeView;
        }

        TextView getNameView() {
            return nameView;
        }

        TextView getIsoView() {
            return isoView;
        }

        ImageButton getMenuButton() {
            return menuButton;
        }
    }

    private final Filter filmFilter = new Filter() {

        @Override
        protected FilterResults performFiltering(CharSequence constraint) {
            List<FilmRoll> filteredList = new ArrayList<>();
            if(StringUtil.isBlank(constraint)) {
                filteredList.addAll(filmsFullList);
            } else {
                String pattern = constraint.toString().toLowerCase().trim();
                for(FilmRoll f : filmsFullList) {
                    if(f.getDescription().toLowerCase().contains(pattern)) {
                        filteredList.add(f);
                    }
                }
            }
            FilterResults r = new FilterResults();
            r.values = filteredList;
            return r;
        }

        @Override
        protected void publishResults(CharSequence constraint, FilterResults results) {
            films.clear();
            films.addAll((List<FilmRoll>) results.values);
            notifyDataSetChanged();
        }
    };

}
