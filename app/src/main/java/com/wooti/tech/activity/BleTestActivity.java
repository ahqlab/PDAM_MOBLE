package com.wooti.tech.activity;

import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCallback;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattDescriptor;
import android.bluetooth.BluetoothGattService;
import android.bluetooth.BluetoothManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;

import com.wooti.tech.R;
import com.wooti.tech.activity.ble.service.SampleGattAttributes;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class BleTestActivity extends AppCompatActivity {

    private static final int REQUEST_ENABLE_BT = 1;
    private static final int REQUEST_LOCATION_PERMISSION = 2;
    private static final int PERMISSION_REQUEST_COARSE_LOCATION = 1;

    private BluetoothAdapter bluetoothAdapter;
    private Map<BluetoothDevice, BluetoothGatt> gattConnections = new HashMap<>();

    // UUIDs for the GATT service and characteristics
    private static final UUID  MY_SERVICE_UUID = UUID.fromString("0000fff0-0000-1000-8000-00805f9b34fb"); // Example service UUID
    private static final UUID MY_CHARACTERISTIC_UUID= UUID.fromString("0000fff1-0000-1000-8000-00805f9b34fb"); // Example characteristic UUID

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ble_test);
        Log.e("HJLEE TEST","1");
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {

            Log.e("HJLEE TEST","1-1");

            //ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, REQUEST_LOCATION_PERMISSION);
            final AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("사용자의 위지 정보가 필요합니다.");
            builder.setMessage("비콘을 감지 할 수 있도록 위치 액세스 권한을 부여하십시겠습니까?");
            builder.setPositiveButton(android.R.string.ok, null);
            builder.setOnDismissListener(new DialogInterface.OnDismissListener() {
                @Override
                public void onDismiss(DialogInterface dialogInterface) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, REQUEST_LOCATION_PERMISSION);
                        requestPermissions(new String[]{Manifest.permission.ACCESS_COARSE_LOCATION}, REQUEST_LOCATION_PERMISSION);
                    }
                }
            });
            builder.show();
        } else {
            Log.e("HJLEE TEST","2");
            initializeBluetooth();
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        if (requestCode == REQUEST_LOCATION_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                initializeBluetooth();
            } else {
                Toast.makeText(this, "Location permission is required for BLE", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void initializeBluetooth() {
        Log.e("HJLEE TEST","3");

        BluetoothManager bluetoothManager = (BluetoothManager) getSystemService(Context.BLUETOOTH_SERVICE);
        bluetoothAdapter = bluetoothManager.getAdapter();

        if (bluetoothAdapter == null) {
            Toast.makeText(this, "Bluetooth not supported on this device", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        if (!bluetoothAdapter.isEnabled()) {
            Intent enableBtIntent = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
            startActivityForResult(enableBtIntent, REQUEST_ENABLE_BT);
        } else {
            startScanning();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_ENABLE_BT && resultCode == RESULT_OK) {
            startScanning();
        }
    }

    private void startScanning() {
        Log.e("HJLEE TEST", "123123123123");

        bluetoothAdapter.startLeScan((device, rssi, scanRecord) -> {

            if (!gattConnections.containsKey(device)) {
                if(device.getName() != null){
                    if( device.getName().equals("ED-SIMDO")){
                        //Log.e("HJLEE TEST", "device : " + device.getName());
                        BluetoothGatt gatt = device.connectGatt(this, true, gattCallback);
                        gattConnections.put(device, gatt);
                    }
                }
            }
        });
    }

    private final BluetoothGattCallback gattCallback = new BluetoothGattCallback() {

        @Override
        public void onDescriptorRead(BluetoothGatt gatt, BluetoothGattDescriptor descriptor, int status) {
            Log.e("HJLEE TEST", "onDescriptorRead");
            super.onDescriptorRead(gatt, descriptor, status);
        }

        @Override
        public void onConnectionStateChange(BluetoothGatt gatt, int status, int newState) {
            Log.e("HJLEE TEST", "상태는 ? : " + newState);

            if (newState == BluetoothGatt.STATE_CONNECTED) {
                Log.e("HJLEE TEST", "연결이 되었으냐??");
                gatt.discoverServices();

                //gatt.connect();
            } else if (newState == BluetoothGatt.STATE_DISCONNECTED) {
                Log.e("HJLEE TEST", "연결이 끊어짐??");
                
                gattConnections.remove(gatt.getDevice());
                gatt.close();
            }
        }

        @Override
        public void onServicesDiscovered(BluetoothGatt gatt, int status) {
            if (status == BluetoothGatt.GATT_SUCCESS) {
                Log.e("HJLEE TEST", "노티 진입??");
                List<BluetoothGattService> services = gatt.getServices();
                for (BluetoothGattService service : services) {
                    Log.e("HJLEE TEST", "노티 FOR??");
                    if(service.getUuid().toString().matches(SampleGattAttributes.WOORI_PARENT_UUID)){
                        Log.e("HJLEE TEST", "Mathc??");
                        BluetoothGattCharacteristic mNotifyCharacteristic;
                        mNotifyCharacteristic = service.getCharacteristics().get(0);

                        Log.e("HJLEE TEST", "노티 완료??" + mNotifyCharacteristic.getUuid().toString());
                        //0000fff1-0000-1000-8000-00805f9b34fb
                        //
                        gatt.setCharacteristicNotification(mNotifyCharacteristic, true);
                        Log.e("HJLEE TEST", "노티 완료??");
                    }
                  
                }

            }
        }



        @Override
        public void onCharacteristicRead(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {

            Log.e("HJLEE TEST", "onCharacteristicRead " + status);

            if (status == BluetoothGatt.GATT_SUCCESS) {

                // Process the characteristic value
                byte[] value = characteristic.getValue();
                String stringValue = new String(value, StandardCharsets.UTF_8);
                // Update the UI or handle the data
                runOnUiThread(() -> {
                    TextView textView = findViewById(R.id.statusTextView);
                    textView.setText("Read value: " + stringValue);
                });
                // Do something with the value
            }
        }

        @Override
        public void onCharacteristicWrite(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {

            Log.e("HJLEE TEST", "onCharacteristicWrite " + status);

            if (status == BluetoothGatt.GATT_SUCCESS) {
                Log.e("HJLEE TEST", "onCharacteristicWrite " + status);
            }
        }
    };


}