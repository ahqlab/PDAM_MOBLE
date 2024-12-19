package com.wooti.tech.dialog;

import android.os.CountDownTimer;
import android.util.Log;

import com.wooti.tech.activity.controll.ControllActivity;
import com.wooti.tech.activity.controll.ControllIn;
import com.wooti.tech.activity.controll.CustomCountDownIn;

public class CustomCountDownTimer extends CountDownTimer {

    CustomCountDownIn countDownIn;
    /**
     * @param millisInFuture    The number of millis in the future from the call
     *                          to {@link #start()} until the countdown is done and {@link #onFinish()}
     *                          is called.
     * @param countDownInterval The interval along the way to receive
     *                          {@link #onTick(long)} callbacks.
     */
    public CustomCountDownTimer(long millisInFuture, long countDownInterval) {
        super(millisInFuture, countDownInterval);
    }

    public CustomCountDownTimer(long millisInFuture, long countDownInterval, CustomCountDownIn countDownIn) {
        super(millisInFuture, countDownInterval);
        this.countDownIn = countDownIn;
    }

    @Override
    public void onTick(long millisUntilFinished) {
//        countDownIn.startAutoMeasureBtnAnim();
//        countDownIn.doWorkByAutoMeasure();

    }

    @Override
    public void onFinish() {
//        countDownIn.stopAutoMeasureBtnAnim();
        Log.e("CustomCountDownTimer", "타이머 종료");
    }
}
