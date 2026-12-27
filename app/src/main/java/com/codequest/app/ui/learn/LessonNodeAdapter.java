package com.codequest.app.ui.learn;

import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.codequest.app.R;
import com.codequest.app.data.entities.LessonEntity;
import com.codequest.app.databinding.ItemLessonNodeBinding;

import java.util.ArrayList;
import java.util.List;

/** Duolingo-style path: numbered nodes that are done, current or locked. */
public class LessonNodeAdapter extends RecyclerView.Adapter<LessonNodeAdapter.VH> {

    public static final int DONE = 0, CURRENT = 1, LOCKED = 2;

    public static class Node {
        public final LessonEntity lesson;
        public final int state;
        public final int bestPercent;
        public Node(LessonEntity lesson, int state, int bestPercent) {
            this.lesson = lesson; this.state = state; this.bestPercent = bestPercent;
        }
    }

    public interface Listener { void onClick(Node node); }

    private final List<Node> items = new ArrayList<>();
    private final Listener listener;

    public LessonNodeAdapter(Listener listener) { this.listener = listener; }

    public void submit(List<Node> nodes) {
        items.clear();
        items.addAll(nodes);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(ItemLessonNodeBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Node n = items.get(position);
        ItemLessonNodeBinding b = h.b;
        int color;
        String label;
        String subtitle;
        switch (n.state) {
            case DONE:
                color = ContextCompat.getColor(b.getRoot().getContext(), R.color.cq_success);
                label = "\u2713";
                subtitle = "Completed \u00B7 best " + n.bestPercent + "%";
                break;
            case CURRENT:
                color = ContextCompat.getColor(b.getRoot().getContext(), R.color.cq_primary);
                label = String.valueOf(n.lesson.orderIndex);
                subtitle = n.bestPercent > 0 ? "In progress \u00B7 best " + n.bestPercent + "%" : "Start here";
                break;
            default:
                color = ContextCompat.getColor(b.getRoot().getContext(), R.color.cq_locked);
                label = "\uD83D\uDD12";
                subtitle = "Locked \u2014 finish the previous lesson";
        }
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(color);
        b.tvNode.setBackground(circle);
        b.tvNode.setText(label);
        b.tvTitle.setText(n.lesson.title);
        b.tvSubtitle.setText(subtitle);
        b.connector.setVisibility(position == 0 ? View.GONE : View.VISIBLE);
        b.card.setStrokeWidth(n.state == CURRENT ? 4 : 0);
        b.card.setStrokeColor(color);
        float dp = b.getRoot().getResources().getDisplayMetrics().density;
        b.card.setTranslationX((position % 2 == 0 ? 0 : 24) * dp);
        b.card.setAlpha(n.state == LOCKED ? 0.6f : 1f);
        b.card.setOnClickListener(v -> listener.onClick(n));

        // item entrance animation
        b.getRoot().setAlpha(0f);
        b.getRoot().animate().alpha(1f).setStartDelay(position * 40L).setDuration(250).start();
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        final ItemLessonNodeBinding b;
        VH(ItemLessonNodeBinding b) { super(b.getRoot()); this.b = b; }
    }
}
