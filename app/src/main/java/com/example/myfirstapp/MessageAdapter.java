package com.example.myfirstapp;

import android.content.Context;
import android.text.format.DateUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * MessageAdapter - Handles displaying messages in RecyclerView
 * Manages item clicks and multi-select functionality
 */
public class MessageAdapter extends RecyclerView.Adapter<MessageAdapter.MessageViewHolder> {

    private Context context;
    private List<Message> messageList;
    private OnItemClickListener listener;
    private boolean isMultiSelectMode = false;

    public interface OnItemClickListener {
        void onItemClick(Message message);
        void onItemLongClick(Message message);
    }

    public MessageAdapter(Context context, List<Message> messageList) {
        this.context = context;
        this.messageList = messageList;
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public MessageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_message, parent, false);
        return new MessageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MessageViewHolder holder, int position) {
        Message message = messageList.get(position);

        // Set message data
        holder.textTitle.setText(message.getTitle());
        holder.textContent.setText(message.getContent());

        // Format timestamp as relative time (2 hours ago)
        CharSequence relativeTime = DateUtils.getRelativeTimeSpanString(
                message.getTimestamp(),
                System.currentTimeMillis(),
                DateUtils.MINUTE_IN_MILLIS);
        holder.textTimestamp.setText(relativeTime);

        // Show image indicator if message has an image
        if (message.getImagePath() != null && !message.getImagePath().isEmpty()) {
            holder.imageIndicator.setVisibility(View.VISIBLE);
        } else {
            holder.imageIndicator.setVisibility(View.GONE);
        }

        // Handle multi-select mode
        if (isMultiSelectMode) {
            holder.checkBox.setVisibility(View.VISIBLE);
            holder.checkBox.setChecked(message.isSelected());
        } else {
            holder.checkBox.setVisibility(View.GONE);
        }

        // Click listeners
        holder.itemView.setOnClickListener(v -> {
            if (isMultiSelectMode) {
                // Toggle selection in multi-select mode
                message.setSelected(!message.isSelected());
                holder.checkBox.setChecked(message.isSelected());
            } else if (listener != null) {
                listener.onItemClick(message);
            }
        });

        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) {
                listener.onItemLongClick(message);
            }
            return true;
        });

        holder.checkBox.setOnClickListener(v -> {
            message.setSelected(holder.checkBox.isChecked());
        });
    }

    @Override
    public int getItemCount() {
        return messageList.size();
    }

    /**
     * Enable or disable multi-select mode
     */
    public void setMultiSelectMode(boolean enabled) {
        isMultiSelectMode = enabled;
        notifyDataSetChanged();
    }

    /**
     * Clear all selections
     */
    public void clearSelections() {
        for (Message message : messageList) {
            message.setSelected(false);
        }
        notifyDataSetChanged();
    }

    /**
     * Select all messages
     */
    public void selectAll() {
        for (Message message : messageList) {
            message.setSelected(true);
        }
        notifyDataSetChanged();
    }

    /**
     * ViewHolder class - holds references to views for each item
     */
    static class MessageViewHolder extends RecyclerView.ViewHolder {
        TextView textTitle, textContent, textTimestamp;
        ImageView imageIndicator;
        CheckBox checkBox;

        public MessageViewHolder(@NonNull View itemView) {
            super(itemView);
            textTitle = itemView.findViewById(R.id.textTitle);
            textContent = itemView.findViewById(R.id.textContent);
            textTimestamp = itemView.findViewById(R.id.textTimestamp);
            imageIndicator = itemView.findViewById(R.id.imageIndicator);
            checkBox = itemView.findViewById(R.id.checkBox);
        }
    }
}