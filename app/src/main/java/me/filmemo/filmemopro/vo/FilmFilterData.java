package me.filmemo.filmemopro.vo;
/*
 * Created by Taras Kortunov on 11.11.2020.
 */

import android.text.TextUtils;

import androidx.annotation.Nullable;

import java.io.Serializable;

import me.filmemo.filmemopro.util.StringUtil;

public class FilmFilterData implements Serializable {

    public enum Relevance {
        ALL,
        ACTIVE,
        ARCHIVE
    }

    private String year;
    private String searchString;
    private Relevance relevance;

    public FilmFilterData() {
        reset();
    }

    public String getYear() {
        return year;
    }

    public void setYear(String year) {
        this.year = year;
    }

    public String getSearchString() {
        return searchString;
    }

    public void setSearchString(String searchString) {
        this.searchString = searchString;
    }

    public Relevance getRelevance() {
        return relevance;
    }

    public void setRelevance(Relevance relevance) {
        this.relevance = relevance;
    }

    /**
     * Resets filter to default state.
     */
    public void reset() {
        year = "";
        searchString = "";
        relevance = Relevance.ACTIVE;
    }

    /**
     * Checks if filter should not be applied.
     *
     * @return TRUE if filter should not be applied
     */
    public boolean noFilters() {
        return StringUtil.isBlank(year)
                && StringUtil.isBlank(searchString)
                && relevance == Relevance.ALL;
    }

    @Override
    public boolean equals(@Nullable Object obj) {
        if(!(obj instanceof FilmFilterData)) return false;
        FilmFilterData cast = (FilmFilterData) obj;
        return relevance == cast.relevance
                && TextUtils.equals(searchString, cast.searchString)
                && TextUtils.equals(year, cast.year);
    }
}
