package com.codequest.app.ui.leaderboard;

import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.codequest.app.databinding.ItemLeaderboardBinding;

import java.util.ArrayList;
import java.util.List;

public class LeaderboardAdapter extends RecyclerView.Adapter<LeaderboardAdapter.VH> {

    public static class Row {
        public final String uid, name;
        public final long xp;
        public Row(String uid, String name, long xp) { this.uid = uid; this.name = name; this.xp = xp; }
    }

    private final List<Row> rows = new ArrayList<>();
    private String myUid = "";

    public void submit(List<Row> r, String myUid) {
        rows.clear();
        rows.addAll(r);
        this.myUid = myUid;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(ItemLeaderboardBinding.inflate(LayoutInflater.from(p.getContext()), p, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        Row r = rows.get(pos);
        String medal = pos == 0 ? "\uD83E\uDD47" : pos == 1 ? "\uD83E\uDD48" : pos == 2 ? "\uD83E\uDD49" : "#" + (pos + 1);
        boolean me = r.uid.equals(myUid);
        h.b.tvRank.setText(medal);
        h.b.tvName.setText(r.name + (me ? " (you)" : ""));
        h.b.tvName.setTypeface(null, me ? Typeface.BOLD : Typeface.NORMAL);
        h.b.tvXp.setText(String.format("%,d XP", r.xp));
    }

    @Override
    public int getItemCount() { return rows.size(); }

    static class VH extends RecyclerView.ViewHolder {
        final ItemLeaderboardBinding b;
        VH(ItemLeaderboardBinding b) { super(b.getRoot()); this.b = b; }
    }
}
