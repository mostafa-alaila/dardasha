package com.example.dardasha.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dardasha.R;
import com.example.dardasha.model.Message;
import com.example.dardasha.util.Ui;

import java.util.ArrayList;
import java.util.List;

/* فقاعات الرسائل: رسائلي في جهة، ورسائل الطرف الآخر في الجهة الأخرى. */
public class MessageAdapter extends RecyclerView.Adapter<MessageAdapter.Holder> {

    private static final int TYPE_RECEIVED = 0;
    private static final int TYPE_SENT = 1;

    private final String myUid;
    private List<Message> messages = new ArrayList<>();

    public MessageAdapter(String myUid) {
        this.myUid = myUid;
    }

    public void show(List<Message> messages) {
        this.messages = messages;
        notifyDataSetChanged();
    }

    @Override
    public int getItemViewType(int position) {
        return myUid.equals(messages.get(position).getSender()) ? TYPE_SENT : TYPE_RECEIVED;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layout = viewType == TYPE_SENT
                ? R.layout.item_message_sent : R.layout.item_message_received;
        return new Holder(LayoutInflater.from(parent.getContext()).inflate(layout, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        Message message = messages.get(position);
        holder.text.setText(message.getText());
        holder.time.setText(Ui.time(message.getTimestamp()));
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView text;
        final TextView time;

        Holder(@NonNull View view) {
            super(view);
            text = view.findViewById(R.id.messageText);
            time = view.findViewById(R.id.messageTime);
        }
    }
}
