package com.example.simta_mobile.utils;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.example.simta_mobile.R;
import com.google.android.material.button.MaterialButton;

public class SweetAlertUtils {

    public enum AlertType {
        SUCCESS, ERROR, WARNING, INFO
    }

    public interface OnConfirmListener {
        void onConfirm(Dialog dialog);
    }

    public static Dialog show(Context context, AlertType type, String title, String message, String btnText, OnConfirmListener listener) {
        Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_sweet_alert, null);
        dialog.setContentView(view);
        
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            // Set dialog width to match_parent with margin
            dialog.getWindow().setLayout(android.view.ViewGroup.LayoutParams.MATCH_PARENT, android.view.ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        ImageView ivIcon = view.findViewById(R.id.ivIcon);
        TextView tvTitle = view.findViewById(R.id.tvTitle);
        TextView tvMessage = view.findViewById(R.id.tvMessage);
        MaterialButton btnConfirm = view.findViewById(R.id.btnConfirm);

        tvTitle.setText(title);
        tvMessage.setText(message);
        btnConfirm.setText(btnText);

        switch (type) {
            case SUCCESS:
                ivIcon.setImageResource(R.drawable.ic_check_modern);
                ivIcon.setColorFilter(ContextCompat.getColor(context, R.color.success));
                btnConfirm.setBackgroundTintList(ContextCompat.getColorStateList(context, R.color.success));
                break;
            case ERROR:
                ivIcon.setImageResource(R.drawable.ic_close_modern);
                ivIcon.setColorFilter(ContextCompat.getColor(context, R.color.danger));
                btnConfirm.setBackgroundTintList(ContextCompat.getColorStateList(context, R.color.danger));
                break;
            case WARNING:
                ivIcon.setImageResource(R.drawable.ic_info_modern);
                ivIcon.setColorFilter(ContextCompat.getColor(context, R.color.warning));
                btnConfirm.setBackgroundTintList(ContextCompat.getColorStateList(context, R.color.warning));
                btnConfirm.setTextColor(ContextCompat.getColor(context, R.color.black));
                break;
            case INFO:
                ivIcon.setImageResource(R.drawable.ic_info_modern);
                ivIcon.setColorFilter(ContextCompat.getColor(context, R.color.info));
                btnConfirm.setBackgroundTintList(ContextCompat.getColorStateList(context, R.color.info));
                break;
        }

        btnConfirm.setOnClickListener(v -> {
            if (listener != null) {
                listener.onConfirm(dialog);
            } else {
                dialog.dismiss();
            }
        });

        dialog.setCancelable(listener == null); // Only cancelable if it's a simple alert
        dialog.show();
        return dialog;
    }
}
