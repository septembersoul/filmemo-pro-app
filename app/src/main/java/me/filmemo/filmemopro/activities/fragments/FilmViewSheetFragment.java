package me.filmemo.filmemopro.activities.fragments;
/*
 * Created by Taras Kortunov on 10.12.2023.
 */

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.databinding.DataBindingUtil;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.databinding.FragmentFilmViewBinding;
import me.filmemo.filmemopro.model.FilmViewModel;

/**
 * Shows film roll information.
 */
public class FilmViewSheetFragment extends BottomSheetDialogFragment {

    public static final String ARG_ID = "id";

    private FilmViewModel model;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState)
    {
        FragmentFilmViewBinding binding = DataBindingUtil.inflate(getLayoutInflater(), R.layout.fragment_film_view, container, true);
        binding.setLifecycleOwner(this);

        model = new ViewModelProvider(this).get(FilmViewModel.class);
        var args = getArguments();
        if (args != null) {
            var filmId = args.getString(ARG_ID);
            model.setFilmId(filmId);
            model.getLiveFilm().observe(this, filmRoll -> model.onFilmLoaded());
        }
        binding.setModel(model);
        return binding.getRoot();
    }

}
