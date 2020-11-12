package me.filmemo.filmemopro.vo;
/*
 * Created by Taras Kortunov on 11.11.2020.
 */

import java.io.Serializable;

public class FilmFilterData implements Serializable {

    public enum Relevance {
        ALL,
        ACTIVE,
        ARCHIVE
    }

    private String year;
    private String searchString = "";
    private Relevance relevance = Relevance.ALL;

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
}
