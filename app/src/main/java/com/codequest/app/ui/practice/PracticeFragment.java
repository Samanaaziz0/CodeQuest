package com.codequest.app.ui.practice;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.codequest.app.R;
import com.codequest.app.databinding.FragmentPracticeBinding;
import com.codequest.app.models.Languages;
import com.codequest.app.viewmodel.PracticeViewModel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PracticeFragment extends Fragment {
    private FragmentPracticeBinding b;
    private PracticeViewModel vm;
    private final Map<String, String> drafts = new HashMap<>();
    private int currentIndex = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        b = FragmentPracticeBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        vm = new ViewModelProvider(this).get(PracticeViewModel.class);
        List<String> names = new ArrayList<>();
        for (Languages.Info i : Languages.ALL) names.add(i.badge + " " + i.name);
        b.spinnerLang.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, names));
        b.etCode.setText(Languages.ALL.get(0).sample);

        b.spinnerLang.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View v, int pos, long id) {
                if (pos == currentIndex) return;
                drafts.put(Languages.ALL.get(currentIndex).id, b.etCode.getText().toString());
                currentIndex = pos;
                Languages.Info next = Languages.ALL.get(pos);
                String draft = drafts.get(next.id);
                b.etCode.setText(draft != null ? draft : next.sample);
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        b.btnRun.setOnClickListener(v -> {
            InputMethodManager imm = (InputMethodManager) requireContext().getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
            vm.run(Languages.ALL.get(b.spinnerLang.getSelectedItemPosition()), b.etCode.getText().toString());
        });
        b.btnClear.setOnClickListener(v -> b.etCode.setText(""));
        b.btnReset.setOnClickListener(v ->
                b.etCode.setText(Languages.ALL.get(b.spinnerLang.getSelectedItemPosition()).sample));

        vm.result.observe(getViewLifecycleOwner(), r -> {
            if (r == null || b == null) return;
            b.progressRun.setVisibility(r.state == PracticeViewModel.State.LOADING ? View.VISIBLE : View.INVISIBLE);
            b.btnRun.setEnabled(r.state != PracticeViewModel.State.LOADING);
            if (r.state == PracticeViewModel.State.IDLE) return;
            int color;
            switch (r.state) {
                case SUCCESS: color = R.color.cq_success; break;
                case COMPILE_ERROR: case RUNTIME_ERROR: case ERROR: color = R.color.cq_error; break;
                case OFFLINE: color = R.color.cq_secondary; break;
                default: color = R.color.cq_text;
            }
            b.tvStatus.setTextColor(ContextCompat.getColor(requireContext(), color));
            b.tvStatus.setText(r.title);
            b.tvOutput.setText(r.text);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        b = null;
    }
}
