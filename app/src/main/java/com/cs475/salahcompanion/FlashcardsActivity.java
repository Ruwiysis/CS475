package com.cs475.salahcompanion;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;

public class FlashcardsActivity extends AppCompatActivity
        implements AddFlashcardDialogFragment.Listener {

    private DatabaseHelper db;
    private FlashcardAdapter adapter;
    private SearchView searchView;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_flashcards);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = new DatabaseHelper(this);
        tvEmpty = findViewById(R.id.tvEmptyFlashcards);
        searchView = findViewById(R.id.searchFlashcards);

        RecyclerView rv = findViewById(R.id.rvFlashcards);
        rv.setLayoutManager(new LinearLayoutManager(this));

        // SELECT ALL: load every flashcard from SQLite
        adapter = new FlashcardAdapter(db.getAllFlashcards(), this::confirmDelete);
        rv.setAdapter(adapter);

        // SEARCH
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                if (filter(query).isEmpty()) {
                    Toast.makeText(FlashcardsActivity.this,
                            getString(R.string.flash_no_results_for, query.trim()),
                            Toast.LENGTH_SHORT).show();
                }
                searchView.clearFocus();
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filter(newText);
                return true;
            }
        });

        // INSERT: the + button opens the input dialog
        FloatingActionButton fab = findViewById(R.id.fabAddFlashcard);
        fab.setOnClickListener(v -> new AddFlashcardDialogFragment()
                .show(getSupportFragmentManager(), "add_flashcard"));

        refresh();
    }

    /** Reloads the list using whatever is currently typed in the search box. */
    private void refresh() {
        filter(searchView.getQuery().toString());
    }

    private ArrayList<Flashcard> filter(String text) {
        String q = text == null ? "" : text.trim();
        ArrayList<Flashcard> result = q.isEmpty() ? db.getAllFlashcards() : db.searchFlashcards(q);
        adapter.updateList(result);
        tvEmpty.setVisibility(result.isEmpty() ? View.VISIBLE : View.GONE);
        return result;
    }

    // Called by AddFlashcardDialogFragment after the fields were validated
    @Override
    public void onFlashcardAdded(String arabic, String translit, String meaning, String category) {
        boolean ok = db.insertFlashcard(arabic, translit, meaning, category, true);
        Toast.makeText(this, ok ? R.string.flash_added : R.string.flash_add_failed,
                Toast.LENGTH_SHORT).show();
        refresh();
    }

    // DELETE: long-press a card, then confirm
    private void confirmDelete(Flashcard card) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.flash_delete_title)
                .setMessage(R.string.flash_delete_msg)
                .setNegativeButton(R.string.flash_btn_cancel, null)
                .setPositiveButton(R.string.flash_btn_delete, (d, w) -> {
                    boolean ok = db.deleteFlashcard(card.getId());
                    Toast.makeText(this, ok ? R.string.flash_deleted : R.string.flash_delete_failed,
                            Toast.LENGTH_SHORT).show();
                    refresh();
                })
                .show();
    }
}
