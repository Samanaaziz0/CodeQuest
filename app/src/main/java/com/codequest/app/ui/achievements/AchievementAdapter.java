package com.codequest.app.ui.achievements;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.codequest.app.R;
import com.codequest.app.databinding.ItemAchievementBinding;
import com.codequest.app.models.Achievements;

import java.text.DateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class AchievementAdapter extends RecyclerView.Adapter<AchievementAdapter.VH> {
    private Map<String, Long> unlocked = new HashMap<>();

    public void submit(Map<String, Long> unlockedAt) {
        unlocked = unlockedAt;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(ItemAchievementBinding.inflate(LayoutInflater.from(p.getContext()), p, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        Achievements.Def d = Achievements.ALL.get(pos);
        Long at = unlocked.get(d.code);
        ItemAchievementBinding b = h.b;
        b.tvBadge.setText(d.badge);
        b.tvTitle.setText(d.title);
        b.tvDesc.setText(d.description);
        b.getRoot().setAlpha(at == null ? 0.55f : 1f);
        b.tvBadge.setAlpha(at == null ? 0.4f : 1f);
        if (at != null) {
            b.tvStatus.setText("Unlocked " + DateFormat.getDateInstance(DateFormat.MEDIUM).format(new Date(at)));
            b.tvStatus.setTextColor(ContextCompat.getColor(b.getRoot().getContext(), R.color.cq_success));
        } else {
            b.tvStatus.setText("\uD83D\uDD12 Locked");
            b.tvStatus.setTextColor(ContextCompat.getColor(b.getRoot().getContext(), R.color.cq_locked));
        }
    }

    @Override
    public int getItemCount() { return Achievements.ALL.size(); }

    static class VH extends RecyclerView.ViewHolder {
        final ItemAchievementBinding b;
        VH(ItemAchievementBinding b) { super(b.getRoot()); this.b = b; }
    }
}
