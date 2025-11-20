package com.hris.attendance.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.hris.attendance.R;
import com.hris.attendance.model.AttendanceHistoryData;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class AttendanceHistoryAdapter extends RecyclerView.Adapter<AttendanceHistoryAdapter.ViewHolder> {
    private List<AttendanceHistoryData.AttendanceItem> items;
    private Context context;
    private OnItemClickListener listener;
    private int selectedPosition = RecyclerView.NO_POSITION;

    public interface OnItemClickListener {
        void onItemClick(AttendanceHistoryData.AttendanceItem item);
    }
    public AttendanceHistoryAdapter(Context context, List<AttendanceHistoryData.AttendanceItem> items, OnItemClickListener listener) {
        this.context = context;
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.history_list_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AttendanceHistoryData.AttendanceItem item = items.get(position);

        holder.layoutItem.setBackground(ContextCompat.getDrawable(context, R.drawable.bg_card_item_shadow));

        try {
            // format ISO 8601 dari server
            SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault());
            inputFormat.setTimeZone(TimeZone.getTimeZone("UTC"));

            Date date = inputFormat.parse(item.getWork_date());
            Date start = inputFormat.parse(item.getStart_time());
            Date end = null;
            if (item.getEnd_time() != null) {
                end = inputFormat.parse(item.getEnd_time());
            }

            SimpleDateFormat outputFormat = new SimpleDateFormat("EEE, dd MMM yyyy", new Locale("id", "ID"));
            SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm a", Locale.getDefault());
            outputFormat.setTimeZone(TimeZone.getDefault());
            timeFormat.setTimeZone(TimeZone.getDefault());

            holder.tvDate.setText(date != null ? outputFormat.format(date) : "-");
            holder.tvStartTime.setText(start != null ? timeFormat.format(start) : "-");
            holder.tvEndTime.setText(end != null ? timeFormat.format(end) : "-");

        } catch (Exception e) {
            e.printStackTrace();
            holder.tvDate.setText(item.getWork_date());
            holder.tvStartTime.setText(item.getStart_time());
            holder.tvEndTime.setText(item.getEnd_time());
        }


        holder.layoutItem.setOnClickListener(v -> {
            int previousPosition = selectedPosition;
            selectedPosition = holder.getAdapterPosition();
            notifyItemChanged(previousPosition);
            notifyItemChanged(selectedPosition);

            if (listener != null) {
                listener.onItemClick(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvDate, tvStartTime, tvEndTime;

        LinearLayout layoutItem;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDate = itemView.findViewById(R.id.tvitem_date);
            tvStartTime = itemView.findViewById(R.id.tv_item_time_start);
            tvEndTime = itemView.findViewById(R.id.tv_item_time_end);

            layoutItem = itemView.findViewById(R.id.layoutItem);

        }
    }
}
