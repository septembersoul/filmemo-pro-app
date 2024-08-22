package me.filmemo.filmemopro.util;
/*
 * Created by Taras Kortunov on 26.05.2020.
 */

import android.content.SharedPreferences;
import android.content.res.Resources;
import android.text.Html;

import java.util.ArrayList;
import java.util.List;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.db.DevelopmentInfo;
import me.filmemo.filmemopro.db.FilmRoll;
import me.filmemo.filmemopro.db.Frame;

public class FilmHtmlGenerator {

    private final FilmRoll film;
    private final List<Frame> frameList;
    private final DevelopmentInfo developmentInfo;

    private final Resources resources;
    private final StringBuilder sb = new StringBuilder();
    private final String tempUnit;
    private final String space = "&nbsp;";

    public FilmHtmlGenerator(FilmRoll film, List<Frame> frameList, DevelopmentInfo developmentInfo,
                             Resources resources, SharedPreferences preferences)
    {
        this.film = film;
        this.resources = resources;
        this.frameList = frameList;
        this.developmentInfo = developmentInfo;
        String scale = preferences.getString(resources.getString(R.string.PREF_KEY_TEMP_SCALE),
                PreferencesConstants.TEMP_SCALE_CELSIUS);
        tempUnit = PreferencesConstants.TEMP_SCALE_CELSIUS.equals(scale)
                ? StringUtil.HTML_SYMBOL_CELSIUS
                : StringUtil.HTML_SYMBOL_FAHRENHEIT;
    }

    public String html() {
        begin();
        if(film != null)
            addFilmInfo();
        if(frameList != null && !frameList.isEmpty())
            addFrames();
        if(!StringUtil.isBlank(film.getNotes()))
            addFilmNotes();
        if(developmentInfo != null) {
            sb.append("<hr/>");
            addDevelopmentInfo();
        }
        end();
        return sb.toString();
    }

    private void addFilmInfo() {
        String iso = film.getIso();
        if(!StringUtil.isBlank(film.getIsoExposed())) {
            iso += "("+film.getIsoExposed()+")";
        }
        sb.append("<div class='center-text'><h1>")
                .append(Html.escapeHtml(film.getDescription()))
                .append("</h1></div>")
                .append("<div class='center-text'><h3>")
                .append(DateUtil.formatDate(film.getCreated(), DateUtil.FORMAT_DATE_TIME_DEFAULT, film.getTimeZoneId()))
                .append("</h3></div>")
                .append("<div class='center-text'><span style='margin-right: 20px'><b>")
                .append(Html.escapeHtml(film.getName()))
                .append("</b></span><span style='margin-right: 20px'><b>")
                .append(Html.escapeHtml(resources.getString(R.string.label_iso))).append(space)
                .append("</b>")
                .append(Html.escapeHtml(iso))
                .append("</span><span><b>")
                .append(Html.escapeHtml(resources.getString(R.string.label_type))).append(space)
                .append("</b>")
                .append(film.getType())
                .append("</span></div>")
                .append("<hr/>");
    }

    private void addFrames() {
        List<FrameNote> noteList = new ArrayList<>();
        sb.append("<div class='section'><h3 class='center-text upper'>")
                .append(Html.escapeHtml(resources.getString(R.string.exp_tpl_frames)))
                .append("</h3>")
                .append("<table><tr>")
                .append("<th>#</th>")
                .append("<th>").append(Html.escapeHtml(resources.getString(R.string.label_date))).append("</th>")
                .append("<th>").append(Html.escapeHtml(resources.getString(R.string.label_shutter))).append("</th>")
                .append("<th>").append(Html.escapeHtml(resources.getString(R.string.label_aperture))).append("</th>")
                .append("<th>").append(Html.escapeHtml(resources.getString(R.string.label_focus))).append("</th>")
                .append("<th>").append(Html.escapeHtml(resources.getString(R.string.label_camera))).append("</th>")
                .append("<th>").append(Html.escapeHtml(resources.getString(R.string.label_lens))).append("</th>")
                .append("<th>").append(Html.escapeHtml(resources.getString(R.string.label_filter))).append("</th>")
                .append("</tr>");

        for(Frame f : frameList) {
            if(!StringUtil.isBlank(f.getNotes())) {
                FrameNote fn = new FrameNote();
                fn.number = f.getNumber();
                fn.note = f.getNotes();
                noteList.add(fn);
            }
            sb.append("<tr>")
                    .append("<td>").append(f.getNumber()).append("</td>")
                    .append("<td>")
                    .append(DateUtil.formatDate(f.getCreated(), DateUtil.FORMAT_DATE_TIME_DEFAULT, f.getTimeZoneId()))
                    .append("</td>")
                    .append("<td>").append(Html.escapeHtml(f.getShutterSpeed())).append("</td>")
                    .append("<td>f/").append(Html.escapeHtml(f.getAperture())).append("</td>")
                    .append("<td>").append(Html.escapeHtml(f.getFocus())).append("mm</td>")
                    .append("<td>").append(Html.escapeHtml(f.getCamera())).append("</td>")
                    .append("<td>").append(Html.escapeHtml(f.getLens())).append("</td>")
                    .append("<td>").append(formatFilterList(f)).append("</td>")
                    .append("</tr>");
        }
        sb.append("</table></div>");

        addFrameNotes(noteList);
    }

    private void addFrameNotes(List<FrameNote> noteList) {
        if(noteList.size() > 0) {
            sb.append("<div class='section'><h3 class='center-text upper'>")
                    .append(Html.escapeHtml(resources.getString(R.string.exp_tpl_frame_notes)))
                    .append("</h3>")
                    .append("<table><tr>")
                    .append("<th>#</th>")
                    .append("<th>").append(Html.escapeHtml(resources.getString(R.string.label_notes))).append("</th>")
                    .append("</tr>");
            for (FrameNote fn : noteList) {
                sb.append("<tr>")
                        .append("<td>").append(fn.number).append("</td>")
                        .append("<td>").append(Html.escapeHtml(fn.note)).append("</td>")
                        .append("</tr>");
            }
            sb.append("</table>")
                    .append("</div>");
        }
    }

    private void addFilmNotes() {
        sb.append("<div class='section'><h3 class='center-text upper'>")
                .append(Html.escapeHtml(resources.getString(R.string.exp_tpl_film_notes)))
                .append("</h3>")
                .append(Html.escapeHtml(film.getNotes()))
                .append("</div>");
    }

    private void addDevelopmentInfo() {
        sb.append("<div class='section'>")
                .append("<h3 class='center-text upper'>")
                .append(Html.escapeHtml(resources.getString(R.string.exp_tpl_dev_info)))
                .append("</h3>")
                .append("<h3 class='center-text'>")
                .append(DateUtil.formatDate(developmentInfo.getCreated(), DateUtil.FORMAT_DATE_TIME_DEFAULT, developmentInfo.getTimeZoneId()))
                .append("</h3>");

        sb.append("<div class=\"dev-tables\">");

        ////////////////
        // DEVELOPMENT //
        //////////////
        sb.append("<table><tr>")
                .append("<th>").append(Html.escapeHtml(resources.getString(R.string.label_developer))).append("</th>")
                .append("<th>").append(Html.escapeHtml(resources.getString(R.string.label_time))).append("</th>")
                .append("<th>").append(Html.escapeHtml(resources.getString(R.string.label_temperature))).append("</th>")
                .append("<th>").append(Html.escapeHtml(resources.getString(R.string.label_dilution))).append("</th>")
                .append("<th>").append(Html.escapeHtml(resources.getString(R.string.label_iso))).append("</th>")
                .append("</tr><tr>")
                .append("<td>").append(Html.escapeHtml(developmentInfo.getDeveloper())).append("</td>")
                .append("<td>").append(Html.escapeHtml(developmentInfo.getDevelTime())).append("</td>")
                .append("<td>").append(Html.escapeHtml(developmentInfo.getDevelTemp())).append(tempUnit).append("</td>")
                .append("<td>").append(Html.escapeHtml(developmentInfo.getDilution())).append("</td>")
                .append("<td>").append(Html.escapeHtml(developmentInfo.getIso())).append("</td>")
                .append("</tr></table>");

        ////////////////
        // STOP BATH //
        //////////////
        if(!StringUtil.isBlank(developmentInfo.getStopBath()) || !StringUtil.isBlank(developmentInfo.getStopTime())) {
            sb.append("<table><tr>")
                    .append("<th>").append(Html.escapeHtml(resources.getString(R.string.label_bath))).append("</th>")
                    .append("<th>").append(Html.escapeHtml(resources.getString(R.string.label_time))).append("</th>")
                    .append("</tr><tr>")
                    .append("<td>").append(Html.escapeHtml(developmentInfo.getStopBath())).append("</td>")
                    .append("<td>").append(Html.escapeHtml(developmentInfo.getStopTime())).append("</td>")
                    .append("</tr></table>");
        }

        ////////////////
        // FIXING /////
        //////////////
        sb.append("<table><tr>")
                .append("<th>").append(Html.escapeHtml(resources.getString(R.string.label_fixer))).append("</th>")
                .append("<th>").append(Html.escapeHtml(resources.getString(R.string.label_time))).append("</th>")
                .append("</tr><tr>")
                .append("<td>").append(Html.escapeHtml(developmentInfo.getFixer())).append("</td>")
                .append("<td>").append(Html.escapeHtml(DataUtil.fixingTimeString(developmentInfo))).append("</td>")
                .append("</tr></table>");

        ////////////////
        // WASHING ////
        //////////////
        sb.append("<table><tr>")
                .append("<th>").append(Html.escapeHtml(resources.getString(R.string.exp_tpl_washing))).append("</th>")
                .append("<th>").append(Html.escapeHtml(resources.getString(R.string.label_time))).append("</th>")
                .append("</tr>")
                .append("<tr>")
                .append("<td>").append(Html.escapeHtml(resources.getString(R.string.label_fix_removal))).append("</td>")
                .append("<td>").append(Html.escapeHtml(developmentInfo.getFixRemovalTime())).append("</td>")
                .append("</tr>")
                .append("<tr>")
                .append("<td>").append(Html.escapeHtml(resources.getString(R.string.label_final_wash))).append("</td>")
                .append("<td>").append(Html.escapeHtml(developmentInfo.getFinalWashTime())).append("</td>")
                .append("</tr>")
                .append("<tr>")
                .append("<td>").append(Html.escapeHtml(resources.getString(R.string.label_rinse_aid))).append("</td>")
                .append("<td>").append(Html.escapeHtml(developmentInfo.getRinseAidTime())).append("</td>")
                .append("</tr>")
                .append("</table>");

        ////////////////
        // AGITATION //
        //////////////
        sb.append("<div class=\"float-fix\"></div>");
        sb.append("<div><b class=\"upper\">").append(Html.escapeHtml(resources.getString(R.string.accord_head_agitation)))
                .append(":").append(space).append("</b>")
                .append(Html.escapeHtml(DataUtil.agitationSchemeString(developmentInfo)))
                .append("</div>");

        sb.append("</div></div>");

        ////////////////
        // NOTES //////
        //////////////
        if(!StringUtil.isBlank(developmentInfo.getNotes())) {
            sb.append("<div class='section'><h3 class='center-text upper'>")
                    .append(Html.escapeHtml(resources.getString(R.string.exp_tpl_dev_notes)))
                    .append("</h3>")
                    .append(Html.escapeHtml(developmentInfo.getNotes()))
                    .append("</div>");
        }
    }

    private void begin() {
        sb.append("<style>\n" +
                "        #root {\n" +
                "            font-size: 12px;\n" +
                "        }\n" +
                "        .center-text {\n" +
                "            text-align: center;\n" +
                "        }\n" +
                "        .upper {\n" +
                "            text-transform: uppercase;\n" +
                "        }\n" +
                "        .section {\n" +
                "            margin-top: 40px;\n" +
                "        }\n" +
                "        .float-fix {\n" +
                "            height: 0;\n" +
                "            overflow: hidden;\n" +
                "            clear: both;\n" +
                "        }\n" +
                "        .dev-tables table {\n" +
                "            float: left;\n" +
                "            margin-right: 16px;\n" +
                "            margin-bottom: 16px;\n" +
                "        }\n" +
                "        .dev-tables table:last-child {\n" +
                "            margin-right: 0;\n" +
                "        }\n" +
                "        h1,\n" +
                "        h2,\n" +
                "        h3,\n" +
                "        h4 {\n" +
                "            margin: 12px 0;\n" +
                "        }\n" +
                "        table,\n" +
                "        th,\n" +
                "        td {\n" +
                "            border: 1px solid black;\n" +
                "            border-spacing: 0;\n" +
                "            font-size: 11px;\n" +
                "        }\n" +
                "        th,\n" +
                "        td {\n" +
                "            padding: 4px;\n" +
                "        }\n" +
                "    </style>" +
                "<div id='root'>");
    }

    private void end() {
        sb.append("</div>");
    }

    /**
     * Formats filter list.
     *
     * @param f Frame data
     * @return Formatted filter list
     */
    private String formatFilterList(Frame f) {
        StringBuilder builder  = new StringBuilder();
        String filtersStr = f.getFilters();
        if(StringUtil.isBlank(filtersStr)) return "";
        String[] split = filtersStr.split(Frame.FILTER_DELIMITER_REGEX, -1);
        for (String filter: split) {
            if (!StringUtil.isBlank(filter))
                builder.append(Html.escapeHtml(filter)).append("<br/>");
        }
        return builder.toString();
    }

    private static class FrameNote {
        int number;
        String note;
    }

}
