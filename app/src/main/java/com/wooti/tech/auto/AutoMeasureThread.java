package com.wooti.tech.auto;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDialog;
import androidx.databinding.DataBindingUtil;

import com.wooti.tech.R;
import com.wooti.tech.databinding.AutoMeasureDialogBinding;
import com.wooti.tech.dialog.AutoMeasureDialogIn;
import com.wooti.tech.dialog.CustomCountDownTimer;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadPoolExecutor;

public class AutoMeasureThread {

    private int millisInFuture = 0;

    private int countDownInterval = 0;

    private boolean isTotalPlay = false;

    private boolean isPlay = false;


    private AutoMeasureDialogIn autoMeasureDialogIn;

    ExecutorService executorService;

   // AutoMeasureProcess autoMeasureProcess;

    public AutoMeasureThread(){

    }

    public AutoMeasureThread(int countDownInterval,  int millisInFuture, AutoMeasureDialogIn autoMeasureDialogIn) {
        this.autoMeasureDialogIn = autoMeasureDialogIn;
        this.millisInFuture = millisInFuture;
        this.countDownInterval = countDownInterval;
     //   autoMeasureProcess = new AutoMeasureProcess();
        // executorService = Executors.newFixedThreadPool(1);
    }



//    public void onStart(){
//        executorService.execute(autoMeasureProcess);
//    }


//    public void onClose(View view){
//        millisInFuture = 0;
//        synchronized(executorService){
//            executorService.notify();
//        }
//        dismiss();
//    }
//
//    public void onStop(View view){
//        millisInFuture = 0;
//        synchronized(executorService){
//            executorService.notify();
//        }
//    }
//
//
//    public void onMeasureStop(View view){
//        synchronized(executorService){
//            executorService.notify();
//        }
//    }
//
//    public void onMeasureStopCallOfOutside(){
//        synchronized(executorService){
//            executorService.notify();
//        }
//    }


//    public Message makeStringToMessage(String key, String value){
//        Message message = commonMeasureHandler.obtainMessage();
//        Bundle bundle = new Bundle();
//        bundle.putString(key, value);
//        message.setData(bundle);
//        return message;
//    }

//    Handler commonMeasureHandler = new Handler() {
//        @Override
//        public void handleMessage(Message msg) {
//            Bundle bundle = msg.getData();
//            String text = bundle.getString("message");
//            if(text.equals("MeasureIng")){
//               // binding.userCommandMessage.setText("측정중입니다.");
//                autoMeasureDialogIn.dismissAutoDialog();
//            }else if(text.equals("Start")){
//               //binding.start.setEnabled(false);
//                //binding.autoSpinner.setEnabled(false);
//               // binding.autoSpinnerSec.setEnabled(false);
//            }else if(text.equals("End")){
//               // binding.start.setEnabled(true);
//               // binding.autoSpinner.setEnabled(true);
//              //  binding.autoSpinnerSec.setEnabled(true);
//               // binding.userCommandMessage.setText("시작하세요");
//            }else if(text.indexOf("DoMeasure") != -1){
//              //  binding.userCommandMessage.setText( text.split("_")[1] + "회 경타하세요");
//                autoMeasureDialogIn.showAutoDialog();
//            }
//        }
//    };

//    class AutoMeasureProcess implements Runnable{
//
//        @Override
//        public void run() {
//            synchronized (this) {
//                int measureCount = 0;
//                while (measureCount < millisInFuture) {
//
//                    isPlay = true;
//                    Log.e("HJLEE", "measureCount:>" + measureCount);
//                    Log.e("HJLEE", "millisInFuture:>" + millisInFuture);
//
//                   // commonMeasureHandler.sendMessage(makeStringToMessage("message", "Start"));
//
//                    ThreadPoolExecutor threadPoolExecutor = (ThreadPoolExecutor) executorService;
//                    int poolSize = threadPoolExecutor.getPoolSize();//스레드 풀 사이즈 얻기
//                    Log.e("HJLEE THREAD", "measureCount : " + measureCount + " millisInFuture : " + millisInFuture + " thread name : " + Thread.currentThread().getName() + " poolSize : " + poolSize);
//                    Log.e("HJLEE", "THREADING....");
//
//                    commonMeasureHandler.sendMessage(makeStringToMessage("message", "DoMeasure_" + String.valueOf(measureCount + 1)));
//
//                    try {
//                        Thread.sleep(countDownInterval);
//                    } catch (Exception e) {
//                        e.printStackTrace() ;
//                    }
//
//
//
//                    //측정중입니다. 메시지 출력
//                    commonMeasureHandler.sendMessage(makeStringToMessage("message", "MeasureIng"));
//                    autoMeasureDialogIn.doMeasure();
//                    try {
//                        Log.e("HJLEE", "THREAD WAIT");
//                        synchronized(executorService){
//                            executorService.wait();
//                        }
//                    } catch (InterruptedException e) {
//                        e.printStackTrace();
//                    }
//                    Log.e("HJLEE", "THREAD END");
//                    measureCount++;
//                }
//            }
//            isPlay = false;
//            commonMeasureHandler.sendMessage(makeStringToMessage("message", "End"));
//        }
//    }
}
