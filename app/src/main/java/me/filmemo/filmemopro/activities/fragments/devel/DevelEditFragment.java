package me.filmemo.filmemopro.activities.fragments.devel;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.databinding.DataBindingUtil;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.ViewModelProvider;
import androidx.preference.PreferenceManager;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.google.android.material.tabs.TabLayoutMediator;

import java.util.Arrays;
import java.util.List;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.activities.EditDevelopmentActivity;
import me.filmemo.filmemopro.activities.StdExtras;
import me.filmemo.filmemopro.async.DefaultDataSaveTaskListener;
import me.filmemo.filmemopro.databinding.FragmentDevelEditBinding;
import me.filmemo.filmemopro.db.DevelopmentInfo;
import me.filmemo.filmemopro.model.DevelopmentEditViewModel;

/**
 * Edit form for film development information.<br/>
 * Activities that contain this fragment must implement the
 * {@link OnFormSubmitListener} interface
 * to handle interaction events.
 */
public class DevelEditFragment extends Fragment {

    /**
     * This interface must be implemented by activities that contain this
     * fragment to allow an interaction in this fragment to be communicated
     * to the activity and potentially other fragments contained in that
     * activity.
     * <p>
     * See the Android Training lesson <a href=
     * "http://developer.android.com/training/basics/fragments/communicating.html"
     * >Communicating with Other Fragments</a> for more information.
     */
    public interface OnFormSubmitListener {
        void onFormSubmit(DevelopmentInfo object);
    }

    private String filmId;
    private String defaultIso;
    private DevelopmentEditViewModel viewModel;
//    private ViewPager2 viewPager;
    private List<String> titles;
    private OnFormSubmitListener submitListener;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        extractExtra();

        SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(requireActivity());

        viewModel = new ViewModelProvider(this).get(DevelopmentEditViewModel.class);
        viewModel.init(filmId, defaultIso, preferences);
        Resources resources = getResources();
        titles = Arrays.asList(
                resources.getString(R.string.accord_head_development),
                resources.getString(R.string.accord_head_fixing),
                resources.getString(R.string.accord_head_wash),
                resources.getString(R.string.accord_head_agitation)
        );
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState)
    {
        FragmentDevelEditBinding binding = DataBindingUtil
                .inflate(inflater, R.layout.fragment_devel_edit, container, false);
        binding.setLifecycleOwner(getActivity());
        // Set model only when film is loaded.
        // Otherwise spinner selection is not properly populated.
        viewModel.getLiveDevelopmentInfo().observe(getViewLifecycleOwner(), info -> binding.setModel(viewModel));

        binding.viewPager.setAdapter(new PagerAdapter(this));
        new TabLayoutMediator(binding.tabLayout, binding.viewPager,
                (tab, position) -> tab.setText(titles.get(position))
        ).attach();
        binding.saveButton.setOnClickListener(viewObj -> onSave());

        return binding.getRoot();
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof OnFormSubmitListener) {
            submitListener = (OnFormSubmitListener) context;
        } else {
            throw new RuntimeException(context
                    + " must implement OnFormSubmitListener");
        }
    }

    @Override
    public void onDetach() {
        super.onDetach();
        submitListener = null;
    }

    private void extractExtra() {
        if (getActivity() != null) {
            Bundle extras = getActivity().getIntent().getExtras();
            if (extras != null) {
                filmId = getActivity().getIntent().getStringExtra(StdExtras.EXTRA_ID);
                defaultIso = getActivity().getIntent().getStringExtra(EditDevelopmentActivity.EXTRA_DEFAULT_ISO);
            }
        }
    }

    private void onSave() {
        viewModel.save(new DefaultDataSaveTaskListener(getContext()));
        if (submitListener != null) {
            submitListener.onFormSubmit(viewModel.getLiveDevelopmentInfo().getValue());
        }
    }

    public static class PagerAdapter extends FragmentStateAdapter {

        public PagerAdapter(@NonNull FragmentActivity fragmentActivity) {
            super(fragmentActivity);
        }

        public PagerAdapter(@NonNull Fragment fragment) {
            super(fragment);
        }

        public PagerAdapter(@NonNull FragmentManager fragmentManager, @NonNull Lifecycle lifecycle) {
            super(fragmentManager, lifecycle);
        }

        @NonNull
        @Override
        public Fragment createFragment(int position) {
            switch (position) {
                case 0:
                    return new DevelFormFragment();
                case 1:
                    return new DevelFixingFormFragment();
                case 2:
                    return new DevelWashFormFragment();
                case 3:
                    return new DevelAgitationFormFragment();
                default:
                    throw new IllegalStateException("Unexpected position " + position);
            }
        }

        @Override
        public int getItemCount() {
            return 4;
        }
    }

}
