package me.filmemo.filmemopro.db;
/*
 * Created by Taras Kortunov on 02.12.2020.
 */

import android.text.TextUtils;

import androidx.sqlite.db.SimpleSQLiteQuery;
import androidx.sqlite.db.SupportSQLiteQuery;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

import me.filmemo.filmemopro.util.StringUtil;
import me.filmemo.filmemopro.vo.FilmFilterData;

public class QueryUtils {

    private static final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    public static SupportSQLiteQuery fromFilmFilter(FilmFilterData filterData) throws ParseException {
        List<Object> args = new ArrayList<>();
        List<String> wheres = new ArrayList<>();

        String query = "SELECT * FROM film_rolls";

        if(!StringUtil.isBlank(filterData.getYear())) {
            wheres.add("created BETWEEN ? AND ?");
            args.add(sdf.parse(filterData.getYear() + "-01-01 00:00:00").getTime());
            args.add(sdf.parse(filterData.getYear() + "-12-31 23:59:59").getTime());
        }

        FilmFilterData.Relevance relevance = filterData.getRelevance();
        if(relevance != FilmFilterData.Relevance.ALL) {
            wheres.add("state = ?");
            if(relevance == FilmFilterData.Relevance.ACTIVE) {
                args.add(0);
            } else {
                args.add(1);
            }
        }

        if(wheres.size() > 0) {
            query += " WHERE " + TextUtils.join(" AND ", wheres);
        }
        query += " ORDER BY created DESC";

        return new SimpleSQLiteQuery(query, args.toArray());
    }

}
