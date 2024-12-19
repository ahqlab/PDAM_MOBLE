package com.wooti.tech.dialog;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;

import androidx.appcompat.app.AppCompatDialog;
import androidx.databinding.DataBindingUtil;

import com.wooti.tech.R;
import com.wooti.tech.databinding.CameraDialogBinding;

public class CameraDialog extends AppCompatDialog {

    private CameraDialogBinding binding;

    private Context context;

    public CameraDialog(Context context) {
        super(context);
        this.context = context;
    }

    public CameraDialog(Context context, int theme) {
        super(context, theme);
    }

    protected CameraDialog(Context context, boolean cancelable, OnCancelListener cancelListener) {
        super(context, cancelable, cancelListener);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = DataBindingUtil.inflate(LayoutInflater.from(context), R.layout.camera_dialog,  null, false);
        binding.setActivity(this);
        setContentView(binding.getRoot());
       // getSiteLocalIpAddress();
        //전시회 2호기 wooricam2
        binding.videoWebview.loadUrl("http://192.168.214.112:81/stream");
        //전시회 3호기 wooricam
        //binding.videoWebview.loadUrl("http://192.168.208.112" +
        //        ":81/stream");

    }



    @Override
    protected void onStart() {
        super.onStart();

    }


}
