package com.cs475.salahcompanion;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

public class AddFlashcardDialogFragment extends DialogFragment {

    public interface Listener {
        void onFlashcardAdded(String arabic, String translit, String meaning, String category);
    }

    private EditText etArabic, etTranslit, etMeaning;
    private Spinner spCategory;

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        View view = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_add_flashcard, null);

        etArabic = view.findViewById(R.id.etFlashArabic);
        etTranslit = view.findViewById(R.id.etFlashTranslit);
        etMeaning = view.findViewById(R.id.etFlashMeaning);
        spCategory = view.findViewById(R.id.spFlashCategory);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(requireContext(),
                R.array.flash_categories, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(adapter);

        return new AlertDialog.Builder(requireContext())
                .setTitle(R.string.flash_add_title)
                .setView(view)
                .setPositiveButton(R.string.flash_btn_save, null)   // set in onStart so it can stay open
                .setNegativeButton(R.string.flash_btn_cancel, null)
                .create();
    }

    @Override
    public void onStart() {
        super.onStart();
        AlertDialog dialog = (AlertDialog) getDialog();
        if (dialog == null) return;

        // Override the default behaviour: do not close the dialog when validation fails
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String arabic = etArabic.getText().toString().trim();
            String translit = etTranslit.getText().toString().trim();
            String meaning = etMeaning.getText().toString().trim();

            boolean valid = true;
            if (arabic.isEmpty()) {
                etArabic.setError(getString(R.string.flash_required));
                valid = false;
            }
            if (translit.isEmpty()) {
                etTranslit.setError(getString(R.string.flash_required));
                valid = false;
            }
            if (meaning.isEmpty()) {
                etMeaning.setError(getString(R.string.flash_required));
                valid = false;
            }
            if (!valid) {
                Toast.makeText(requireContext(), R.string.flash_fill_all, Toast.LENGTH_SHORT).show();
                return;
            }

            String category = spCategory.getSelectedItem().toString();
            if (getActivity() instanceof Listener) {
                ((Listener) getActivity()).onFlashcardAdded(arabic, translit, meaning, category);
            }
            dismiss();
        });
    }
}
