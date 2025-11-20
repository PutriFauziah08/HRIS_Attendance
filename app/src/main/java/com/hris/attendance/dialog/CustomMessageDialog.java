package com.hris.attendance.dialog;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;

import com.hris.attendance.R;

public class CustomMessageDialog {

    private AlertDialog dialog;
    private Context context;
    private OnCloseListener onCloseListener; // ✅ Tambahkan listener

    // Interface untuk callback close
    public interface OnCloseListener {
        void onClose();
    }

    // Konstruktor biasa (tanpa listener)
    public CustomMessageDialog(Context context, String message) {
        this.context = context;
        initDialog(message);
    }

    // Konstruktor dengan listener
    public CustomMessageDialog(Context context, String message, OnCloseListener listener) {
        this.context = context;
        this.onCloseListener = listener;
        initDialog(message);
    }

    private void initDialog(String message) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        LayoutInflater inflater = LayoutInflater.from(context);
        View view = inflater.inflate(R.layout.custom_message_dialog, null);

        TextView tvMessage = view.findViewById(R.id.tvMessage);
        ImageButton btnClose = view.findViewById(R.id.btnCancel);

        tvMessage.setText(message);

        btnClose.setOnClickListener(v -> {
            dialog.dismiss();
            if (onCloseListener != null) {
                onCloseListener.onClose();
            }
        });

        builder.setView(view);
        builder.setCancelable(false);
        dialog = builder.create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            dialog.getWindow().setGravity(android.view.Gravity.CENTER);
        }
    }

    public void show() {
        if (dialog != null && !dialog.isShowing()) {
            dialog.show();
        }
    }

    public void hide() {
        if (dialog != null && dialog.isShowing()) {
            dialog.dismiss();
        }
    }
}
