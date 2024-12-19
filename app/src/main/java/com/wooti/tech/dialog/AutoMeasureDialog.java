package com.wooti.tech.dialog;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.FloatRange;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDialog;
import androidx.databinding.DataBindingUtil;

import com.wooti.tech.R;
import com.wooti.tech.databinding.AutoMeasureDialogBinding;

import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadPoolExecutor;

public class AutoMeasureDialog extends AppCompatDialog {

    private AutoMeasureDialogBinding binding;

    private Context context;

    private int millisInFuture = 0;

    private int countDownInterval = 0;

    private boolean isTotalPlay = false;

    private boolean isPlay = false;


    private CustomCountDownTimer customCountDownTimer;

    private AutoMeasureDialogIn autoMeasureDialogIn;

    ExecutorService executorService;

    AutoMeasureProcess autoMeasureProcess;

    UUID loopUUID;
    
    public AutoMeasureDialog(@NonNull Context context, int themeResId) {
        super(context, themeResId);
    }

    protected AutoMeasureDialog(@NonNull Context context, boolean cancelable, @Nullable OnCancelListener cancelListener) {
        super(context, cancelable, cancelListener);
    }

    public AutoMeasureDialog(@NonNull Context context, AutoMeasureDialogIn autoMeasureDialogIn) {
        super(context);
        this.context = context;
        this.autoMeasureDialogIn = autoMeasureDialogIn;
    }

    public AutoMeasureDialog(@NonNull Context context, AutoMeasureDialogIn autoMeasureDialogIn, int millisInFuture, int countDownInterval) {
        super(context);
        this.context = context;
        this.autoMeasureDialogIn = autoMeasureDialogIn;
        this.millisInFuture = millisInFuture;
        this.countDownInterval = countDownInterval;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = DataBindingUtil.inflate(LayoutInflater.from(context), R.layout.auto_measure_dialog,  null, false);
        binding.setActivity(this);
        setContentView(binding.getRoot());
        autoMeasureProcess = new AutoMeasureProcess();
        executorService = Executors.newFixedThreadPool(1);
        //onStart();
        //positive
        //negative
    }


    public void onStart(){
        if(!isPlay){
            try {
                executorService.execute(autoMeasureProcess);
            }catch (Exception e){
                Toast.makeText(getContext(), "에러가 발생했습니다.", Toast.LENGTH_SHORT).show();
            }

        }
    }
//    public void onClose(){
//        millisInFuture = 0;
//        synchronized(executorService){
//            executorService.notify();
//        }
//        dismiss();
//    }

//    public void onClose(View view){
//        millisInFuture = 0;
//        synchronized(executorService){
//            executorService.notify();
//        }
//        dismiss();
//    }

    public void onStop(View view){
        millisInFuture = 0;
        synchronized(executorService){
            executorService.notify();
        }
        dismiss();
        autoMeasureDialogIn.stopReceiver();
    }


    public void onMeasureStop(View view){
        synchronized(executorService){
            executorService.notify();
        }
    }

    public void onMeasureStopCallOfOutside(){
        synchronized(executorService){
            executorService.notify();
        }
    }


    public Message makeStringToMessage(String key, String value){
        Message message = commonMeasureHandler.obtainMessage();
        Bundle bundle = new Bundle();
        bundle.putString(key, value);
        message.setData(bundle);
        return message;
    }


    public SpannableString getBigText(@FloatRange(from = 0) float proportion, String message, int color) {
        SpannableString  spannableString = new SpannableString(message);
        spannableString.setSpan(new RelativeSizeSpan(proportion), 0, spannableString.length(), 0);
        spannableString.setSpan(new ForegroundColorSpan(color), 0, spannableString.length(), 0);
        return spannableString;
    }

    Handler commonMeasureHandler = new Handler() {
        @Override
        public void handleMessage(Message msg) {
            Bundle bundle = msg.getData();
            String text = bundle.getString("message");
            if(text.indexOf("MeasureIng") != -1){
                binding.userCommandCountMessage.setText(getBigText(3f, text.split("_")[1] + "회", getContext().getResources().getColor(R.color.colorRed)));
                binding.userCommandMessage.setText(getBigText(3f, "측정중.......", getContext().getResources().getColor(R.color.colorRed)));
            }else if(text.equals("Start")){

            }else if(text.equals("End")){
                binding.userCommandMessage.setText(getBigText(3f , "시작하세요", getContext().getResources().getColor(R.color.colorPrimary)));
            }else if(text.indexOf("DoMeasure") != -1){
                binding.userCommandCountMessage.setText( getBigText(3f, text.split("_")[1] + "회", getContext().getResources().getColor(R.color.colorBlue)));
                binding.userCommandMessage.setText( getBigText(2.9f, "경타하세요.", getContext().getResources().getColor(R.color.colorBlue)));
            }
        }
    };

    public String getCommanMessage(){
       return  binding.userCommandMessage.getText().toString();
    }

    public String getCurrentUUID() {
        if(loopUUID != null){
            return loopUUID.toString();
        }
        return "";
    }

    class AutoMeasureProcess implements Runnable{

        @Override
        public void run() {
            synchronized (this) {
                int measureCount = 0;
                while (measureCount < millisInFuture) {
                    loopUUID = UUID.randomUUID();
                    isPlay = true;
                    Log.e("HJLEE", "measureCount:>" + measureCount);
                    Log.e("HJLEE", "millisInFuture:>" + millisInFuture);

                    commonMeasureHandler.sendMessage(makeStringToMessage("message", "Start"));

                    ThreadPoolExecutor threadPoolExecutor = (ThreadPoolExecutor) executorService;
                    int poolSize = threadPoolExecutor.getPoolSize();//스레드 풀 사이즈 얻기
                    Log.e("HJLEE THREAD", "measureCount : " + measureCount + " millisInFuture : " + millisInFuture + " thread name : " + Thread.currentThread().getName() + " poolSize : " + poolSize);
                    Log.e("HJLEE", "THREADING....");

                    commonMeasureHandler.sendMessage(makeStringToMessage("message", "DoMeasure_" + String.valueOf(measureCount + 1)));

                    try {
                        Thread.sleep(countDownInterval);
                    } catch (Exception e) {
                        e.printStackTrace() ;
                    }

                    autoMeasureDialogIn.doMeasure(loopUUID.toString());
                    //측정중입니다. 메시지 출력
                    commonMeasureHandler.sendMessage(makeStringToMessage("message", "MeasureIng_" + String.valueOf(measureCount + 1)));
                    try {
                        Log.e("HJLEE", "THREAD WAIT");
                        synchronized(executorService){
                            executorService.wait();
                        }
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                    Log.e("HJLEE", "THREAD END");
                    measureCount++;
                }
            }
            isPlay = false;
            loopUUID = null;
            //commonMeasureHandler.sendMessage(makeStringToMessage("message", "End"));
            dismiss();

        }
    }
}
