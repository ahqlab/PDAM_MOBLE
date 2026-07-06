package com.wooti.tech.util.util;

public class CountProcessor {

    public interface OnMinDetectedListener {
        void onMinDetected(int currentMax, int currentMin);
    }

    public enum State {
        WAITING_FOR_PEAK,
        FALLING
    }

    private int lastCount = 0;
    private int currentMax = 0;
    private int currentMin = Integer.MAX_VALUE;
    private State state = State.WAITING_FOR_PEAK;

    private int stableCount = 0;
    private static final int STABLE_THRESHOLD = 3;

    private OnMinDetectedListener listener;

    public void setOnMinDetectedListener(OnMinDetectedListener listener) {
        this.listener = listener;
    }

    public void onBleCountReceived(int count) {
        switch (state) {
            case WAITING_FOR_PEAK:
                if (count > lastCount) {
                    currentMax = count;
                } else if (count < lastCount) {
                    state = State.FALLING;
                    currentMin = count;
                    stableCount = 0;
                }
                break;

            case FALLING:
                if (count < lastCount) {
                    currentMin = count;
                    stableCount = 0;
                } else {
                    stableCount++;
                    if (stableCount >= STABLE_THRESHOLD) {
                        // 하강이 멈췄다고 판단됨 → 사용자에게 알림
                        if (listener != null) {
                            listener.onMinDetected(currentMax, currentMin);
                        }

                        // FALLING 상태 유지: 사용자가 수동으로 저장할 때까지 기다림
                        // 또는 초기화할 수 있음: 여기선 유지
                    }
                }
                break;
        }

        lastCount = count;
    }

    // 사용자가 버튼을 눌렀을 때 호출
    public void userConfirmedPeak() {
        onPeakConfirmed(currentMax);
        reset();
    }

    private void onPeakConfirmed(int maxValue) {
        System.out.println("사용자 확인 후 저장된 피크값: " + maxValue);
    }

    private void reset() {
        currentMax = 0;
        currentMin = Integer.MAX_VALUE;
        stableCount = 0;
        state = State.WAITING_FOR_PEAK;
        lastCount = 0;
    }
}