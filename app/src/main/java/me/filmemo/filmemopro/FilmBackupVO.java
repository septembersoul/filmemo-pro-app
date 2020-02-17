package me.filmemo.filmemopro;

import java.util.List;

import me.filmemo.filmemopro.db.FilmRoll;
import me.filmemo.filmemopro.db.Frame;

public class FilmBackupVO {

    private FilmRoll film;
    private List<Frame> frames;

    public FilmBackupVO() {

    }

    public FilmRoll getFilm() {
        return film;
    }

    public void setFilm(FilmRoll film) {
        this.film = film;
    }

    public List<Frame> getFrames() {
        return frames;
    }

    public void setFrames(List<Frame> frames) {
        this.frames = frames;
    }
}
