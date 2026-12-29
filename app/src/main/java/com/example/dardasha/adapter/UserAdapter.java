package com.example.dardasha.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dardasha.R;
import com.example.dardasha.activity.MessageActivity;
import com.example.dardasha.model.ChatSummary;
import com.example.dardasha.model.User;
import com.example.dardasha.util.Ui;

import java.util.ArrayList;
import java.util.List;

/* قائمة مستخدمين. نستعملها في المحادثات (مع آخر رسالة) وفي الأشخاص (مع الحالة). */
public class UserAdapter extends RecyclerView.Adapter<UserAdapter.Holder> {

    // سطر واحد. chat يكون null في قائمة الأشخاص
    public static class Row {
        final User user;
        final ChatSummary chat;

        public Row(User user, ChatSummary chat) {
            this.user = user;
            this.chat = chat;
        }
    }

    private List<Row> rows = new ArrayList<>();

    public void show(List<Row> rows) {
        this.rows = rows;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_user, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        Row row = rows.get(position);
        holder.avatar.setText(Ui.initial(row.user.getUsername()));
        holder.name.setText(row.user.getUsername());

        boolean hasUnread = row.chat != null && row.chat.getUnread() > 0;
        holder.subtitle.setText(row.chat == null ? row.user.getStatus() : row.chat.getLastMessage());
        holder.time.setText(row.chat == null ? "" : Ui.time(row.chat.getTimestamp()));
        holder.unread.setVisibility(hasUnread ? View.VISIBLE : View.GONE);
        if (hasUnread) holder.unread.setText(String.valueOf(row.chat.getUnread()));

        holder.itemView.setOnClickListener(v ->
                v.getContext().startActivity(MessageActivity.intent(v.getContext(), row.user)));
    }

    @Override
    public int getItemCount() {
        return rows.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView avatar;
        final TextView name;
        final TextView subtitle;
        final TextView time;
        final TextView unread;

        Holder(@NonNull View view) {
            super(view);
            avatar = view.findViewById(R.id.avatar);
            name = view.findViewById(R.id.userName);
            subtitle = view.findViewById(R.id.userSubtitle);
            time = view.findViewById(R.id.userTime);
            unread = view.findViewById(R.id.userUnread);
        }
    }
}
