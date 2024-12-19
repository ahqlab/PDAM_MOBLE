package com.wooti.tech.activity.ble.service;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.Intent;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.util.Log;


public class BLESanService extends Service {

    private static final String TAG = "BLEScanService";
    private static final String CHANNEL_ID = "BLEScanChannel";
    private static final int SCAN_DURATION = 30000; // 30 seconds
    private BluetoothAdapter bluetoothAdapter;

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        //startForeground(1, getNotification());
        startLeScan();
        return START_STICKY;
    }



    private void startLeScan() {
        if (bluetoothAdapter != null && bluetoothAdapter.isEnabled()) {
            bluetoothAdapter.startLeScan(leScanCallback);

            // 일정 시간 후 스캔 중지
           // new Handler().postDelayed(this::stopLeScan, SCAN_DURATION);
        } else {
            Log.e(TAG, "Bluetooth is not enabled");
        }
    }

    private BluetoothAdapter.LeScanCallback leScanCallback = new BluetoothAdapter.LeScanCallback() {
        @Override
        public void onLeScan(BluetoothDevice device, int rssi, byte[] scanRecord) {
            Log.i(TAG, "Device found: " + device.getName() + " [" + device.getAddress() + "]");
            // 필요한 작업 수행
        }
    };

    private void stopLeScan() {
        if (bluetoothAdapter != null) {
            bluetoothAdapter.stopLeScan(leScanCallback);
            Log.i(TAG, "BLE scan stopped");
        }
        stopSelf(); // 서비스 종료
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel serviceChannel = new NotificationChannel(
                    CHANNEL_ID,
                    "BLE Scan Service",
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            NotificationManager manager = getSystemService(NotificationManager.class);
            manager.createNotificationChannel(serviceChannel);
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null; // Bind 필요 없음
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        stopLeScan(); // 서비스 종료 시 스캔 중지
    }
}
