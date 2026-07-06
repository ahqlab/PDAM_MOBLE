package com.wooti.tech.activity.ble.service;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCallback;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattDescriptor;
import android.bluetooth.BluetoothGattService;
import android.bluetooth.BluetoothManager;
import android.bluetooth.BluetoothProfile;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.wooti.tech.util.util.CountProcessor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class BLEManager {

    private BluetoothManager bluetoothManager;
    private BluetoothAdapter bluetoothAdapter;
    private Map<BluetoothDevice, BluetoothGatt> gattMap = new HashMap<>();
    private Map<BluetoothDevice, String> gattMngMap = new HashMap<>();

    private CountProcessor countProcessor;

    private Context context;

    private final static String TAG = "BLEMANAGER";

    public int mConnectionState = STATE_DISCONNECTED;
    public static final int STATE_DISCONNECTED = 0;
    public static final int STATE_CONNECTING = 1;
    public static final int STATE_CONNECTED = 2;

    public final static String ACTION_GATT_CONNECTED =
            "com.example.bluetooth.le.ACTION_GATT_CONNECTED";
    public final static String ACTION_GATT_DISCONNECTED =
            "com.example.bluetooth.le.ACTION_GATT_DISCONNECTED";
    public final static String ACTION_GATT_SERVICES_DISCOVERED =
            "com.example.bluetooth.le.ACTION_GATT_SERVICES_DISCOVERED";
    public final static String ACTION_DATA_AVAILABLE =
            "com.example.bluetooth.le.ACTION_DATA_AVAILABLE";
    public final static String ACTION_SIMDO_DATA_AVAILABLE =
            "com.example.bluetooth.le.ACTION_SIMDO_DATA_AVAILABLE";
    public final static String ACTION_DROP_DATA_AVAILABLE =
            "com.example.bluetooth.le.ACTION_DROP_DATA_AVAILABLE";
    public final static String EXTRA_DATA =
            "com.example.bluetooth.le.EXTRA_DATA";

    public BLEManager(Context context, CountProcessor processor) {
        this.context = context;
        this.countProcessor = processor;
        bluetoothManager = (BluetoothManager) context.getSystemService(Context.BLUETOOTH_SERVICE);
        bluetoothAdapter = bluetoothManager.getAdapter();
    }

    public void sendBroadcast(Intent intent) {
        context.sendBroadcast(intent);
    }

    public void connectToDevice(BluetoothDevice device) {
        if (device == null)
            return;

        gattMngMap.put(device, device.getName());

       device.connectGatt(context, false, new BluetoothGattCallback() {
            @Override
            public void onConnectionStateChange(BluetoothGatt gatt, int status, int newState) {
                String intentAction;
                if (newState == BluetoothProfile.STATE_CONNECTED) {
                    intentAction = ACTION_GATT_CONNECTED;
                    mConnectionState = STATE_CONNECTED;
                    Log.e(TAG, "Connect from GATT server. " + device.getName());
                    gattMap.put(device, gatt);
                    broadcastUpdate(intentAction);
                    gatt.discoverServices();
                } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                    intentAction = ACTION_GATT_DISCONNECTED;
                    mConnectionState = STATE_DISCONNECTED;

                    gatt.close();
                    gattMap.remove(gatt.getDevice());
                    gattMngMap.remove(gatt.getDevice());

                    //gattMap.remove(device);
                    //disconnectBLE(device);

                    broadcastUpdate(intentAction);
                    //Log.e(TAG, "Disconnected from GATT server. " + device.getName());

                }
            }

            @Override
            public void onServicesDiscovered(BluetoothGatt gatt, int status) {
                if (status == BluetoothGatt.GATT_SUCCESS) {

                    List<BluetoothGattService> services = gatt.getServices();
                    for (BluetoothGattService service : services) {
                        Log.e("HJLEE TEST", service.getUuid().toString());

                        List<BluetoothGattCharacteristic> characteristics = service.getCharacteristics();
                        for (BluetoothGattCharacteristic characteristic : characteristics) {

                            Log.e("HJLEE TEST", ">> : " + characteristic.getUuid().toString());

                            if (SampleGattAttributes.WOORI_NOTI_UUID.matches(characteristic.getUuid().toString()) || SampleGattAttributes.WOORI_NOTI_UUID == characteristic.getUuid().toString() || characteristic.getUuid().toString().equals("0000fff1-0000-1000-8000-00805f9b34fb")) {
                            //if(characteristic.getUuid().toString().equals("0000fff1-0000-1000-8000-00805f9b34fb")){

                                Log.e("HJLEE TEST", ">><< : " + characteristic.getUuid().toString());

                                gatt.setCharacteristicNotification(characteristic, true);

                                for (BluetoothGattDescriptor descriptor: characteristic.getDescriptors()){
                                    if(descriptor != null){

                                        descriptor.setValue(BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE);
                                        gatt.writeDescriptor(descriptor);
                                    }
                                }
                            }
                        }
                    }
                    broadcastUpdate(ACTION_GATT_SERVICES_DISCOVERED);
                }
            }

            @Override
            public void onCharacteristicRead(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
                if (status == BluetoothGatt.GATT_SUCCESS) {
                    Log.e("HJLEE BLEMANAGER", "onCharacteristicRead "  + gatt.getDevice().getName());
                    if( gatt.getDevice().getName().equals("ED-SIMDO")){
                        Log.e("HJLEE BLEMANAGER", "onCharacteristicRead gatt changed: " + gatt.getDevice().getName());
                        broadcastUpdate(ACTION_SIMDO_DATA_AVAILABLE, characteristic);
                        broadcastUpdate(ACTION_DROP_DATA_AVAILABLE, characteristic);
                    }else if(gatt.getDevice().getName().contains("ED-BT")){
                        Log.e("HJLEE BLEMANAGER", "onCharacteristicRead gatt changed 1: " + gatt.getDevice().getName());
                        broadcastUpdate(ACTION_DATA_AVAILABLE, characteristic);
                    }else if(gatt.getDevice().getName().contains("ED-DROP")){
                        Log.e("HJLEE BLEMANAGER", "onCharacteristicRead gatt changed: " + gatt.getDevice().getName());
                        broadcastUpdate(ACTION_DROP_DATA_AVAILABLE, characteristic);
                    }
                }
            }

            @Override
            public void onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {

                if( gatt.getDevice().getName().equals("ED-SIMDO")){
                    Log.e("HJLEE BLEMANAGER", "onCharacteristicChanged gatt changed 1: " + gatt.getDevice().getName());
                    broadcastUpdate(ACTION_SIMDO_DATA_AVAILABLE, characteristic);
                    broadcastUpdate(ACTION_DROP_DATA_AVAILABLE, characteristic);
                }else if(gatt.getDevice().getName().contains("ED-BT")){
                    Log.e("HJLEE BLEMANAGER", "onCharacteristicChanged gatt changed 2: " + gatt.getDevice().getName());
                    broadcastUpdate(ACTION_DATA_AVAILABLE, characteristic);
                }else if(gatt.getDevice().getName().contains("ED-DROP")){
                    Log.e("HJLEE BLEMANAGER", "onCharacteristicChanged gatt changed 3: " + gatt.getDevice().getName());

                }
                //
                //super.onCharacteristicChanged(gatt, characteristic);
            }
        });


    }
    //to do
    public void setCharacteristicNotification(BluetoothDevice device, BluetoothGattCharacteristic characteristic,
                                              boolean enabled) {
        BluetoothGatt gatt = gattMap.get(device);
        if (bluetoothAdapter == null || gatt == null) {
            Log.w(TAG, "BluetoothAdapter not initialized");
            return;
        }

        gatt.setCharacteristicNotification(characteristic, enabled);
        //Log.e("HJLEE", "characteristic : " + characteristic.getUuid());
        // This is specific to Heart Rate Measurement.
        if (SampleGattAttributes.WOORI_NOTI_UUID.matches(characteristic.getUuid().toString()) || SampleGattAttributes.WOORI_NOTI_UUID == characteristic.getUuid().toString() || "0000fff0-0000-1000-8000-00805f9b34fb".matches(characteristic.getUuid().toString())) {
            for (BluetoothGattDescriptor descriptor: characteristic.getDescriptors()){
                //Log.e("HJLEE", "BluetoothGattDescriptor: "+descriptor.getUuid().toString());
                if(descriptor != null){
                    descriptor.setValue(BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE);
                    gatt.writeDescriptor(descriptor);
                }
            }
        }
    }
    //to do
    public List<BluetoothGattService> getSupportedGattServices(BluetoothDevice device) {
        BluetoothGatt gatt = gattMap.get(device);
        if (gatt == null) return null;

        return gatt.getServices();
    }

    public void writeCharacteristic(BluetoothDevice device, BluetoothGattCharacteristic characteristic) {
        BluetoothGatt gatt = gattMap.get(device);
        if (gatt != null) {
            gatt.writeCharacteristic(characteristic);
        }
    }

    /**
     * 현재 연결된 모든 BLE 기기들을 반환합니다.
     * @return 연결된 BLE 기기들의 리스트
     */
    public List<BluetoothDevice> getConnectedDevices() {
        List<BluetoothDevice> connectedDevices = new ArrayList<>();
        for (Map.Entry<BluetoothDevice, BluetoothGatt> entry : gattMap.entrySet()) {
            BluetoothDevice device = entry.getKey();
            BluetoothGatt gatt = entry.getValue();
            if (gatt != null) {
                connectedDevices.add(device);
            }
        }
        return connectedDevices;
    }


    public Map<BluetoothDevice, String> getMap(){
        return gattMngMap;
    }

    public int getMapSize() {
        return gattMngMap.size();
    }



    public void disconnectBLE(BluetoothDevice device) {
        BluetoothGatt gatt = gattMap.get(device);
        gattMap.remove(device); // gattMap에서 제거
        gattMngMap.remove(device);
        if(gatt == null){

            //Log.e(TAG, "Disconnected from GATT server. " + device.getName());
            //Log.e("BLETEST", "disconnect target : " + device.getName());
        }else{
            //gattMap.remove(device); // gattMap에서 제거
            gatt.disconnect();
            gatt.close();
            gatt = null;

        }
   }

    public void disconnectBLE() {
        for (Map.Entry<BluetoothDevice, BluetoothGatt> entry : gattMap.entrySet()) {
            BluetoothDevice device = entry.getKey();
            //gattMap.remove(device);
            //Log.e("BLETEST", "disconnect target : " + device.getName());
            BluetoothGatt gatt = entry.getValue();

            BluetoothGatt finalGatt = gatt;
            new Handler(Looper.getMainLooper()).postDelayed(() -> {

                gattMap.remove(device); // gattMap에서 제거
                gattMngMap.remove(device); // gattMap에서 제거
                finalGatt.disconnect(); // 연결 끊기
                finalGatt.close(); // 리소스 해제

                // 브로드캐스트 전송
                //broadcastUpdate(ACTION_GATT_DISCONNECTED);
            }, 1000); // 1000ms 후에 close() 호출
        }


        //broadcastUpdate(ACTION_GATT_DISCONNECTED);
    }

    public void resetMap(){
        gattMap.clear();;
        gattMngMap.clear();
    }


    private void broadcastUpdate(final String action) {
        final Intent intent = new Intent(action);
        sendBroadcast(intent);
    }

    //WOORI
    public void broadcastUpdate(final String action, final BluetoothGattCharacteristic characteristic) {
        final Intent intent = new Intent(action);

        //Log.e("HJLEE", characteristic.getUuid().toString());
        if (SampleGattAttributes.WOORI_NOTI_UUID.equals(characteristic.getUuid())) {
            //Log.e("HJLEE", "rrrr3333 ");
            final byte[] data = characteristic.getValue();
            if (data != null && data.length > 0) {
                final StringBuilder stringBuilder = new StringBuilder(data.length);
                for(byte byteChar : data)
                    stringBuilder.append(String.format("%02X ", byteChar));

                //Log.e("HJLEE", new String(data) + "\n" + stringBuilder.toString());
                //intent.putExtra(EXTRA_DATA, new String(data) + "\n" + stringBuilder.toString());

                String receiveData =  new String(data) + "\n" + stringBuilder.toString();
                //Log.e("HJLEE RECEIVE 1 DATA", receiveData);

                intent.putExtra(EXTRA_DATA, new String(data));
            }

        } else {
            //Log.e("HJLEE", "rrrr");
            // For all other profiles, writes the data formatted in HEX.
            final byte[] data = characteristic.getValue();
            if (data != null && data.length > 0) {
                final StringBuilder stringBuilder = new StringBuilder(data.length);
                for(byte byteChar : data)
                    stringBuilder.append(String.format("%02X ", byteChar));

                String receiveData =  new String(data) + "\n" + stringBuilder.toString();
                //Log.e("HJLEE RECEIVE 2 DATA", receiveData);

                //intent.putExtra(EXTRA_DATA, new String(data) + "\n" + stringBuilder.toString());
                intent.putExtra(EXTRA_DATA, new String(data));
            }
        }
        sendBroadcast(intent);
    }
}