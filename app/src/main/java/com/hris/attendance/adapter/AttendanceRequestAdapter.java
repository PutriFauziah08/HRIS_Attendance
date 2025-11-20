package com.hris.attendance.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.hris.attendance.R;
import com.hris.attendance.model.AttendanceHistoryData;
import com.hris.attendance.model.AttendanceRequestData;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class AttendanceRequestAdapter extends RecyclerView.Adapter<AttendanceRequestAdapter.ViewHolder> {
    private List<AttendanceRequestData.RequestItem> items;
    private Context context;
    private OnItemClickListener listener;
    private int selectedPosition = RecyclerView.NO_POSITION;

    public interface OnItemClickListener {
        void onItemClick(AttendanceRequestData.RequestItem item);
    }
    public AttendanceRequestAdapter(Context context, List<AttendanceRequestData.RequestItem> items, OnItemClickListener listener) {
        this.context = context;
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.request_list_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AttendanceRequestData.RequestItem item = items.get(position);

        holder.layoutItem.setBackground(ContextCompat.getDrawable(context, R.drawable.bg_card_item_shadow));

        try {
            SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault());
            inputFormat.setTimeZone(TimeZone.getTimeZone("UTC"));

            Date date = inputFormat.parse(item.getCreated_at());
            Date startDate = inputFormat.parse(item.getStart_date());
            Date endDate = inputFormat.parse(item.getEnd_date());
            SimpleDateFormat outputFormat = new SimpleDateFormat("EEE, dd MMM yyyy", new Locale("id", "ID"));

            holder.tvDate.setText(date != null ? outputFormat.format(date) : "-");
            holder.tvTypeRequest.setText(item.getRequest_type().toUpperCase());
            holder.tvStatusRequest.setText(item.getStatus().toUpperCase());
            holder.tvDescRequest.setText(item.getDescription());
            holder.tvRangeTime.setText(outputFormat.format(startDate) + " - " + outputFormat.format(endDate));

        } catch (Exception e) {
            e.printStackTrace();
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
        TextView tvDate, tvRangeTime, tvTypeRequest, tvDescRequest, tvStatusRequest;

        LinearLayout layoutItem, layoutRequestLog;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDate = itemView.findViewById(R.id.tvitem_date);
            tvTypeRequest = itemView.findViewById(R.id.tvitem_typeRequest);
            tvDescRequest = itemView.findViewById(R.id.tvitem_descRequest);
            tvStatusRequest = itemView.findViewById(R.id.tvitem_statusRequest);
            tvRangeTime = itemView.findViewById(R.id.tvitem_rangedate);

            layoutItem = itemView.findViewById(R.id.layoutItem);
            layoutRequestLog = itemView.findViewById(R.id.layoutRequestLog);


        }
    }
}
