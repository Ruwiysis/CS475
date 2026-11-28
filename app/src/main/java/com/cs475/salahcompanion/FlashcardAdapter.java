package com.cs475.salahcompanion;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.HashSet;

public class FlashcardAdapter extends RecyclerView.Adapter<FlashcardAdapter.ViewHolder> {

    public interface OnFlashcardLongClickListener {
        void onFlashcardLongClick(Flashcard card);
    }

    private ArrayList<Flashcard> cards;
    private final OnFlashcardLongClickListener listener;
    // ids of the cards currently showing their back side
    private final HashSet<Integer> flipped = new HashSet<>();

    public FlashcardAdapter(ArrayList<Flashcard> cards, OnFlashcardLongClickListener listener) {
        this.cards = cards;
        this.listener = listener;
    }

    public void updateList(ArrayList<Flashcard> newList) {
        this.cards = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_flashcard, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Flashcard card = cards.get(position);

        // Tag first, so an animation that was running for an older card does nothing
        holder.itemView.setTag(card.getId());
        holder.card.animate().cancel();
        holder.card.setRotationY(0f);

        holder.tvFront.setText(card.getArabicText());
        holder.tvCategory.setText(card.getCategory());
        holder.tvBackTranslit.setText(card.getTransliteration());
        holder.tvBackMeaning.setText(card.getMeaning());

        boolean showBack = flipped.contains(card.getId());
        holder.layoutFront.setVisibility(showBack ? View.GONE : View.VISIBLE);
        holder.layoutBack.setVisibility(showBack ? View.VISIBLE : View.GONE);

        holder.itemView.setOnClickListener(v -> flip(holder, card));
        holder.itemView.setOnLongClickListener(v -> {
            listener.onFlashcardLongClick(card);
            return true;
        });
    }

    private void flip(ViewHolder holder, Flashcard card) {
        final int id = card.getId();
        final boolean showBack = !flipped.contains(id);

        holder.card.animate().rotationY(90f).setDuration(150).withEndAction(() -> {
            Object tag = holder.itemView.getTag();
            if (tag == null || (Integer) tag != id) return;   // holder was reused for another card

            if (showBack) flipped.add(id); else flipped.remove(id);
            holder.layoutFront.setVisibility(showBack ? View.GONE : View.VISIBLE);
            holder.layoutBack.setVisibility(showBack ? View.VISIBLE : View.GONE);
            holder.card.setRotationY(-90f);
            holder.card.animate().rotationY(0f).setDuration(150).start();
        }).start();
    }

    @Override
    public int getItemCount() {
        return cards.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView card;
        View layoutFront, layoutBack;
        TextView tvFront, tvCategory, tvBackTranslit, tvBackMeaning;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            card = itemView.findViewById(R.id.cardFlashcard);
            layoutFront = itemView.findViewById(R.id.layoutFront);
            layoutBack = itemView.findViewById(R.id.layoutBack);
            tvFront = itemView.findViewById(R.id.tvFlashFront);
            tvCategory = itemView.findViewById(R.id.tvFlashCategory);
            tvBackTranslit = itemView.findViewById(R.id.tvFlashBackTranslit);
            tvBackMeaning = itemView.findViewById(R.id.tvFlashBackMeaning);
        }
    }
}
