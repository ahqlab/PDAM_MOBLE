package com.wooti.tech.activity.controll;

import android.Manifest;
import android.annotation.SuppressLint;

import android.app.Activity;
import android.app.ProgressDialog;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattService;
import android.bluetooth.BluetoothManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;


import androidx.databinding.DataBindingUtil;

import android.database.DataSetObserver;
import android.graphics.drawable.AnimationDrawable;
import android.net.ConnectivityManager;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.os.VibrationEffect;
import android.os.Vibrator;

import androidx.annotation.RequiresApi;
import androidx.core.content.ContextCompat;
import androidx.appcompat.app.AlertDialog;

import android.text.Editable;
import android.text.SpannableString;
import android.text.TextWatcher;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ExpandableListView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.wooti.tech.R;
import com.wooti.tech.activity.ble.service.BLEManager;
import com.wooti.tech.activity.ble.service.SampleGattAttributes;
import com.wooti.tech.activity.common.BaseActivity;
import com.wooti.tech.adapter.AbsractCommonAdapter;
import com.wooti.tech.auto.AutoMeasureThread;
import com.wooti.tech.databinding.ActivityControllBinding;
import com.wooti.tech.databinding.PenetrationListviewItemBinding;
import com.wooti.tech.databinding.PieceListviewItemBinding;
import com.wooti.tech.databinding.TonListviewItemBinding;
import com.wooti.tech.db.DBHandlerOfPenetration;
import com.wooti.tech.db.DBHandlerOfPiece;
import com.wooti.tech.db.DBHandlerOfReport;
import com.wooti.tech.db.DBHandlerOfSndCount;
import com.wooti.tech.dialog.AutoMeasureDialog;
import com.wooti.tech.dialog.AutoMeasureDialogIn;
import com.wooti.tech.domain.Penetration;
import com.wooti.tech.domain.Report;
import com.wooti.tech.domain.SndCount;
import com.wooti.tech.domain.report.Piece;
import com.wooti.tech.domain.Ton;
import com.wooti.tech.domain.report.SqlPenetration;
import com.wooti.tech.domain.report.SqlPiece;
import com.wooti.tech.dialog.sharedPref.SharedPrefKeys;
import com.wooti.tech.dialog.sharedPref.SharedPrefManager;
import com.wooti.tech.util.NetworkStatus;
import com.wooti.tech.dialog.CustomCountDownTimer;
import com.wooti.tech.util.util.BluetoothDeviceConfig;
import com.wooti.tech.util.util.CountProcessor;
import com.wooti.tech.util.util.DateUtil;
import com.wooti.tech.util.util.MathUtill;
import com.wooti.tech.util.util.Utill;

import java.io.File;
import java.lang.reflect.Type;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;
import java.util.UUID;

public class ControllActivity extends BaseActivity<ControllActivity> implements ControllIn.View, CustomCountDownIn, AutoMeasureDialogIn {

    //CameraDialog cameraDialog;

    //Button zeroBtn = null;

    //Button cameraCloseBtn = null;

    private boolean doingBalanceCheck = false;

    private int simdoValue = 0;

    private int dropValue = 0;

    private double simdoMaxMeter = 0;

    private int simdoMaxCount = 0;

    private int dropMaxCount = 0;

    private int connectionCount = 0;

    private long mLastClickTime = 0;

    private long mLastClickSendTime = 0;

    //private static long measureStartTime = 0;

    private long mBTConnectionStartTime = 0;

    private static boolean measureResult = true;

    private Handler errorMessagehandler;

    private Handler autoMessageHandler;

    private final long FINISH_INTERVAL_TIME = 2000;

    private long backPressedTime = 0;

    private boolean isAllWrite = false;

    private final static String TAG = "HJLEE TEST";

    public static final String EXTRAS_DEVICE_NAME = "DEVICE_NAME";

    public static final String EXTRAS_DEVICE_ADDRESS = "DEVICE_ADDRESS";

    private static final int PERMISSION_REQUEST_COARSE_LOCATION = 1;

    private static final int REQUEST_ENABLE_BT = 1;

    private static final long SCAN_PERIOD = 1500;

    private ActivityControllBinding binding;

    private ControllIn.Presenter presenter;

    private AbsractCommonAdapter<Penetration> penetrationAbsractCommonAdapter;

    private AbsractCommonAdapter<Penetration> pieceAbsractCommonAdapter;

    private AbsractCommonAdapter<Ton> tonAbsractCommonAdapter;

    private float dDepth = 0;

    private float iDepth = 0;

    private static EditText keyboardTarget;
    //BLE SCAN
    private BluetoothManager bluetoothManager;
    //블루트스 기능을 총괄적으로 관리함.
    private BluetoothAdapter bluetoothAdapter;

    private TimerTask scanTimerTask;

    private TimerTask internetTimerTask;

    private Timer scanTimer;

    private Timer scanInternetTimer;

    private boolean scanning = false;

    private Handler mHandler;

    //BLE CONNECTION
    private TextView mConnectionState;

    private TextView mDataField;

    private String mDeviceName;

    private String mDeviceAddress;

    private ExpandableListView mGattServicesList;

    //private BluetoothLeService mBluetoothLeService;

    private BLEManager bleManager;

    private ArrayList<ArrayList<BluetoothGattCharacteristic>> mGattCharacteristics = new ArrayList<ArrayList<BluetoothGattCharacteristic>>();

    private boolean mConnected = false;

    private BluetoothGattCharacteristic mNotifyCharacteristic;

    private final String LIST_NAME = "NAME";

    private final String LIST_UUID = "UUID";

    private float initValue = 0;

    private int count = 0;

    ProgressDialog dialog;

    private boolean connected = false;

    private MenuItem progressItem;

    SharedPrefManager sharedPrefManager;

    AlertDialog.Builder publicBuilder;

    AlertDialog publicAlertDialog;

    TimerTask publicTask;

    Timer publicTimer;

    int internetStatus = 0;

    List<String> scanDeviceList = new ArrayList<>();

    static AlertDialog.Builder errorBuilder;

    static AlertDialog errorDialog;

    private DBHandlerOfReport dbHandlerReport;

    private DBHandlerOfPenetration dbHandlerPenetration;

    private DBHandlerOfPiece dbHandlerOfPiece;

    //private DBHandlerOfFallMeter dbHandlerOfFallMeter;

    private DBHandlerOfSndCount dbHandlerOfSndCount;

    private String sharedBlueNo;

    private ConnectivityManager.NetworkCallback networkCallback;

    private CustomCountDownTimer customCountDownTimer;

    Animation anim;

    AnimationDrawable frameAnimation;

    int millisInFuture = 0;
    int countDownInterval = 0;

    AutoMeasureDialog autoMeasureDialog = null;

    AutoMeasureThread autoMeasureThread = null;

    private int controllerVer;

    private int limitCount;

    ArrayAdapter<SndCount> countListSpiinerAdapter;

    public static boolean missReportThreadStatus = true;
    //WOORI
    public String gReadByte = "";
    //WOORI
    public String gSimdoReadByte = "";

    //WOORI
    public String gDropReadByte = "";
    //
    public static  String bleVersion = "new";

    public boolean scanRunning = true;

    private static Timer timer = new Timer();

    private static boolean isFirstExecution = true;

    private Handler scanHandler = new Handler();

    private static int maxDropValue = Integer.MIN_VALUE; // 현재까지의 최대값

    private CountProcessor countProcessor;


    // Device scan callback.
    private BluetoothAdapter.LeScanCallback bludtoothScanCallback = new BluetoothAdapter.LeScanCallback() {

        @Override
        public void onLeScan(final BluetoothDevice device, final int rssi, byte[] scanRecord) {

            if(!scanRunning){
                return;
            }

            if (device.getName() != null) {

                if (device.getName().contains("ED")) {

                    Log.e("HJLEE", "device.getName() : " + device.getAddress());

                    if (isAdd(device) && device.getName().contains("ED-BT")) {
                        // 🔹 sharedBlueNo 값에 대응되는 MAC 주소를 가져옴
                        String targetAddress = BluetoothDeviceConfig.getAddress(sharedBlueNo);
                        // 🔹 이 비교에 쓰이는 매핑이 서버(캐시 포함)에서 온 것인지, 로컬 하드코딩인지 로그
                        if (BluetoothDeviceConfig.isFromServer()) {
                            Log.d("CHECKMAC", "서버에서 MAC ADDRESS를 비교합니다. (source=" + BluetoothDeviceConfig.getSource()
                                    + ") blueNo=" + sharedBlueNo + ", target=" + targetAddress + ", scanned=" + device.getAddress());
                        } else {
                            Log.d("CHECKMAC", "로컬에서 MAC ADDRESS를 비교합니다. (source=LOCAL) blueNo=" + sharedBlueNo
                                    + ", target=" + targetAddress + ", scanned=" + device.getAddress());
                        }
                        // 🔹 존재하고, 스캔된 장치의 MAC과 일치하면 연결 시도
                        if (targetAddress != null && targetAddress.equals(device.getAddress())) {
                            Log.d("CHECKMAC", "정상동작 매칭했습니다. blueNo=" + sharedBlueNo + ", MAC=" + device.getAddress());
                            bleManager.connectToDevice(device);
                        }
                    }else if(device.getName().contains("ED-DROP")) {
                        bleManager.connectToDevice(device);
                    }
                }
            }

        }
    };


    public boolean isAdd(BluetoothDevice device){
        boolean flag = true;
        for(Map.Entry<BluetoothDevice, String> entry : bleManager.getMap().entrySet()){
            BluetoothDevice device1 = entry.getKey();
            if(device.getName().equals(device1.getName())){
                Log.e("HJLEE12", "Alreday : " + device.getName());
                flag = false;
            }
        }
        return flag;
    }

    public final BroadcastReceiver mGattUpdateReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {

            final String action = intent.getAction();
            if (BLEManager.ACTION_GATT_CONNECTED.equals(action)) {
                updateConnectionState(true);
                mBTConnectionStartTime = SystemClock.elapsedRealtime();
                //Toast.makeText(getApplicationContext(), " 연결되었습니다." + bleManager.getConnectedDevices(), Toast.LENGTH_SHORT).show();
            } else if (BLEManager.ACTION_GATT_DISCONNECTED.equals(action)) {
                updateConnectionState(false);
            } else if (BLEManager.ACTION_GATT_SERVICES_DISCOVERED.equals(action)) {

            } else if (BLEManager.ACTION_DATA_AVAILABLE.equals(action)) {
                //Log.e("PDAMV2", "in ACTION_DATA_AVAILABLE");
                try {
                    if (measureResult) {
                        if(bleVersion == "new"){
                            //WOORI
                            String rb = intent.getStringExtra(BLEManager.EXTRA_DATA);
                            gReadByte = gReadByte.concat(rb);
                            //Log.e("LEEHJ", "gReadByte : " + gReadByte);
                            if (gReadByte.contains("\r\n")) {
                                String readByte = gReadByte;
                                //Log.e("LEEHJ", "readByte : " + readByte);
                                gReadByte = "";
                                if (!readByte.contains("#READ_START")) {
                                    String str[] = readByte.split(",");
                                    final float realValue = Float.parseFloat(str[1]) * 1000;
                                    try {
                                        Log.e("AUTOSTOP", "123456");
                                        autoMeasureDialog.onMeasureStopCallOfOutside();
                                    } catch (Exception e) {

                                    }
                                    if (count == 0) {
                                        initValue = realValue;
                                        if (dialog != null) {
                                            dialog.dismiss();
                                        }
                                        setMeasureBtnBackgroudchange("green");
                                    } else {
                                        Log.e("LEEHJ" , "initValue " + initValue);
                                        Log.e("LEEHJ" , "realValue " + realValue);
                                        float cValue = initValue - realValue;
                                        if (cValue == 0) {
                                            if (dialog != null) {
                                                dialog.dismiss();
                                            }
                                            AlertDialog.Builder bulBuilder = new AlertDialog.Builder(ControllActivity.this);
                                            bulBuilder.setMessage("측정값이 0입니다.\n재측정 해주세요.");
                                            bulBuilder.setPositiveButton("확인", new DialogInterface.OnClickListener() {
                                                @Override
                                                public void onClick(DialogInterface dialog, int which) {

                                                }
                                            });
                                            AlertDialog dialog = bulBuilder.show();
                                            TextView textView = (TextView) dialog.findViewById(android.R.id.message);
                                            textView.setTextSize(60);
                                            return;
                                        }
                                        //float cValue = Float.parseFloat("3.3");
                                        DecimalFormat form = new DecimalFormat("#.###");
                                        if (String.valueOf(form.format(cValue)).contains("-")) {
                                            if (penetrationAbsractCommonAdapter.data.size() > 9) {
                                                penetrationAbsractCommonAdapter.data.remove(0);
                                                tonAbsractCommonAdapter.data.remove(0);
                                                presenter.getPenetrationItems(penetrationAbsractCommonAdapter.data);
                                                presenter.getTonItems(tonAbsractCommonAdapter.data);
                                            }
                                            penetrationAbsractCommonAdapter.data.add(new Penetration(generateNewItem(penetrationAbsractCommonAdapter.data.size()), String.valueOf(form.format(cValue)).replaceAll("-", "")));
                                            tonAbsractCommonAdapter.data.add(new Ton(String.valueOf(calDanish(cValue))));
                                        } else {
                                            if (penetrationAbsractCommonAdapter.data.size() > 9) {
                                                penetrationAbsractCommonAdapter.data.remove(0);
                                                tonAbsractCommonAdapter.data.remove(0);
                                                presenter.getPenetrationItems(penetrationAbsractCommonAdapter.data);
                                                presenter.getTonItems(tonAbsractCommonAdapter.data);
                                            }
                                            penetrationAbsractCommonAdapter.data.add(new Penetration(generateNewItem(penetrationAbsractCommonAdapter.data.size()), String.valueOf(form.format(cValue))));
                                            tonAbsractCommonAdapter.data.add(new Ton(String.valueOf(calDanish(cValue))));
                                        }
                                        penetrationAbsractCommonAdapter.notifyDataSetChanged();
                                        tonAbsractCommonAdapter.notifyDataSetChanged();
                                        initValue = realValue;
                                        if (dialog != null) {
                                            dialog.dismiss();
                                        }
                                    }
                                    count++;
                                }
                            }
                        }else{

                            String readByte = intent.getStringExtra(BLEManager.EXTRA_DATA);
                            if (!readByte.contains("#READ_START")) {
                                //Log.e("PDAMV2", "gReadByte--ss : " + readByte);
                                String str[] = readByte.split(",");
                                final float realValue = Float.parseFloat(str[1]) * 1000;
                                //0.4845

                                //Log.e("PDAMV2", "realValue : " + realValue);
                                //Log.e("PDAMV2", "count : " + count);

                                try {
                                    autoMeasureDialog.onMeasureStopCallOfOutside();
                                } catch (Exception e) {}
                                if (count == 0) {
                                    initValue = realValue;
                                    ////Log.e("PDAMV2", )
                                    if (dialog != null) {
                                        dialog.dismiss();
                                    }
                                    setMeasureBtnBackgroudchange("green");
                                } else {
                                    float cValue = initValue - realValue;


                                    //Log.e("PDAMV2", "initValue : " + initValue);
                                    //Log.e("PDAMV2", "realValue : " + realValue);
                                    //Log.e("PDAMV2", "cValue : " + cValue);

                                    if (cValue == 0) {
                                        if (dialog != null) {
                                            dialog.dismiss();
                                        }
                                        AlertDialog.Builder bulBuilder = new AlertDialog.Builder(ControllActivity.this);
                                        bulBuilder.setMessage("측정값이 0입니다.\n재측정 해주세요.");
                                        bulBuilder.setPositiveButton("확인", new DialogInterface.OnClickListener() {
                                            @Override
                                            public void onClick(DialogInterface dialog, int which) {

                                            }
                                        });
                                        AlertDialog dialog = bulBuilder.show();
                                        TextView textView = (TextView) dialog.findViewById(android.R.id.message);
                                        textView.setTextSize(60);
                                        return;
                                    }
                                    //float cValue = Float.parseFloat("3.3");
                                    DecimalFormat form = new DecimalFormat("#.###");
                                    if (String.valueOf(form.format(cValue)).contains("-")) {
                                        if (penetrationAbsractCommonAdapter.data.size() > 9) {
                                            penetrationAbsractCommonAdapter.data.remove(0);
                                            tonAbsractCommonAdapter.data.remove(0);
                                            presenter.getPenetrationItems(penetrationAbsractCommonAdapter.data);
                                            presenter.getTonItems(tonAbsractCommonAdapter.data);
                                        }
                                        penetrationAbsractCommonAdapter.data.add(new Penetration(generateNewItem(penetrationAbsractCommonAdapter.data.size()), String.valueOf(form.format(cValue)).replaceAll("-", "")));
                                        tonAbsractCommonAdapter.data.add(new Ton(String.valueOf(calDanish(cValue))));
                                    } else {
                                        if (penetrationAbsractCommonAdapter.data.size() > 9) {
                                            penetrationAbsractCommonAdapter.data.remove(0);
                                            tonAbsractCommonAdapter.data.remove(0);
                                            presenter.getPenetrationItems(penetrationAbsractCommonAdapter.data);
                                            presenter.getTonItems(tonAbsractCommonAdapter.data);
                                        }
                                        penetrationAbsractCommonAdapter.data.add(new Penetration(generateNewItem(penetrationAbsractCommonAdapter.data.size()), String.valueOf(form.format(cValue))));
                                        tonAbsractCommonAdapter.data.add(new Ton(String.valueOf(calDanish(cValue))));
                                    }
                                    penetrationAbsractCommonAdapter.notifyDataSetChanged();
                                    tonAbsractCommonAdapter.notifyDataSetChanged();
                                    initValue = realValue;
                                    if (dialog != null) {
                                        dialog.dismiss();
                                    }

                                }
                                count++;
                            }
                        }
                    }
                } catch (Exception e) {
                    Log.e("HJLEE", e.toString());
                }
            }
        }
    };

    private void scanLeDevice(final boolean enable) {

        bluetoothAdapter.startLeScan(bludtoothScanCallback);

        if (enable) {
            Log.e(TAG, "BLE scan started");
            bluetoothAdapter.startLeScan(bludtoothScanCallback);


            scanHandler.postDelayed(() -> {
                bluetoothAdapter.stopLeScan(bludtoothScanCallback);
                Log.e(TAG, "BLE scan stopped");


                scanHandler.postDelayed(() -> {
                    scanLeDevice(true); // 다시 스캔
                }, 2000);
            }, 5000);
        } else {
            bluetoothAdapter.stopLeScan(bludtoothScanCallback);
        }
    }


    public void startScan() {
        scanLeDevice(true);
    }

    //드릴 18 넣고 시작

    //이건 노티파이를 하는것 같다.
    private void displayGattServices(List<BluetoothGattService> supportedGattServices, BluetoothDevice bluetoothDevice) {

        for (BluetoothGattService gattCharacteristic : supportedGattServices) {
            if (gattCharacteristic.getUuid().toString().matches(SampleGattAttributes.WOORI_NOTI_UUID)) {
                //WOORI
                BluetoothGattCharacteristic mNotifyCharacteristic;

                if(bleVersion == "new"){
                    mNotifyCharacteristic = gattCharacteristic.getCharacteristics().get(0);
                }else{
                    mNotifyCharacteristic = gattCharacteristic.getCharacteristics().get(1);
                }
                bleManager.setCharacteristicNotification(bluetoothDevice, mNotifyCharacteristic, true);
            }
        }
    }
    //ED-BT에 명령을 보내는 로직
    public void writeCharacteristic() {
        if (!connected) {
            Toast.makeText(getApplicationContext(), "블루투스에 연결되지 않았습니다.", Toast.LENGTH_LONG).show();
        } else {

            binding.managedStandart.setError(null);
            shakeItBaby();

            int i = 0;
            for (BluetoothDevice bluetoothDevice: bleManager.getConnectedDevices()) {

                List<BluetoothGattService> gattCharacteristics = bleManager.getSupportedGattServices(bluetoothDevice);

                for (BluetoothGattService gattCharacteristic : gattCharacteristics) {

                    if (gattCharacteristic.getUuid().toString().matches(SampleGattAttributes.WOORI_PARENT_UUID)) {

                        Log.e("HJLEE TEST", "매칭 OK");
                        BluetoothGattCharacteristic writeCharacteristic;
                        if(bleVersion == "new"){
                            writeCharacteristic = gattCharacteristic.getCharacteristics().get(1);
                        }else{
                            writeCharacteristic = gattCharacteristic.getCharacteristics().get(0);
                        }
                        //BluetoothGattCharacteristic writeCharacteristic = gattCharacteristic.getCharacteristics().get(0);
                        writeCharacteristic.setValue(new byte[]{0x24, 0x52, 0x45, 0x41, 0x44, 0x2C, 0x30, 0x0D, 0x0A});
                        Log.e("HJLEE", "전송합니다.");
                        bleManager.writeCharacteristic(bluetoothDevice, writeCharacteristic);
                        Log.e("HJLEE TEST", "보냈음");

                        break;
                    }
                }
                i++;
            }
        }
    }

    //ED-BT에 명령을 보내는 로직
    public void simdoResetCharacteristic() {

        Toast.makeText(getApplicationContext(), "reset", Toast.LENGTH_SHORT).show();

        for (BluetoothDevice bluetoothDevice : bleManager.getConnectedDevices()) {

            //Log.e("HJLEE RESET", bluetoothDevice.getName());

            if(bluetoothDevice.getName().equals("ED-SIMDO")) {

                List<BluetoothGattService> gattCharacteristics = bleManager.getSupportedGattServices(bluetoothDevice);

                for (BluetoothGattService gattCharacteristic : gattCharacteristics) {

                    if (gattCharacteristic.getUuid().toString().matches("0000fff0-0000-1000-8000-00805f9b34fb")) {

                        Log.e("HJLEE TEST", "매칭 OK");
                        BluetoothGattCharacteristic writeCharacteristic;
                    /*if(bleVersion == "new"){
                        writeCharacteristic = gattCharacteristic.getCharacteristics().get(1);
                    }else{
                        writeCharacteristic = gattCharacteristic.getCharacteristics().get(0);
                    }*/

                        writeCharacteristic = gattCharacteristic.getCharacteristics().get(1);
                        //BluetoothGattCharacteristic writeCharacteristic = gattCharacteristic.getCharacteristics().get(0);
                        writeCharacteristic.setValue(new byte[]{0x24, 0x0D, 0x0A});
                        Log.e("HJLEE", "전송합니다.");
                        bleManager.writeCharacteristic(bluetoothDevice, writeCharacteristic);
                        Log.e("HJLEE TEST", "보냈음");

                        break;
                    }
                }

            }

        }
    }

    public void dropResetCharacteristic() {

        Toast.makeText(getApplicationContext(), "ED-DROP RESET", Toast.LENGTH_SHORT).show();

        for (BluetoothDevice bluetoothDevice: bleManager.getConnectedDevices()) {

            if(bluetoothDevice.getName().equals("ED-DROP")) {

                List<BluetoothGattService> gattCharacteristics = bleManager.getSupportedGattServices(bluetoothDevice);

                for (BluetoothGattService gattCharacteristic : gattCharacteristics) {

                    if (gattCharacteristic.getUuid().toString().matches("0000fff0-0000-1000-8000-00805f9b34fb")) {

                        Log.e("HJLEE TEST", "매칭 OK");
                        BluetoothGattCharacteristic writeCharacteristic;
                        /*if(bleVersion == "new"){
                            writeCharacteristic = gattCharacteristic.getCharacteristics().get(1);
                        }else{
                            writeCharacteristic = gattCharacteristic.getCharacteristics().get(0);
                        }*/

                        writeCharacteristic = gattCharacteristic.getCharacteristics().get(1);
                        //BluetoothGattCharacteristic writeCharacteristic = gattCharacteristic.getCharacteristics().get(0);
                        writeCharacteristic.setValue(new byte[]{0x24, 0x0D, 0x0A});
                        Log.e("HJLEE", "전송합니다.");
                        bleManager.writeCharacteristic(bluetoothDevice, writeCharacteristic);
                        Log.e("HJLEE TEST", "보냈음");
                        //maxDropValue = 0;
                        //maxDropValue = Integer.MIN_VALUE; // 또는 0으로 초기화도 가능
                        //binding.fallTic.setText(String.valueOf(maxDropValue));
                        break;
                    }

                }
            }
        }
    }

    public void setBluetoothStatus(boolean status, String deviceName) {

        if (status) {
            final int sdk = android.os.Build.VERSION.SDK_INT;
            if (sdk < android.os.Build.VERSION_CODES.JELLY_BEAN) {

                if(deviceName.contains("ED-BT")){
                    binding.connectBluetooth.setBackgroundDrawable(ContextCompat.getDrawable(getApplicationContext(), R.drawable.ic_green_bluetooth));
                    connected = true;
                }
                /*else if(deviceName.contains("ED-SIMDO")){
                    binding.connectSimdoBluetooth.setBackgroundDrawable(ContextCompat.getDrawable(getApplicationContext(), R.drawable.ic_green_bluetooth));
                    binding.connectDropBluetooth.setBackgroundDrawable(ContextCompat.getDrawable(getApplicationContext(), R.drawable.ic_green_bluetooth));
                }else if(deviceName.contains("ED-DROP")){
                    binding.connectDropBluetooth.setBackgroundDrawable(ContextCompat.getDrawable(getApplicationContext(), R.drawable.ic_green_bluetooth));
                }*/
            } else {
                if(deviceName.contains("ED-BT")){
                    binding.connectBluetooth.setBackground(ContextCompat.getDrawable(getApplicationContext(), R.drawable.ic_green_bluetooth));
                    connected = true;
                }
                /*else if(deviceName.contains("ED-SIMDO")){
                    binding.connectSimdoBluetooth.setBackground(ContextCompat.getDrawable(getApplicationContext(), R.drawable.ic_green_bluetooth));
                    binding.connectDropBluetooth.setBackground(ContextCompat.getDrawable(getApplicationContext(), R.drawable.ic_green_bluetooth));
                }else if(deviceName.contains("ED-DROP")){
                    binding.connectDropBluetooth.setBackground(ContextCompat.getDrawable(getApplicationContext(), R.drawable.ic_green_bluetooth));
                }*/
            }
        } else {
            final int sdk = android.os.Build.VERSION.SDK_INT;
            if (sdk < android.os.Build.VERSION_CODES.JELLY_BEAN) {
                if(deviceName.contains("ED-BT")){
                    binding.connectBluetooth.setBackgroundDrawable(ContextCompat.getDrawable(getApplicationContext(), R.drawable.ic_red_bluetooth));
                    connected = false;
                }
                /*else if(deviceName.contains("ED-SIMDO")){
                    binding.connectSimdoBluetooth.setBackgroundDrawable(ContextCompat.getDrawable(getApplicationContext(), R.drawable.ic_red_bluetooth));
                    binding.connectDropBluetooth.setBackgroundDrawable(ContextCompat.getDrawable(getApplicationContext(), R.drawable.ic_red_bluetooth));
                }else if(deviceName.contains("ED-DROP")){
                    binding.connectDropBluetooth.setBackgroundDrawable(ContextCompat.getDrawable(getApplicationContext(), R.drawable.ic_red_bluetooth));
                }*/
            } else {
                if(deviceName.contains("ED-BT")){
                    binding.connectBluetooth.setBackground(ContextCompat.getDrawable(getApplicationContext(), R.drawable.ic_red_bluetooth));
                    connected = false;
                }
                /*else if(deviceName.contains("ED-SIMDO")){
                    binding.connectDropBluetooth.setBackground(ContextCompat.getDrawable(getApplicationContext(), R.drawable.ic_red_bluetooth));
                    binding.connectSimdoBluetooth.setBackground(ContextCompat.getDrawable(getApplicationContext(), R.drawable.ic_red_bluetooth));
                }else if(deviceName.contains("ED-DROP")){
                    binding.connectDropBluetooth.setBackground(ContextCompat.getDrawable(getApplicationContext(), R.drawable.ic_red_bluetooth));
                }*/
            }
        }
    }

    private void resetController() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                runOnUiThread(new Runnable() {
                    public void run() { // 메시지 큐에 저장될 메시지의 내용
                        final int sdk = android.os.Build.VERSION.SDK_INT;
                        if (sdk < android.os.Build.VERSION_CODES.JELLY_BEAN) {
                            //전송버튼 원상태로
                            //측정버튼 원상채로
                            binding.btnSend.setBackgroundDrawable(ContextCompat.getDrawable(getApplicationContext(), R.drawable.custom_btn));
                            binding.btnMeasure.setBackgroundDrawable(ContextCompat.getDrawable(getApplicationContext(), R.drawable.custom_rect_btn));
                            binding.autoStartMeasureBtn.setBackgroundDrawable(ContextCompat.getDrawable(getApplicationContext(), R.drawable.custom_rect_btn));
                        } else {
                            //전송버튼 원상태로
                            //측정버튼 원상채로
                            binding.btnSend.setBackground(ContextCompat.getDrawable(getApplicationContext(), R.drawable.custom_btn));
                            binding.btnMeasure.setBackground(ContextCompat.getDrawable(getApplicationContext(), R.drawable.custom_rect_btn));
                            binding.autoStartMeasureBtn.setBackground(ContextCompat.getDrawable(getApplicationContext(), R.drawable.custom_rect_btn));
                        }
                        //관리기준 상태 숨김
                        //binding.manageFlagLayout.setVisibility(View.GONE);
                    }
                });
            }
        }).start();


        if (binding.pileNo.getText().length() > 0) {
            binding.pileNo.setText("");
        }

        binding.ultimateBearingCapacity.setText("0");

        initValue = 0;
        count = 0;

        penetrationAbsractCommonAdapter.data.clear();
        penetrationAbsractCommonAdapter.notifyDataSetChanged();


        tonAbsractCommonAdapter.data.clear();
        tonAbsractCommonAdapter.notifyDataSetChanged();

        binding.totalPenetrationValue.setText("0");
        binding.avgPenetrationValue.setText("0");
        //비고란 지우기
        binding.bigo.setText("");

        sharedPrefManager.removePreference(SharedPrefKeys.SHARED_PENETRATION_VALUES);
        sharedPrefManager.removePreference(SharedPrefKeys.SHARED_TON_VALUES);
        sharedPrefManager.removePreference(SharedPrefKeys.SHARED_COUNT_VALUE);
        sharedPrefManager.removePreference(SharedPrefKeys.SHARED_INITVALUE_VALUE);


        //추가 전송 후 심도관련 내용 리셋
        //현재위치
        //binding.realtimeDrillingDepthCnt.setText("");
        //타코 CNT 원상태
        //binding.drillingDepthCnt.setText("");
        //심도 0;
        //simdoMaxMeter = 0;

        //simdoValue = 0;

        //simdoMaxCount = 0;
        //천공깊이 원상태
        //binding.drillingDepth.setText("");

        // simdoResetCharacteristic();

        simdoMaxMeter = 0;
        simdoMaxCount = 0;
    }

    @Override
    protected void onStart() {
        super.onStart();
        //처음시작
        binding.currentDatetime.setText(DateUtil.getCurrentDateTime());
        Log.e("LIFE", "onStart");

    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.e("LIFE", "onResume");
        binding.currentDatetime.setText(DateUtil.getCurrentDateTime());
        binding.autoSpinner.setSelection(sharedPrefManager.getIntExtra(SharedPrefKeys.SHARED_AUTO_SPINNER_INDEX));
        binding.autoSpinnerSec.setSelection(sharedPrefManager.getIntExtra(SharedPrefKeys.SHARED_AUTO_SPINNER_SEC_INDEX));
        //보낸다.
        /*try{
            bludtoothScanCallback.notify();
        }catch (Exception e){

        }*/
        //startScan();
        //bluetoothAdapter.startLeScan(bludtoothScanCallback);
        setPieces();

        //updateConnectionState(true);

    }

    //종료시 호출 하나로 합쳐야한다.
    @Override
    protected void onPause() {
        super.onPause();
        Log.e("LIFE", "onPause");
        //stopScan(); // 스캔 중지 메서드 호출
    }


    private void stopScan() {
        if (bluetoothAdapter != null && scanRunning) {
            bluetoothAdapter.stopLeScan(bludtoothScanCallback);
            scanRunning = false; // 스캔 상태 업데이트
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.e("LIFE", "onStop");
        //bleManager.disconnectBLE();

    }

    //종료시 호출 하나로 합쳐야한다.
    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.e("LIFE", "onDestroy");
        //BLUE TOOTH BROADCAST RECEIVER
        unregisterReceiver(mGattUpdateReceiver);

        missReportThreadStatus = false;

        deleteCache(getCacheDir());

        SharedPreferences pref =  getSharedPreferences("woori_tech_pref", MODE_PRIVATE);
        SharedPreferences.Editor editor = pref.edit();
        editor.remove(SharedPrefKeys.SHARED_BLUE_NO);
        editor.commit();
        //android.os.Process.killProcess(android.os.Process.myPid());
        scanRunning = false;
        bleManager.disconnectBLE();
        if(bleManager != null){
            bleManager = null;
        }

    }

    public void disconnectBLE(View view){
        // Toast.makeText(getApplicationContext(), "연결해제 테스트", Toast.LENGTH_SHORT).show();
        // bleManager.disconnectBLE();
        Toast.makeText(getApplicationContext(),"BLE status change", Toast.LENGTH_SHORT).show();
        //updateConnectionState(true);
        scanRunning = true;
    }

    private void savePieces(){

        Gson gson = new Gson();
        String pieceJson = gson.toJson(pieceAbsractCommonAdapter.data);
        sharedPrefManager.putStringExtra(SharedPrefKeys.SHARED_PIECE_VALUES , pieceJson);
        Log.e("POPOPO", "pieceJson : " + pieceJson);

    }
    private void setPieces() {

        Gson gson = new Gson();
        try{
            String penetrationValueJson = sharedPrefManager.getStringExtra(SharedPrefKeys.SHARED_PIECE_VALUES);

            if(!penetrationValueJson.equals("")){
                pieceAbsractCommonAdapter.data.clear();
                Type penetrationType = new TypeToken<ArrayList<Penetration>>(){}.getType();
                List<Penetration> penetrationList = gson.fromJson(penetrationValueJson, penetrationType);
                if(!penetrationList.isEmpty()){
                    Log.e("POPOPO", "penetrationList.size : " + penetrationList.size());
                    for (Penetration penetration : penetrationList){
                        Log.e("POPOPO", ">>" + penetration);
                        pieceAbsractCommonAdapter.data.add(penetration);
                    }
                    pieceAbsractCommonAdapter.notifyDataSetChanged();
                }else{
                    Log.e("POPOPO", "penetration list가 비어있음");
                }
            }
        }catch (NullPointerException e){
            Log.e("SAVESAVE", "pNullPointerException");
        }
    }

    //캐시삭제
    public boolean deleteCache(File dir) {

        try {
            //param File이 Null이 아니여야 하고 & 디렉토리인지 확인
            if (dir != null && dir.isDirectory()) {
                //디렉토리 내 파일 리스트 호출
                String[] children = dir.list();
                //파일 리스트를 반복문으로 호출
                for (String child : children) {
                    //파일 리스트중 디렉토리가 존재할 수 있기 때문에 재귀호출
                    boolean isSuccess = deleteCache(new File(dir, child));
                    if (!isSuccess) {
                        return false;
                    }
                }
            }
        } catch (Exception e) {
            Log.w(TAG, "deleteCache Error!", e);
        }

        return dir.delete();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        // User chose not to enable Bluetooth.
        if (requestCode == REQUEST_ENABLE_BT && resultCode == Activity.RESULT_CANCELED) {
            finish();
            return;
        }
        super.onActivityResult(requestCode, resultCode, data);
    }

    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_controll);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN);
        //엑션바를 지운다.
        //getSupportActionBar().setTitle(R.string.app_name);

        androidx.appcompat.app.ActionBar actionBar = getSupportActionBar();
        actionBar.hide();

        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(WifiManager.NETWORK_STATE_CHANGED_ACTION);
        intentFilter.addAction(ConnectivityManager.CONNECTIVITY_ACTION);


        binding = DataBindingUtil.setContentView(this, R.layout.activity_controll);
        binding.setActivity(this);
        presenter = new ControllPresenter(ControllActivity.this);
        presenter.getPenetrationItems();
        presenter.getPeiceItems();
        presenter.getTonItems();

        //registerReceiver(networkReceiver, intentFilter);
        registerReceiver(mGattUpdateReceiver, makeGattUpdateIntentFilter());


        countProcessor = new CountProcessor();
        countProcessor.setOnMinDetectedListener(new CountProcessor.OnMinDetectedListener() {
            @Override
            public void onMinDetected(int max, int min) {
                runOnUiThread(() -> {
                    //Toast.makeText(ControllActivity.this, "최저점 도달! 버튼을 눌러 저장하세요.", Toast.LENGTH_LONG).show();
                });
            }
        });
        //블루투스 관련
        //블루투스시작
        bleManager = new BLEManager(this, countProcessor);
        bleManager.resetMap();
        // 예를 들어 BLE 작업이 완료된 후 Broadcast를 보내는 경우
        Intent intent = new Intent("com.example.ACTION_CUSTOM_BROADCAST");
        intent.putExtra("extra_data", "value");
        sendBroadcast(intent); // 직접 Activity에서 호출

        //블루투스 관련
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2) {
            bluetoothManager = (BluetoothManager) getSystemService(Context.BLUETOOTH_SERVICE);
            bluetoothAdapter = bluetoothManager.getAdapter();
        }

        if (bluetoothAdapter == null || !bluetoothAdapter.isEnabled()) {
            //블루투스를 지원하지 않거나 켜져있지 않으면 장치를끈다.
            Toast.makeText(this, "블루투스를 켜주세요", Toast.LENGTH_SHORT).show();
            finish();
        }

        mHandler = new Handler();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (this.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                final AlertDialog.Builder builder = new AlertDialog.Builder(this);
                builder.setTitle("사용자의 위지 정보가 필요합니다.");
                builder.setMessage("비콘을 감지 할 수 있도록 위치 액세스 권한을 부여하십시겠습니까?");
                builder.setPositiveButton(android.R.string.ok, null);
                builder.setOnDismissListener(new DialogInterface.OnDismissListener() {
                    @Override
                    public void onDismiss(DialogInterface dialogInterface) {
                        requestPermissions(new String[]{Manifest.permission.ACCESS_COARSE_LOCATION}, PERMISSION_REQUEST_COARSE_LOCATION);
                    }
                });
                builder.show();
            }
        }

        // 오프라인/재로그인 없이 앱을 재시작해도, 직전에 서버에서 받아 캐시해둔 매핑을 복원한다.
        // (사무실 최초 로그인에서 캐시된 서버 매핑을 현장 오프라인에서 그대로 사용 → 메모리 로딩만, 네트워크 X)
        BluetoothDeviceConfig.loadFromCache(getApplicationContext());

        startScan();


        sharedPrefManager = SharedPrefManager.getInstance(ControllActivity.this);

        sharedBlueNo = sharedPrefManager.getStringExtra(SharedPrefKeys.SHARED_BLUE_NO);
        // sharedBlueNo = String.valueOf(33);
        if(Integer.parseInt(sharedBlueNo) >= Integer.parseInt("200")){
            bleVersion = "new";
        }else{
            bleVersion = "origin";
        }


        binding.currentDatetime.setText(DateUtil.getCurrentDateTime());

        controllerVer = sharedPrefManager.getIntExtra(SharedPrefKeys.SHARED_VERSION_IDX);
        limitCount = sharedPrefManager.getIntExtra(SharedPrefKeys.SHARED_MES_COUNT_IDX);
        if(sharedPrefManager.getIntExtra(SharedPrefKeys.SHARED_MES_COUNT_IDX) == 0){
            limitCount = 5;
        }else if(sharedPrefManager.getIntExtra(SharedPrefKeys.SHARED_MES_COUNT_IDX) == 1){
            limitCount = 3;
        }else if(sharedPrefManager.getIntExtra(SharedPrefKeys.SHARED_MES_COUNT_IDX) == 2){
            limitCount = 10;
        }

        dbHandlerReport = new DBHandlerOfReport(getApplicationContext());
        dbHandlerOfPiece = new DBHandlerOfPiece(getApplicationContext());
        //dbHandlerOfFallMeter = new DBHandlerOfFallMeter(getApplicationContext());
        dbHandlerPenetration = new DBHandlerOfPenetration(getApplicationContext());
        dbHandlerOfSndCount = new DBHandlerOfSndCount(getApplicationContext());

        //이부분 브로트케스트로 바꿔야 한다.
        internetTimerTask = new TimerTask() {
            @Override
            public void run() {
                // Log.e("HJLEE", "internetTimerTask");
                ControllActivity.this.runOnUiThread(new Runnable() { //이 부분 추가
                    public void run() {
                        internetStatus = NetworkStatus.getConnectivityStatus(getApplicationContext());
                        setInterNetStatus(internetStatus);

                    }
                }); //여기까지
            }
        };
        scanInternetTimer = new Timer();
        scanInternetTimer.schedule(internetTimerTask, 1000, 1000);

        errorBuilder = new AlertDialog.Builder(this);
        errorBuilder.setMessage(getBigText("측정기를 확인하세요."));
        errorBuilder.setPositiveButton(android.R.string.ok, null);
        errorBuilder.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface dialogInterface) {
                dialogInterface.dismiss();
            }
        });

        String pileType = sharedPrefManager.getStringExtra(SharedPrefKeys.SHARED_PILE_TYPE);
        if (pileType.length() > 0) {
            binding.fileType.setText(pileType);
        }
        String method = sharedPrefManager.getStringExtra(SharedPrefKeys.SHARED_PILE_METHOD);
        if (method.length() > 0) {
            binding.method.setText(method);
        }
        String pileStandard = sharedPrefManager.getStringExtra(SharedPrefKeys.SHARED_PILE_STANDARD);
        if (pileStandard.length() > 0) {
            binding.pileStandard.setText(pileStandard);
        }
        String pileLocation = sharedPrefManager.getStringExtra(SharedPrefKeys.SHARED_PILE_LOCATION);
        if (pileLocation.length() > 0) {
            binding.location.setText(pileLocation);
        }
        String hammaT = sharedPrefManager.getStringExtra(SharedPrefKeys.SHARED_PILE_HAMMAT);
        if (hammaT.length() > 0) {
            binding.hammaT.setText(hammaT);
        }
        String managedStandard = sharedPrefManager.getStringExtra(SharedPrefKeys.SHARED_PILE_MANAGED_STANDARD);
        if (managedStandard.length() > 0) {
            binding.managedStandart.setText(managedStandard);
        }
        String fallMeter = sharedPrefManager.getStringExtra(SharedPrefKeys.SHARED_PILE_FALL_METER);
        if (fallMeter.length() > 0) {
            binding.fallMeter.setText(fallMeter);
        }

        String hammaEfficiency = sharedPrefManager.getStringExtra(SharedPrefKeys.SHARED_HAMMA_EFFICIENCY);
        if (hammaEfficiency.length() > 0) {
            binding.hammaEfficiency.setText(hammaEfficiency);
        }

        String modulusElasticity = sharedPrefManager.getStringExtra(SharedPrefKeys.SHARED_MODULUS_ELASTICITY);
        if (modulusElasticity.length() > 0) {
            binding.modulusElasticity.setText(modulusElasticity);
        }

        String crossSection = sharedPrefManager.getStringExtra(SharedPrefKeys.SHARED_CROSS_SECTION);
        if (crossSection.length() > 0) {
            binding.crossSection.setText(crossSection);
        }


        String drillingDepth = sharedPrefManager.getStringExtra(SharedPrefKeys.SHARED_DRILLING_DEPTH);
        if (drillingDepth.length() > 0) {
            binding.drillingDepth.setText(drillingDepth);
        }

        String intructionDepth = sharedPrefManager.getStringExtra(SharedPrefKeys.SHARED_INTRUSCION_DEPTH);
        if (intructionDepth.length() > 0) {
            binding.intrusionDepth.setText(intructionDepth);
        }

        /*String screw = sharedPrefManager.getStringExtra(SharedPrefKeys.SHARED_SCREW);
        if (screw.length() > 0) {
            binding.screw.setText(screw);
        }

        String tacoStandard = sharedPrefManager.getStringExtra(SharedPrefKeys.SHARED_TACO_STANDARD);
        if (tacoStandard.length() > 0) {
            binding.tacoStandard.setText(tacoStandard);
        }*/


       /* String dropStandard = sharedPrefManager.getStringExtra(SharedPrefKeys.SHARED_DROP_STANDARD);
        if (dropStandard.length() > 0) {
            binding.fallStandardcm.setText(dropStandard);
        }*/

       /* String bigo = sharedPrefManager.getStringExtra(SharedPrefKeys.SHARED_BIGO);
        if (bigo.length() > 0) {
            binding.bigo.setText(bigo);
        }


        String balanceStandard = sharedPrefManager.getStringExtra(SharedPrefKeys.SHARED_BALANCE_STANDARD);
        if (balanceStandard.length() > 0) {
            binding.balanceStandard.setText(balanceStandard);
        }

        String bottomBarcodeM = sharedPrefManager.getStringExtra(SharedPrefKeys.SHARED_BOTTOM_BARCODE_M);
        if (bottomBarcodeM.length() > 0) {
            binding.bottomBarcodeM.setText(bottomBarcodeM);
        }*/





        //dbHandlerReport.allDelete();
        changeEditTextMode(binding.managedStandart);
        changeEditTextMode(binding.avgPenetrationValue);
        changeEditTextMode(binding.totalPenetrationValue);

        //Change Edit Text Mode Version : A
        if(controllerVer == 0){
            changeEditTextModeFileNo(binding.pileNo);
        }

        changeEditTextMode(binding.pileStandard);
        changeEditTextMode(binding.crossSection);
        changeEditTextMode(binding.drillingDepth);
        changeEditTextMode(binding.intrusionDepth);
        // changeEditTextMode(binding.balance);

        changeEditTextMode(binding.hammaT);
        changeEditTextMode(binding.fallMeter);

        changeEditTextMode(binding.hammaEfficiency);
        changeEditTextMode(binding.modulusElasticity);

        setSpinner();

        //cameraDialog = new CameraDialog(this);

        //changeEditTextMode(binding.balance);
        //changeEditTextMode(binding.connectLength);
        binding.hammaEfficiency.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // Log.e("HJLEE", "beforeTextChanged : " + s.toString());
                binding.hammaEfficiency.setError(null);
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                //Log.e("HJLEE", "onTextChanged : " + s.toString());
                sharedPrefManager.putStringExtra(SharedPrefKeys.SHARED_HAMMA_EFFICIENCY, s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
                try {
                    Float.parseFloat(s.toString());
                    sharedPrefManager.putStringExtra(SharedPrefKeys.SHARED_HAMMA_EFFICIENCY, s.toString());
                    Log.e("HJLEE", s.toString());
                } catch (NumberFormatException e) {
                    try {
                        binding.hammaEfficiency.setText(binding.hammaEfficiency.getText().delete(binding.hammaEfficiency.getText().length() - 1, binding.hammaEfficiency.getText().length()));
                    } catch (IndexOutOfBoundsException ex) {

                    }
                }
            }
        });

        binding.modulusElasticity.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                binding.modulusElasticity.setError(null);
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                sharedPrefManager.putStringExtra(SharedPrefKeys.SHARED_MODULUS_ELASTICITY, s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
                try {
                    Float.parseFloat(s.toString());
                    sharedPrefManager.putStringExtra(SharedPrefKeys.SHARED_MODULUS_ELASTICITY, s.toString());
                } catch (NumberFormatException e) {
                    try {
                        binding.modulusElasticity.setText(binding.modulusElasticity.getText().delete(binding.modulusElasticity.getText().length() - 1, binding.modulusElasticity.getText().length()));
                    } catch (IndexOutOfBoundsException ex) {

                    }
                }
            }
        });


        binding.crossSection.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                binding.crossSection.setError(null);
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                sharedPrefManager.putStringExtra(SharedPrefKeys.SHARED_CROSS_SECTION, s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
                try {
                    Float.parseFloat(s.toString());
                    sharedPrefManager.putStringExtra(SharedPrefKeys.SHARED_CROSS_SECTION, s.toString());
                } catch (NumberFormatException e) {
                    try {
                        binding.crossSection.setText(binding.crossSection.getText().delete(binding.crossSection.getText().length() - 1, binding.crossSection.getText().length()));
                    } catch (IndexOutOfBoundsException ex) {

                    }
                }
            }
        });
        binding.hammaT.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                binding.hammaT.setError(null);
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                sharedPrefManager.putStringExtra(SharedPrefKeys.SHARED_PILE_HAMMAT, s.toString());
                //binding.pileNo.setError(null);
            }

            @Override
            public void afterTextChanged(Editable s) {
                // binding.pileNo.setError(null);
                sharedPrefManager.putStringExtra(SharedPrefKeys.SHARED_PILE_HAMMAT, s.toString());
            }
        });
        binding.fallMeter.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                binding.fallMeter.setError(null);
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                sharedPrefManager.putStringExtra(SharedPrefKeys.SHARED_PILE_FALL_METER, s.toString());
                //binding.pileNo.setError(null);
            }

            @Override
            public void afterTextChanged(Editable s) {
                // binding.pileNo.setError(null);
                try {
                    Float.parseFloat(s.toString());
                    sharedPrefManager.putStringExtra(SharedPrefKeys.SHARED_PILE_FALL_METER, s.toString());
                } catch (NumberFormatException e) {
                    try {
                        binding.fallMeter.setText(binding.fallMeter.getText().delete(binding.fallMeter.getText().length() - 1, binding.fallMeter.getText().length()));
                    } catch (IndexOutOfBoundsException ex) {

                    }
                }
            }
        });
        //binding.pileNo.

        binding.pileNo.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                binding.pileNo.setError(null);
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        binding.pileStandard.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                binding.pileStandard.setError(null);
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });
        //binding.pileStandard.addFoc
        //천공 깊이
        binding.drillingDepth.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                binding.drillingDepth.setError(null);
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                try {
                    dDepth = Float.parseFloat(s.toString());
                } catch (NumberFormatException e) {
                    try {
                        binding.drillingDepth.setText(binding.drillingDepth.getText().delete(binding.drillingDepth.getText().length() - 1, binding.drillingDepth.getText().length()));

                    } catch (IndexOutOfBoundsException ex) {

                    }
                }

            }
        });



        //관입 깊이
        binding.intrusionDepth.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                binding.intrusionDepth.setError(null);
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {

                try {
                    iDepth = Float.parseFloat(s.toString());
                } catch (NumberFormatException e) {
                    if (s.toString().length() == 0) {
                        iDepth = Float.parseFloat("0");
                    }
                    try {
                        binding.intrusionDepth.setText(binding.intrusionDepth.getText().delete(binding.intrusionDepth.getText().length() - 1, binding.intrusionDepth.getText().length()));
                    } catch (IndexOutOfBoundsException ex) {

                    }
                }

                //  Log.e("HJLEE1", "iDepth : " + iDepth);
                DecimalFormat form = new DecimalFormat("#.#");
                binding.balance.setText(form.format(Float.parseFloat(binding.totalConnectWidth.getText().toString()) - iDepth));
                getTotalTonValue();

                for (int i = 0; i < penetrationAbsractCommonAdapter.data.size(); i++) {
                    if (Float.parseFloat(penetrationAbsractCommonAdapter.data.get(i).getPenetrationValue()) == 0) {
                        tonAbsractCommonAdapter.data.get(i).setValue(String.valueOf(calDanish(Float.parseFloat("0"))));
                    } else {
                        tonAbsractCommonAdapter.data.get(i).setValue(String.valueOf(calDanish(Float.parseFloat(penetrationAbsractCommonAdapter.data.get(i).getPenetrationValue()))));
                    }
                }
                tonAbsractCommonAdapter.notifyDataSetChanged();

                //if (dDepth < iDepth) {
                   /* ControllActivity.super.showBasicOneBtnPopup(null, "관입 깊이가 천공깊이보다 많은 수가 입력되었습니다. 이대로 진행하시겠습니까?")
                            .setNegativeButton("아니오", new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    binding.intrusionDepth.setText("");
                                    dialog.dismiss();
                                }
                            }).setPositiveButton("예", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            dialog.dismiss();
                        }
                    }).show();*/
                // }
                binding.drillingDepth.setText(binding.intrusionDepth.getText().toString());
            }
        });

        binding.totalConnectWidth.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                Log.e("HJLEE", "asdlkjasdlkasd");
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                Log.e("HJLEE", "asdlkjasdlkasd");
            }

            @Override
            public void afterTextChanged(Editable s) {
                String totalConnectWidth;
                String intrusionDepth;
                if (binding.totalConnectWidth.getText().toString().length() == 0) {
                    totalConnectWidth = "0";
                } else {
                    totalConnectWidth = binding.totalConnectWidth.getText().toString();
                }
                if (binding.intrusionDepth.getText().toString().length() == 0) {
                    intrusionDepth = "0";
                } else {
                    intrusionDepth = binding.intrusionDepth.getText().toString();
                }

                float balance = Float.parseFloat(totalConnectWidth) - Float.parseFloat(intrusionDepth);
                DecimalFormat form = new DecimalFormat("#.#");
                binding.balance.setText(form.format(balance));

            }
        });

        binding.managedStandart.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                binding.managedStandart.setError(null);
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                sharedPrefManager.putStringExtra(SharedPrefKeys.SHARED_PILE_MANAGED_STANDARD, s.toString());
                if (!s.toString().matches("")) {
                    try {
                        float avg = Float.valueOf(s.toString());
                    } catch (NumberFormatException e) {
                        binding.managedStandart.setText(binding.managedStandart.getText().delete(binding.managedStandart.getText().length() - 1, binding.managedStandart.getText().length()));
                    }
                }


            }
        });

        //평균관입량
        binding.avgPenetrationValue.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (!s.toString().matches("")) {
                    float avg = Float.valueOf(s.toString());
                    float standard = Float.valueOf(binding.managedStandart.getText().toString());
                    float totPenValue = Float.valueOf(binding.totalPenetrationValue.getText().toString());
                    if (!binding.managedStandart.getText().toString().matches("")) {
                        try {
                            String lastPenetrationValue = penetrationAbsractCommonAdapter.data.get(penetrationAbsractCommonAdapter.data.size() - 1).getPenetrationValue();
                            float flastPenetrationValue = Float.parseFloat(lastPenetrationValue);
                            if (!binding.managedStandart.getText().toString().matches("")) {
                                if (avg <= standard) {
                                    if (flastPenetrationValue <= standard) {

                                        if (getFivePenatrationValue() != null) {
                                            if (totPenValue <= getFivePenatrationValue()) {
                                                setManagedFlagStatus(1);
                                            } else {
                                                setManagedFlagStatus(2);
                                            }
                                        } else {
                                            setManagedFlagStatus(1);
                                        }

                                    } else {
                                        setManagedFlagStatus(2);
                                    }
                                } else {
                                    setManagedFlagStatus(2);
                                }
                            }
                        } catch (Exception e) {

                            if (!binding.managedStandart.getText().toString().matches("")) {
                                if (avg <= standard) {
                                    setManagedFlagStatus(1);
                                } else {
                                    setManagedFlagStatus(2);
                                }
                            }
                        }

                    }
                }
            }
        });

        binding.drillingDepth.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                sharedPrefManager.putStringExtra(SharedPrefKeys.SHARED_DRILLING_DEPTH, s.toString());
            }
        });


        binding.intrusionDepth.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                sharedPrefManager.putStringExtra(SharedPrefKeys.SHARED_INTRUSCION_DEPTH, s.toString());
            }
        });

        if (keyboardTarget != null) {
            keyboardTarget.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {

                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    Log.e("HJLEE", "onTextChanged : " + s.toString());
                }

                @Override
                public void afterTextChanged(Editable s) {
                    Log.e("HJLEE", "afterTextChanged");
                    keyboardTarget.setError(null);
                }
            });
        }

        binding.fileType.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                binding.fileType.setError(null);
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                sharedPrefManager.putStringExtra(SharedPrefKeys.SHARED_PILE_TYPE, s.toString());
            }
        });
        //파일종류
        binding.fileType.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus) {
                    showOpenDialog(ControllActivity.this, binding.fileType, "파일종류를 입력하세요.");
                }
                binding.fileType.clearFocus();
            }
        });
        //공법
        binding.method.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus) {
                    showOpenDialog(ControllActivity.this, binding.method, "공법을 입력하세요.");
                }
                binding.method.clearFocus();
            }
        });
        //파일규격
        binding.pileStandard.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {


                if (hasFocus) {
                    showOpenDialog(ControllActivity.this, binding.pileStandard, "파일규격을 입력하세요.");
                }
                binding.pileStandard.clearFocus();

            }
        });

        binding.crossSection.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View view, boolean hasFocus) {
                if (hasFocus) {
                    showOpenDialog(ControllActivity.this, binding.crossSection, "파일단면을 입력하세요.");
                }
                binding.crossSection.clearFocus();
            }
        });

        binding.modulusElasticity.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View view, boolean hasFocus) {
                if (hasFocus) {
                    showOpenDialog(ControllActivity.this, binding.modulusElasticity, "탄성계수를 입력하세요.");
                }
                binding.modulusElasticity.clearFocus();
            }
        });

        binding.hammaEfficiency.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View view, boolean hasFocus) {
                if (hasFocus) {
                    showOpenDialog(ControllActivity.this, binding.hammaEfficiency, "헤머효율을 입력하세요.");
                }
                binding.hammaEfficiency.clearFocus();
            }
        });

        if(controllerVer == 1){
            binding.pileNo.setOnFocusChangeListener(new View.OnFocusChangeListener() {
                @Override
                public void onFocusChange(View v, boolean hasFocus) {
                    if (hasFocus) {
                        showOpenDialog(ControllActivity.this, binding.pileNo, "파일번호를 입력하세요.");
                    }
                    binding.pileNo.clearFocus();
                }
            });
        }
        //VERSION B


        //위치
        binding.location.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus) {
                    showOpenDialog(ControllActivity.this, binding.location, "위치를 입력하세요.");
                }
                binding.location.clearFocus();
            }
        });


        //위치
        binding.bigo.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus) {
                    showOpenDialog(ControllActivity.this, binding.bigo, "비고 내용을 입력하세요.");
                }
                binding.bigo.clearFocus();
            }
        });

        binding.method.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                binding.method.setError(null);
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                sharedPrefManager.putStringExtra(SharedPrefKeys.SHARED_PILE_METHOD, s.toString());
            }
        });

        binding.pileStandard.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                binding.pileStandard.setError(null);
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                sharedPrefManager.putStringExtra(SharedPrefKeys.SHARED_PILE_STANDARD, s.toString());

            }
        });

        binding.location.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                binding.location.setError(null);
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                sharedPrefManager.putStringExtra(SharedPrefKeys.SHARED_PILE_LOCATION, s.toString());
            }
        });
        //setPieceSharedValue();

        try{
            List<SndCount> countList = dbHandlerOfSndCount.findByAll();
            if(countList != null){

                if(countList.size() == 0){
                    List<SndCount> emptyList = new ArrayList<SndCount>();
                    emptyList.add(new SndCount("0회전송"));
                    countListSpiinerAdapter = new ArrayAdapter<SndCount>(this, R.layout.spinner_item_big_text, emptyList);
                }else{
                    countListSpiinerAdapter = new ArrayAdapter<SndCount>(this, R.layout.spinner_item_big_text, countList);
                }
                countListSpiinerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                binding.sndCountTvSp.setAdapter(countListSpiinerAdapter);
                binding.sndCountTvSp.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                        binding.sndCountTvSp.setSelection(0);
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {

                    }
                });
            }
        }catch (Exception e){

        }

        dbHandlerOfSndCount.deleteNotToday();
        binding.autoSpinner.setSelection(sharedPrefManager.getIntExtra(SharedPrefKeys.SHARED_AUTO_SPINNER_INDEX));
        binding.autoSpinnerSec.setSelection(sharedPrefManager.getIntExtra(SharedPrefKeys.SHARED_AUTO_SPINNER_SEC_INDEX));
        // sharedPrefManager.getIntExtra(SharedPrefKeys.SHARED_AUTO_SPINNER_SEC_INDEX);

        new CheckMissReportThread().start();
        //END onCreated
    }



    private synchronized void checkSendServer() {
        int saveReportCount = dbHandlerReport.getCount();
        if (saveReportCount > 0) {
            if (isOnline()) {
                sendSqlightToServer();
            }
            runOnUiThread(new Runnable() {
                public void run() {
                    Toast.makeText(getApplicationContext(), "미 업로드 건수 " + dbHandlerReport.getCount() + " 건이 존재합니다.", Toast.LENGTH_LONG).show();
                }
            });
        }
    }


    private void sendSqlightToServer() {
        String reportIdx;
        List<Report> list = dbHandlerReport.select();
        String[] reportIdxs = new String[list.size()];
        int i = 0;
        for (Report report : list) {
            reportIdx = report.getReportIdx();
            report.setPiece(dbHandlerOfPiece.selectOne(report.getReportIdx()));
            //report.setTons(dbHandlerOfFallMeter.selectOne(report.getReportIdx()));
            report.setPenetrations(dbHandlerPenetration.selectOne(report.getReportIdx()));
            report.setReportIdx(null);
            reportIdxs[i] = reportIdx;
            i++;
            //Log.e("ERRORTEST", "report : " + report);
            //presenter.doSendReportOfConnectNetwork(objToList(report), reportIdxs);
        }
        presenter.doSendReportOfConnectNetwork(list, reportIdxs);
    }

    private List<Report> objToList(Report report){
        List<Report> list = new ArrayList<Report>();
        list.add(report);
        return list;
    }

    @Override
    public void sendResultAtConnectNetwork(Boolean domain, String[] reportIdxs) {
        if (domain) {
            dbHandlerReport.updateUploadState(reportIdxs);
            setMissTranMessage(dbHandlerReport.getCount());
        }
    }

    @Override
    public void sendFailedAtConnectNetwork() {
        Toast.makeText(getApplicationContext(), "서버가 응답하지않습니다.", Toast.LENGTH_SHORT).show();
    }


    private void setSpinner() {
        ArrayAdapter<String> mSpinnerAdapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, getResources().getStringArray(R.array.autoCheckCount));
        mSpinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.autoSpinner.setAdapter(mSpinnerAdapter);
        binding.autoSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                sharedPrefManager.putIntExtra(SharedPrefKeys.SHARED_AUTO_SPINNER_INDEX, position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });


        ArrayAdapter<String> autoCheckSecAdapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, getResources().getStringArray(R.array.autoCheckSec));
        autoCheckSecAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.autoSpinnerSec.setAdapter(autoCheckSecAdapter);
        binding.autoSpinnerSec.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                sharedPrefManager.putIntExtra(SharedPrefKeys.SHARED_AUTO_SPINNER_SEC_INDEX, position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
    }

    private static IntentFilter makeGattUpdateIntentFilter() {
        final IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(BLEManager.ACTION_GATT_CONNECTED);
        intentFilter.addAction(BLEManager.ACTION_GATT_DISCONNECTED);
        intentFilter.addAction(BLEManager.ACTION_GATT_SERVICES_DISCOVERED);
        intentFilter.addAction(BLEManager.ACTION_DATA_AVAILABLE);
        intentFilter.addAction(BLEManager.ACTION_SIMDO_DATA_AVAILABLE);
        intentFilter.addAction(BLEManager.ACTION_DROP_DATA_AVAILABLE);
        return intentFilter;
    }

    private void updateConnectionState(final boolean enable) {

        setBluetoothStatus(false, "ED-SIMDO");
        setBluetoothStatus(false, "ED-BT");
        setBluetoothStatus(false, "ED-DROP");

        List<BluetoothDevice>  connectedDevices = bleManager.getConnectedDevices();
        for (BluetoothDevice conDevice: connectedDevices) {
            Log.e("CONDVC", conDevice.getName());
            if(conDevice.getName().equals("ED-DROP")){
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        setBluetoothStatus(true, "ED-DROP");
                    }
                });
            }else if(conDevice.getName().equals("ED-SIMDO")){
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        setBluetoothStatus(true, "ED-SIMDO");
                    }
                });
            }else if(conDevice.getName().contains("ED-BT")){
                connected = enable;
                Log.e("QWEQWEQWE", "connected : " + connected);
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {

                        setBluetoothStatus(true, "ED-BT");
                    }
                });
            }
        }
        // Log.e("HJLEE" , "connectedDevices.size() : " + enable);
       /* if(!enable){
            setBluetoothStatus(false, "ED-BT");
            setBluetoothStatus(false, "ED-SIMDO");
        }*/

    }

    //측정버튼
    public void onClickBtnMeasure(View view) {

        //측정버튼을 연속으로 누르지 못하게 하기 위한 로직
        if (SystemClock.elapsedRealtime() - mBTConnectionStartTime < 2500) {
            //Toast.makeText(getApplicationContext(), "측정기가 준비중입니다.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (SystemClock.elapsedRealtime() - mLastClickTime < 1000) {
            Toast.makeText(getApplicationContext(), "2번클릭 방지", Toast.LENGTH_SHORT).show();
            return;
        }
        mLastClickTime = SystemClock.elapsedRealtime();

        if (!binding.currentDatetime.equals(DateUtil.getCurrentDateTime())) {
            binding.currentDatetime.setText(DateUtil.getCurrentDateTime());
        }

        try {
            errorMessagehandler.removeCallbacksAndMessages(null);
        } catch (Exception e) {}


        boolean result = doMeasureValidation();
        if (result) {

            if (!connected) {
                AlertDialog.Builder builder = new AlertDialog.Builder(ControllActivity.this);
                builder.setMessage("블루투스에 연결되지 않았습니다.");
                builder.setPositiveButton("확인", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dg, int which) {
                        dg.dismiss();
                    }
                });
                builder.setNegativeButton("취소", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                    }
                });
                //AlertDialog alertDialog = builder.create();
                //alertDialog.show();
                AlertDialog dialog = builder.show();
                TextView textView = (TextView) dialog.findViewById(android.R.id.message);
                textView.setTextSize(60);
            } else {
                //measureStartTime = System.currentTimeMillis();
                measureResult = true;
                if (count == 0) {
                    showDialog("영점 측정중");
                } else {
                    showDialog((penetrationAbsractCommonAdapter.data.size() + 1) + " 회 측정중");
                }
                Handler handler = new Handler();
                handler.postDelayed(new Runnable() {
                    public void run() {
                        writeCharacteristic();

                        errorMessagehandler = new Handler();
                        errorMessagehandler.postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                measureResult = false;
                                if (dialog.isShowing()) {
                                    dialog.dismiss();
                                    runOnUiThread(new Runnable() {
                                        @Override
                                        public void run() {
                                            errorBuilder.show();
                                        }
                                    });
                                }
                                errorMessagehandler.removeCallbacksAndMessages(null);
                            }
                        }, 6000);
                    }
                }, 0);
            }
        }
        //리셋을 한다.
        //dropResetCharacteristic();
        //maxDropValue = 0;

    }





    private double calDanish(float S) {

        if (S < 0) {
            S = Math.abs(S);
        }

        float EH = Float.parseFloat(Utill.stringNullCheck(binding.hammaEfficiency.getText().toString()) ? binding.hammaEfficiency.getText().toString() : "0");
        float WR = Float.parseFloat(Utill.stringNullCheck(binding.hammaT.getText().toString()) ? binding.hammaT.getText().toString() : "0");
        float H = Float.parseFloat(Utill.stringNullCheck(binding.fallMeter.getText().toString()) ? binding.fallMeter.getText().toString() : "0");
        float L = Float.parseFloat(Utill.stringNullCheck(binding.intrusionDepth.getText().toString()) ? binding.intrusionDepth.getText().toString() : "0");
        float A = Float.parseFloat(Utill.stringNullCheck(binding.crossSection.getText().toString()) ? binding.crossSection.getText().toString() : "0");
        float E = Float.parseFloat(Utill.stringNullCheck(binding.modulusElasticity.getText().toString()) ? binding.modulusElasticity.getText().toString() : "0");

        double RU = MathUtill.calDanish(EH, WR, (H * 100), (L * 100), A, E, (S / 10));
        if (Double.isInfinite(RU)) {
            return 0;
        } else if (Double.isNaN(RU)) {
            return 0;
        } else {
            //  return RU;
            //return String.valueOf((RU * 9.8) / 3);
            //return Double.parseDouble(String.format("%.0f",(RU * 9.8) / 3));
            return Double.parseDouble(String.format("%.0f",(RU * 9.8)));
        }
    }

    private double calDanish() {

        float S = Float.parseFloat(Utill.stringNullCheck(binding.avgPenetrationValue.getText().toString()) ? binding.avgPenetrationValue.getText().toString() : "0");
        float EH = Float.parseFloat(Utill.stringNullCheck(binding.hammaEfficiency.getText().toString()) ? binding.hammaEfficiency.getText().toString() : "0");
        float WR = Float.parseFloat(Utill.stringNullCheck(binding.hammaT.getText().toString()) ? binding.hammaT.getText().toString() : "0");
        float H = Float.parseFloat(Utill.stringNullCheck(binding.fallMeter.getText().toString()) ? binding.fallMeter.getText().toString() : "0");
        float L = Float.parseFloat(Utill.stringNullCheck(binding.intrusionDepth.getText().toString()) ? binding.intrusionDepth.getText().toString() : "0");
        float A = Float.parseFloat(Utill.stringNullCheck(binding.crossSection.getText().toString()) ? binding.crossSection.getText().toString() : "0");
        float E = Float.parseFloat(Utill.stringNullCheck(binding.modulusElasticity.getText().toString()) ? binding.modulusElasticity.getText().toString() : "0");

        double RU = MathUtill.calDanish(EH, WR, (H * 100), (L * 100), A, E, (S / 10));
        if (Double.isInfinite(RU)) {
            return 0;
        } else if (Double.isNaN(RU)) {
            return 0;
        } else {
            //return RU;
            //return (RU * 9.8) / 3;
            //return Double.parseDouble(String.format("%.0f",(RU * 9.8) / 3));
            return Double.parseDouble(String.format("%.0f",(RU * 9.8)));
        }
    }

    private void showDialog(String meggage) {
        dialog = new ProgressDialog(ControllActivity.this);
        dialog.setCancelable(false);
        dialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);
        dialog.setMessage(getBigText(meggage));
        dialog.show();
    }

    public void sendSqlinght() {

        Report report = new Report();
        report.setDeviceIdx(sharedPrefManager.getIntExtra(SharedPrefKeys.SHARED_DEVICE_IDX));
        report.setCurrentDateTime(DateUtil.getCurrentDateTime());

        report.setPileType(binding.fileType.getText().toString());
        report.setMethod(binding.method.getText().toString());
        report.setLocation(binding.location.getText().toString());
        report.setPileNo(binding.pileNo.getText().toString());
        report.setPileStandard(binding.pileStandard.getText().toString());
        report.setDrillingDepth(binding.drillingDepth.getText().toString());
        report.setIntrusionDepth(binding.intrusionDepth.getText().toString());
        report.setBalance(Float.parseFloat(binding.balance.getText().toString()));
        report.setConnectLength(binding.connectLength.getText().toString());
        report.setManagedStandard(binding.managedStandart.getText().toString());
        report.setAvgPenetrationValue(binding.avgPenetrationValue.getText().toString());
        report.setTotalPenetrationValue(binding.totalPenetrationValue.getText().toString());
        report.setHammaT(binding.hammaT.getText().toString());
        report.setFallMeter(binding.fallMeter.getText().toString());
        report.setTotalConnectWidth(binding.totalConnectWidth.getText().toString());
        List<Piece> pieceList = new ArrayList<Piece>();
        for (Penetration list : pieceAbsractCommonAdapter.data) {
            pieceList.add(new Piece(list.getPenetrationNumber(), list.getPenetrationValue()));
        }
        report.setPiece(pieceList);
        report.setPenetrations(getTotalPenetrationValueList());
        report.setUltimateBearingCapacity(binding.ultimateBearingCapacity.getText().toString());
        report.setCrossSection(binding.crossSection.getText().toString());
        report.setHammaEfficiency(binding.hammaEfficiency.getText().toString());
        report.setModulusElasticity(binding.modulusElasticity.getText().toString());
        report.setBigo(binding.bigo.getText().toString());

        Log.e("HJLEE", "report : " + report);


        UUID one = UUID.randomUUID();
        boolean result = dbHandlerReport.insertReport(report, one.toString());
        for (com.wooti.tech.domain.report.Penetration list : getTotalPenetrationValueList()) {
            dbHandlerPenetration.insertPenetration(new SqlPenetration(list, one.toString()));
        }
        for (Piece piece : pieceList) {
            dbHandlerOfPiece.insertPiece(new SqlPiece(piece, one.toString()));
        }

       /* for (Ton ton : tonList) {
            dbHandlerOfFallMeter.insertPiece(new SqlFallMeter(ton, one.toString()));
        }*/
        sendResult(true);

    }


    private void sendServer() {

        Report report = new Report();
        report.setDeviceIdx(sharedPrefManager.getIntExtra(SharedPrefKeys.SHARED_DEVICE_IDX));
        report.setCurrentDateTime(DateUtil.getCurrentDateTime());

        report.setPileType(binding.fileType.getText().toString());
        report.setMethod(binding.method.getText().toString());
        report.setLocation(binding.location.getText().toString());
        report.setPileNo(binding.pileNo.getText().toString());
        report.setPileStandard(binding.pileStandard.getText().toString());
        report.setDrillingDepth(binding.drillingDepth.getText().toString());
        report.setIntrusionDepth(binding.intrusionDepth.getText().toString());
        report.setBalance(Float.parseFloat(binding.balance.getText().toString()));
        report.setConnectLength(binding.connectLength.getText().toString());
        report.setManagedStandard(binding.managedStandart.getText().toString());
        report.setAvgPenetrationValue(binding.avgPenetrationValue.getText().toString());
        report.setTotalPenetrationValue(binding.totalPenetrationValue.getText().toString());
        report.setHammaT(binding.hammaT.getText().toString());
        report.setFallMeter(binding.fallMeter.getText().toString());
        report.setTotalConnectWidth(binding.totalConnectWidth.getText().toString());
        List<Piece> pieceList = new ArrayList<Piece>();


        for (Penetration list : pieceAbsractCommonAdapter.data) {
            pieceList.add(new Piece(list.getPenetrationNumber(), list.getPenetrationValue()));
        }

        report.setPiece(pieceList);
        report.setPenetrations(getTotalPenetrationValueList());
        report.setUltimateBearingCapacity(binding.ultimateBearingCapacity.getText().toString());
        report.setCrossSection(binding.crossSection.getText().toString());
        report.setHammaEfficiency(binding.hammaEfficiency.getText().toString());
        report.setModulusElasticity(binding.modulusElasticity.getText().toString());
        report.setBigo(binding.bigo.getText().toString());

        Gson gson = new Gson(); // Or use new GsonBuilder().create();
        String json = gson.toJson(report);
        Log.e("REPORT", "report : " + json);

        if (isOnline()) {
            presenter.doSendReport(report);
        } else {
            UUID one = UUID.randomUUID();
            boolean result = dbHandlerReport.insertReport(report, one.toString());
            for (com.wooti.tech.domain.report.Penetration list : getTotalPenetrationValueList()) {
                dbHandlerPenetration.insertPenetration(new SqlPenetration(list, one.toString()));
            }
            for (Piece piece : pieceList) {
                dbHandlerOfPiece.insertPiece(new SqlPiece(piece, one.toString()));
            }
            sendResult(true);
        }
    }

    public String generateNewItem(int length) {
        return (length + 1) + "회";
    }


    @Override
    protected BaseActivity<ControllActivity> getActivityClass() {
        return ControllActivity.this;
    }

    @Override
    public void setPenetrationItems(List<Penetration> penetrationItems) {

        penetrationAbsractCommonAdapter = new AbsractCommonAdapter<Penetration>(ControllActivity.this, penetrationItems) {

            PenetrationListviewItemBinding adapterBinding;

            @Override
            protected View getUserEditView(final int position, View convertView, ViewGroup parent) {
                if (convertView == null) {
                    convertView = penetrationAbsractCommonAdapter.inflater.inflate(R.layout.penetration_listview_item, null);
                    adapterBinding = DataBindingUtil.bind(convertView);
                    adapterBinding.setDomain(penetrationAbsractCommonAdapter.data.get(position));
                    convertView.setTag(adapterBinding);
                } else {
                    adapterBinding = (PenetrationListviewItemBinding) convertView.getTag();
                    adapterBinding.setDomain(penetrationAbsractCommonAdapter.data.get(position));
                }


                adapterBinding.value.setTag(adapterBinding.value.getKeyListener());
                adapterBinding.value.setKeyListener(null);
                adapterBinding.value.setOnFocusChangeListener(new View.OnFocusChangeListener() {
                    @Override
                    public void onFocusChange(View v, boolean hasFocus) {
                        final EditText editText = (EditText) v;
                        final int sdk = android.os.Build.VERSION.SDK_INT;
                        keyboardTarget = editText;
                        if (hasFocus) {
                            if (sdk < android.os.Build.VERSION_CODES.JELLY_BEAN) {
                                editText.setBackgroundDrawable(ContextCompat.getDrawable(getApplicationContext(), R.drawable.common_focus_edit_text));
                            } else {
                                editText.setBackground(ContextCompat.getDrawable(getApplicationContext(), R.drawable.common_focus_edit_text));
                            }

                        } else {
                            if (sdk < android.os.Build.VERSION_CODES.JELLY_BEAN) {
                                editText.setBackgroundDrawable(ContextCompat.getDrawable(getApplicationContext(), R.drawable.common_edit_text));
                            } else {
                                editText.setBackground(ContextCompat.getDrawable(getApplicationContext(), R.drawable.common_edit_text));
                            }
                        }
                    }
                });


                adapterBinding.value.addTextChangedListener(new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                    }

                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {
                    }

                    @Override
                    public void afterTextChanged(Editable edit) {
                        float totalValue = 0;
                        int realSize = 1;
                        for (int i = 0; i < penetrationAbsractCommonAdapter.data.size(); i++) {
                            realSize = i + 1;
                            totalValue += Float.valueOf(penetrationAbsractCommonAdapter.data.get(i).getPenetrationValue());
                        }
                        getTotalPenetrationValue();
                    }
                });

                return adapterBinding.getRoot();
            }

        };
        binding.penetrationListview.setAdapter(penetrationAbsractCommonAdapter);

    }

    @Override
    public void setPieceListview(List<Penetration> penetrationItems) {
        pieceAbsractCommonAdapter = new AbsractCommonAdapter<Penetration>(ControllActivity.this, penetrationItems) {

            PieceListviewItemBinding adapterBinding;

            @Override
            protected View getUserEditView(final int position, View convertView, ViewGroup parent) {

                Penetration item = pieceAbsractCommonAdapter.data.get(position);

                if (convertView == null) {
                    convertView = pieceAbsractCommonAdapter.inflater.inflate(R.layout.piece_listview_item, null);
                    adapterBinding = DataBindingUtil.bind(convertView);
                    //adapterBinding.setDomain(pieceAbsractCommonAdapter.data.get(position));
                    convertView.setTag(adapterBinding);
                } else {
                    adapterBinding = (PieceListviewItemBinding) convertView.getTag();

                }

                adapterBinding.setDomain(item);


                adapterBinding.value.setTag(adapterBinding.value.getKeyListener());
                adapterBinding.value.setKeyListener(null);
                adapterBinding.value.setOnFocusChangeListener(new View.OnFocusChangeListener() {
                    @Override
                    public void onFocusChange(View v, boolean hasFocus) {
                        final EditText editText = (EditText) v;
                        final int sdk = android.os.Build.VERSION.SDK_INT;
                        keyboardTarget = editText;
                        if (hasFocus) {
                            if (sdk < android.os.Build.VERSION_CODES.JELLY_BEAN) {
                                editText.setBackgroundDrawable(ContextCompat.getDrawable(getApplicationContext(), R.drawable.common_focus_edit_text));
                            } else {
                                editText.setBackground(ContextCompat.getDrawable(getApplicationContext(), R.drawable.common_focus_edit_text));
                            }

                        } else {
                            if (sdk < android.os.Build.VERSION_CODES.JELLY_BEAN) {
                                editText.setBackgroundDrawable(ContextCompat.getDrawable(getApplicationContext(), R.drawable.common_edit_text));
                            } else {
                                editText.setBackground(ContextCompat.getDrawable(getApplicationContext(), R.drawable.common_edit_text));
                            }
                        }

                    }
                });

                adapterBinding.value.addTextChangedListener(new TextWatcher() {
                    /*@Override
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {

                        if (item == pieceAbsractCommonAdapter.data.get(0)) {
                            // Log.e("HJLEE", "size : " + pieceAbsractCommonAdapter.data.size());

                            for (int i = 0; i < pieceAbsractCommonAdapter.data.size(); i++) {
                                getPieseEditText(i).setError(null);
                            }
                        } else {
                            getPieseEditText(0).setError(null);
                            getPieseEditText(position).setError(null);
                        }

                    }*/

                    private EditText getPieseEditTextByItem(Penetration targetItem) {
                        for (int i = 0; i < pieceAbsractCommonAdapter.data.size(); i++) {
                            if (pieceAbsractCommonAdapter.data.get(i) == targetItem) {
                                View child = binding.pieceListview.getChildAt(i);
                                if (child != null) {
                                    return child.findViewById(R.id.value);
                                }
                            }
                        }
                        return null;
                    }

                    @Override
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {

                        // 첫 번째 아이템(item이 첫 번째 데이터인지 확인)
                        if (position == 0) {
                            // 모든 EditText 에러 초기화
                            for (int i = 0; i < pieceAbsractCommonAdapter.data.size(); i++) {
                                EditText et = getPieseEditTextByItem(pieceAbsractCommonAdapter.data.get(i));
                                if (et != null) et.setError(null);
                            }
                        } else {
                            // 첫 번째와 현재 item만 에러 초기화
                            EditText first = getPieseEditTextByItem(pieceAbsractCommonAdapter.data.get(0));
                            EditText current = getPieseEditTextByItem(item);
                            if (first != null) first.setError(null);
                            if (current != null) current.setError(null);
                        }
                    }

                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {

                    }

                    /*@Override
                    public void afterTextChanged(Editable s) {


                        float totalValue = 0;
                        float penertationValue = 0;
                        int connectionLength = 0;


                        try {
                            //여기서 에러
                            if(!s.toString().equals("")){
                                Double.parseDouble(s.toString());
                            }
                        } catch (NumberFormatException e) {
                            try {
                                //여기서 에러
                                keyboardTarget.setText(keyboardTarget.getText().delete(keyboardTarget.getText().length() - 1, keyboardTarget.getText().length()));
                            } catch (IndexOutOfBoundsException ex) {

                            } catch (Exception e1) {

                            }
                        }


                        try {

                            for (int i = 0; i < pieceAbsractCommonAdapter.data.size(); i++) {

                                try {
                                    penertationValue = Float.parseFloat(pieceAbsractCommonAdapter.data.get(i).getPenetrationValue().trim() == "" ? "0" : pieceAbsractCommonAdapter.data.get(i).getPenetrationValue().trim());
                                } catch (Exception e) {
                                    penertationValue = Float.parseFloat("0");
                                }

                                if (!pieceAbsractCommonAdapter.data.get(i).getPenetrationValue().isEmpty() && penertationValue > 0) {
                                    totalValue += penertationValue;
                                } else {
                                    //Log.e("PTEST", i + "번째 값을 지움");
                                    //pieceAbsractCommonAdapter.data.get(i).setPenetrationValue("");
                                }

                                for (int j = 0; j < pieceAbsractCommonAdapter.data.size(); j++) {
                                    if (pieceAbsractCommonAdapter.data.get(j).getPenetrationValue().length() > 0) {
                                        connectionLength++;
                                    }
                                }
                                int length = connectionLength / pieceAbsractCommonAdapter.data.size();
                                if (length > 0) {
                                    binding.connectLength.setText(String.valueOf(length - 1));
                                } else {
                                    binding.connectLength.setText(String.valueOf(length));
                                }
                            }


                            if (position == 0) {

                                if (s.toString().length() > 0) {
                                    float value = 0;
                                    try {
                                        value = Float.parseFloat(s.toString() == "" ? "0" : s.toString());
                                        if (value < totalValue) {
                                            if (keyboardTarget.getText().length() > 0) {
                                                totalValue -= value;
                                                keyboardTarget.setText(keyboardTarget.getText().delete(keyboardTarget.getText().length() - 1, keyboardTarget.getText().length()));
                                            }
                                        }
                                    } catch (NumberFormatException e) {
                                        if (!s.toString().contains(".")) {
                                            try {
                                                keyboardTarget.setText(keyboardTarget.getText().delete(keyboardTarget.getText().length() - 1, keyboardTarget.getText().length()));
                                            } catch (IndexOutOfBoundsException ex) {

                                            }
                                        }
                                    }
                                }
                            } else {

                                if (!pieceAbsractCommonAdapter.data.get(0).getPenetrationValue().matches("")) {

                                    if (keyboardTarget.getText().length() > 0) {
                                        try {
                                            totalValue -= Float.parseFloat(s.toString() == "" ? "0" : s.toString());
                                        } catch (NumberFormatException e) {
                                        }
                                        keyboardTarget.setText(keyboardTarget.getText().delete(keyboardTarget.getText().length() - 1, keyboardTarget.getText().length()));
                                    }
                                }
                            }

                            try{
                                binding.totalConnectWidth.setText(String.valueOf(Math.round(totalValue * 10) / 10.0));
                            }catch (Exception e){
                                e.printStackTrace();
                            }

                        } catch (NumberFormatException e) {
                            try {
                                //Log.e("HJLEE", " 11 ");
                                keyboardTarget.setText(keyboardTarget.getText().delete(keyboardTarget.getText().length() - 1, keyboardTarget.getText().length()));
                            } catch (IndexOutOfBoundsException ex) {

                            }
                        }
                        savePieces();
                    }*/


                    @Override
                    public void afterTextChanged(Editable s) {

                        Log.e("PDAMPC", "position : " + position);

                        EditText currentEditText = adapterBinding.value; // 현재 아이템 EditText
                        boolean isFirstItem = (position == 0);

                        // 입력값이 숫자인지 체크
                        try {
                            if (!s.toString().isEmpty()) {
                                Double.parseDouble(s.toString());
                            }
                        } catch (NumberFormatException e) {
                            if (keyboardTarget.getText().length() > 0) {
                                keyboardTarget.setText(keyboardTarget.getText().delete(keyboardTarget.getText().length() - 1, keyboardTarget.getText().length()));
                            }
                            return; // 잘못된 입력이면 종료
                        }

                        // 전체 합계 계산 & 값이 있는 아이템 개수 세기
                        int filledCount = 0;
                        boolean firstItemHasValue = false;
                        boolean otherItemsHaveValue = false;

                        for (int i = 0; i < pieceAbsractCommonAdapter.data.size(); i++) {
                            Penetration p = pieceAbsractCommonAdapter.data.get(i);
                            if (!p.getPenetrationValue().trim().isEmpty()) {
                                if(!p.getPenetrationValue().equals("0") ) { // 0 이상은 제외){
                                    filledCount++;
                                }
                                if (i == 0) firstItemHasValue = true;
                                else otherItemsHaveValue = true;
                            }
                        }

                        // **첫 번째 아이템과 나머지 아이템 간의 입력 배타 처리**
                        if (isFirstItem && otherItemsHaveValue) {
                            // 다른 줄에 값이 이미 있으면 첫 번째 줄 입력 불가
                            if (keyboardTarget.getText().length() > 0) {
                                keyboardTarget.setText("");
                                return;
                            }
                        } else if (!isFirstItem && firstItemHasValue) {
                            // 첫 번째 줄에 값이 이미 있으면 다른 줄 입력 불가
                            if (keyboardTarget.getText().length() > 0) {
                                keyboardTarget.setText("");
                                return;
                            }
                        }

                        // 연결 길이 = 입력된 아이템 수 - 1
                        int connectionLength = Math.max(0, filledCount - 1);
                        binding.connectLength.setText(String.valueOf(connectionLength));

                        // 총합 계산
                        float totalValue = 0f;
                        for (Penetration p : pieceAbsractCommonAdapter.data) {
                            try {
                                float val = Float.parseFloat(p.getPenetrationValue().trim().isEmpty() ? "0" : p.getPenetrationValue().trim());
                                totalValue += val;
                            } catch (Exception ignored) {}
                        }

                        binding.totalConnectWidth.setText(String.valueOf(Math.round(totalValue * 10) / 10.0));

                        savePieces();
                    }
                });
                return adapterBinding.getRoot();
            }
        };
        binding.pieceListview.setAdapter(pieceAbsractCommonAdapter);
        pieceAbsractCommonAdapter.registerDataSetObserver(new DataSetObserver() {
            @Override
            public void onChanged() {
                savePieces();
            }

            @Override
            public void onInvalidated() {
                super.onInvalidated();
            }
        });
    }


/*
    public void onClickAddCenperPiece(View view) {

        if (pieceAbsractCommonAdapter.data.size() >= 7) {
            //Toast.makeText(getApplicationContext(), "더이상 추가 할 수 없습니다.", Toast.LENGTH_LONG).show();
        } else {
            pieceAbsractCommonAdapter.data.add(pieceAbsractCommonAdapter.data.size() - 1, new Penetration("중단", ""));
            pieceAbsractCommonAdapter.notifyDataSetChanged();
        }

    }
*/

    public void onClickAddCenperPiece(View view) {
        // 최대 개수 제한
        if (pieceAbsractCommonAdapter.data.size() >= 7) {
            Toast.makeText(getApplicationContext(), "더이상 추가할 수 없습니다.", Toast.LENGTH_LONG).show();
            return;
        }

        // 마지막 직전에 삽입
        int insertIndex = Math.max(0, pieceAbsractCommonAdapter.data.size() - 1);
        pieceAbsractCommonAdapter.data.add(insertIndex, new Penetration("중단", ""));

        pieceAbsractCommonAdapter.notifyDataSetChanged();

        binding.pieceListview.post(() -> binding.pieceListview.smoothScrollToPosition(pieceAbsractCommonAdapter.data.size() - 1));
    }

    public void onClickDeleteCenperPiece(View view) {


        //Log.e("PDAMV2" , "length : " + pieceAbsractCommonAdapter.data.size());

        /*for (int i = 1; i < pieceAbsractCommonAdapter.data.size(); i++) {

            View child = binding.pieceListview.getChildAt(i);
            @SuppressLint("WrongViewCast")
            EditText et = (EditText) child.findViewById(R.id.value);
            TextView textView = (TextView) child.findViewById(R.id.name);

            if (textView.getText().toString().equals("중단")) {
                pieceAbsractCommonAdapter.data.remove(i);
                pieceAbsractCommonAdapter.notifyDataSetChanged();
                // binding.connectLength.setText(String.valueOf(i - 1));
                break;
            }
        }*/

        for (int i = 1; i < pieceAbsractCommonAdapter.data.size(); i++) {
            Penetration item = pieceAbsractCommonAdapter.data.get(i);
            if ("중단".equals(item.getPenetrationNumber())) {
                pieceAbsractCommonAdapter.data.remove(i);
                pieceAbsractCommonAdapter.notifyDataSetChanged();
                return; // 첫 번째 발견만 삭제
            }
        }


        /*
        my
        int totalConnectionLength = 0;
        float totalConnectionWidth = 0;
        for (int i = 1; i < pieceAbsractCommonAdapter.data.size(); i++) {
            if (!pieceAbsractCommonAdapter.data.get(i).getPenetrationValue().isEmpty()) {
                totalConnectionLength++;
                totalConnectionWidth += Float.parseFloat(pieceAbsractCommonAdapter.data.get(i).getPenetrationValue());
            }
        }
        if (totalConnectionLength > 0) {
            binding.connectLength.setText(String.valueOf(totalConnectionLength - 1));
        } else {
            binding.connectLength.setText(String.valueOf(0));
        }

        binding.totalConnectWidth.setText(String.valueOf(totalConnectionWidth));*/

        /* chat gpt */
        int connectLength = 0;
        float totalConnectWidth = 0f;

        // penetrationValue 가 유효한 데이터 개수
        int validCount = 0;

        for (int i = 0; i < pieceAbsractCommonAdapter.data.size(); i++) {
            String penetration = pieceAbsractCommonAdapter.data.get(i).getPenetrationValue();

            if (penetration != null && !penetration.isEmpty()) {
                try {
                    float value = Float.parseFloat(penetration);
                    if (value > 0 && !penetration.equals("0") ) { // 0 이상은 제외
                        validCount++;
                        totalConnectWidth += value;
                    }
                } catch (NumberFormatException e) {
                    // 숫자 변환 실패 시 무시
                }
            }
        }

        // 연결부위 개수 = (유효한 데이터 개수 - 1), 단 음수는 0 처리
        connectLength = Math.max(0, validCount - 1);

        // UI 반영
        binding.connectLength.setText(String.valueOf(connectLength));
        binding.totalConnectWidth.setText(String.valueOf(totalConnectWidth));
    }


    public void setMissTranMessage(final int saveReportCount){
        runOnUiThread(new Runnable() {
            public void run() {
                binding.missDataCount.setText(saveReportCount > 0 ? "미전송 " + saveReportCount + "건" : "");
            }
        });
    }

    @Override
    public void sendResult(Boolean domain) {
        Toast.makeText(getApplicationContext(), "전송완료!" + domain, Toast.LENGTH_LONG).show();
        try{
            int sndCount = dbHandlerOfSndCount.getCount();
            String insertText = (sndCount + 1 ) + "회전송-" + (binding.pileNo.getText().toString() != null ? binding.pileNo.getText().toString() : "") + "-" + (binding.intrusionDepth.getText().toString() != null ? binding.intrusionDepth.getText().toString() : "") ;
            dbHandlerOfSndCount.insert(new SndCount(insertText));
            List<SndCount> countList = dbHandlerOfSndCount.findByAll();
            countListSpiinerAdapter.clear();
            countListSpiinerAdapter.addAll(countList);
            countListSpiinerAdapter.notifyDataSetChanged();
        }catch (Exception e){

        }
        resetController();
        checkSendServer();
        setMissTranMessage(dbHandlerReport.getCount());
    }

    @Override
    public void setTonItems(List<Ton> list) {

        tonAbsractCommonAdapter = new AbsractCommonAdapter<Ton>(ControllActivity.this, list) {

            TonListviewItemBinding adapterBinding;

            @Override
            protected View getUserEditView(final int position, View convertView, ViewGroup parent) {
                if (convertView == null) {
                    convertView = tonAbsractCommonAdapter.inflater.inflate(R.layout.ton_listview_item, null);
                    adapterBinding = DataBindingUtil.bind(convertView);
                    adapterBinding.setDomain(tonAbsractCommonAdapter.data.get(position));
                    convertView.setTag(adapterBinding);
                } else {
                    adapterBinding = (TonListviewItemBinding) convertView.getTag();
                    adapterBinding.setDomain(tonAbsractCommonAdapter.data.get(position));
                }

                adapterBinding.value.addTextChangedListener(new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                    }

                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {
                    }

                    @Override
                    public void afterTextChanged(Editable edit) {
                        /** 2024-11-13일 낙하높이 측정을 위해 아래 내용을 주석처리함. **/
                        //float totalValue = 0;
                        //int realSize = 1;
                        //for (int i = 0; i < tonAbsractCommonAdapter.data.size(); i++) {
                        //    realSize = i + 1;
                        //    totalValue += Float.valueOf(tonAbsractCommonAdapter.data.get(i).getValue());
                        //}
                        //getTotalTonValue();
                    }
                });
                return adapterBinding.getRoot();
            }
        };
        binding.tonListview.setAdapter(tonAbsractCommonAdapter);
    }


    @Override
    public void doOffLineSend() {

    }

    private void shakeItBaby() {
        if (Build.VERSION.SDK_INT >= 26) {
            ((Vibrator) getSystemService(VIBRATOR_SERVICE)).vibrate(VibrationEffect.createOneShot(150, 5));
        } else {
            ((Vibrator) getSystemService(VIBRATOR_SERVICE)).vibrate(150);
        }
    }


    public void onClickPadOneClick(View view) {
        try {
            if (keyboardTarget != null) {
                shakeItBaby();
                keyboardTarget.setText(keyboardTarget.getText().toString() + "1");
            }
        } catch (Exception e) {

        }


    }

    public void onClickPadTwoClick(View view) {
        try {
            if (keyboardTarget != null) {
                shakeItBaby();
                keyboardTarget.setText(keyboardTarget.getText().toString() + "2");
            }
        } catch (Exception e) {
        }

    }

    public void onClickPadThreeClick(View view) {
        try {
            if (keyboardTarget != null) {
                shakeItBaby();
                keyboardTarget.setText(keyboardTarget.getText().toString() + "3");
            }
        } catch (Exception e) {
        }

    }

    public void onClickPadFourClick(View view) {
        try {
            if (keyboardTarget != null) {
                shakeItBaby();
                keyboardTarget.setText(keyboardTarget.getText().toString() + "4");
            }
        } catch (Exception e) {
        }

    }

    public void onClickPadFiveClick(View view) {
        try {
            if (keyboardTarget != null) {
                shakeItBaby();
                keyboardTarget.setText(keyboardTarget.getText().toString() + "5");
            }
        } catch (Exception e) {
        }

    }

    public void onClickPadSixClick(View view) {
        try {
            if (keyboardTarget != null) {
                shakeItBaby();
                keyboardTarget.setText(keyboardTarget.getText().toString() + "6");
            }
        } catch (Exception e) {
        }

    }

    public void onClickPadSevenClick(View view) {
        try {
            if (keyboardTarget != null) {
                shakeItBaby();
                keyboardTarget.setText(keyboardTarget.getText().toString() + "7");
            }
        } catch (Exception e) {
        }

    }

    public void onClickPadEightClick(View view) {
        try {
            if (keyboardTarget != null) {
                shakeItBaby();
                keyboardTarget.setText(keyboardTarget.getText().toString() + "8");
            }
        } catch (Exception e) {
        }

    }

    public void onClickPadNineClick(View view) {
        try {
            if (keyboardTarget != null) {
                shakeItBaby();
                keyboardTarget.setText(keyboardTarget.getText().toString() + "9");
            }
        } catch (Exception e) {
        }

    }

    public void onClickPadCommaClick(View view) {
        try {
            if (keyboardTarget != null) {
                shakeItBaby();
                keyboardTarget.setText(keyboardTarget.getText().toString() + ".");
            }
        } catch (Exception e) {
        }

    }

    public void onClickPadZeroClick(View view) {
        try {
            if (keyboardTarget != null) {
                shakeItBaby();
                keyboardTarget.setText(keyboardTarget.getText().toString() + "0");
            }
        } catch (Exception e) {
        }

    }

    public void onClickPadDelClick(View view) {
        try {
            if (keyboardTarget != null) {
                if (keyboardTarget.getText().length() > 0) {
                    shakeItBaby();
                    keyboardTarget.setText(keyboardTarget.getText().delete(keyboardTarget.getText().length() - 1, keyboardTarget.getText().length()));
                }
            }
        } catch (Exception e) {
        }

    }

    public void onClickPadClrClick(View view) {
        try {
            if (keyboardTarget != null) {
                shakeItBaby();
                if (binding.clearBtn.getText().equals("C")) {
                    keyboardTarget.setText("");
                } else if (binding.clearBtn.getText().equals("-")) {
                    keyboardTarget.setText(keyboardTarget.getText().toString() + "-");
                }
            }
        } catch (Exception e) {

        }
    }

    private void setMeasureBtnBackgroudchange(String color) {
        if (color == "red") {
            // binding.btnMeasure.setBackgroundColor(getResources().getColor(R.color.colorRed));
        } else if (color == "green") {
            final int sdk = android.os.Build.VERSION.SDK_INT;
            if (sdk < android.os.Build.VERSION_CODES.JELLY_BEAN) {
                binding.btnMeasure.setBackgroundDrawable(ContextCompat.getDrawable(getApplicationContext(), R.drawable.custom_bl_rect_btn));
                binding.autoStartMeasureBtn.setBackgroundDrawable(ContextCompat.getDrawable(getApplicationContext(), R.drawable.custom_bl_rect_btn));
            } else {
                binding.btnMeasure.setBackground(ContextCompat.getDrawable(getApplicationContext(), R.drawable.custom_bl_rect_btn));
                binding.autoStartMeasureBtn.setBackground(ContextCompat.getDrawable(getApplicationContext(), R.drawable.custom_bl_rect_btn));
            }
        }
    }

    public void getTotalPenetrationValue() {

        int limitSize = limitCount;
        int size = penetrationAbsractCommonAdapter.data.size();

        float totalValue = 0;
        if (size > limitSize) {
            int start = size - limitSize;
            for (int i = start; i < penetrationAbsractCommonAdapter.data.size(); i++) {
                totalValue += Float.parseFloat(penetrationAbsractCommonAdapter.data.get(i).getPenetrationValue());
            }
        } else {
            for (int i = 0; i < penetrationAbsractCommonAdapter.data.size(); i++) {
                totalValue += Float.parseFloat(penetrationAbsractCommonAdapter.data.get(i).getPenetrationValue());
            }
        }
        DecimalFormat form = new DecimalFormat("#.#");
        binding.totalPenetrationValue.setText(String.valueOf(form.format(totalValue)));
        if (size > limitSize) {
            binding.avgPenetrationValue.setText(String.valueOf(form.format(totalValue / limitSize)));
        } else {
            binding.avgPenetrationValue.setText(String.valueOf(form.format(totalValue / size)));
        }

    }

    public void getTotalTonValue() {
        binding.ultimateBearingCapacity.setText(String.valueOf(calDanish()));
    }


    public List<com.wooti.tech.domain.report.Penetration> getTotalPenetrationValueList() {

        int limitSize = limitCount;
        List<com.wooti.tech.domain.report.Penetration> list = new ArrayList<com.wooti.tech.domain.report.Penetration>();
        int size = penetrationAbsractCommonAdapter.data.size();
        float totalValue = 0;
        if (size > limitSize) {
            int start = size - limitSize;
            for (int i = start; i < penetrationAbsractCommonAdapter.data.size(); i++) {
                totalValue += Float.parseFloat(penetrationAbsractCommonAdapter.data.get(i).getPenetrationValue());
                list.add(new com.wooti.tech.domain.report.Penetration(penetrationAbsractCommonAdapter.data.get(i).getPenetrationNumber(), penetrationAbsractCommonAdapter.data.get(i).getPenetrationValue()));
            }
        } else {
            for (int i = 0; i < penetrationAbsractCommonAdapter.data.size(); i++) {
                totalValue += Float.parseFloat(penetrationAbsractCommonAdapter.data.get(i).getPenetrationValue());
                list.add(new com.wooti.tech.domain.report.Penetration(penetrationAbsractCommonAdapter.data.get(i).getPenetrationNumber(), penetrationAbsractCommonAdapter.data.get(i).getPenetrationValue()));
            }
        }
        return list;
    }


    /*public List<com.wooti.tech.domain.Ton> getTotalTonValueList() {

        int limitSize = limitCount;
        List<com.wooti.tech.domain.Ton> list = new ArrayList<com.wooti.tech.domain.Ton>();
        int size = tonAbsractCommonAdapter.data.size();
        float totalValue = 0;
        if (size > limitSize) {
            int start = size - limitSize;
            for (int i = start; i < tonAbsractCommonAdapter.data.size(); i++) {
                totalValue += Float.parseFloat(tonAbsractCommonAdapter.data.get(i).getValue());
                list.add(new com.wooti.tech.domain.Ton(penetrationAbsractCommonAdapter.data.get(i).getPenetrationNumber(), tonAbsractCommonAdapter.data.get(i).getValue()));
            }
        } else {
            for (int i = 0; i < tonAbsractCommonAdapter.data.size(); i++) {
                totalValue += Float.parseFloat(tonAbsractCommonAdapter.data.get(i).getValue());
                list.add(new com.wooti.tech.domain.Ton(penetrationAbsractCommonAdapter.data.get(i).getPenetrationNumber(),tonAbsractCommonAdapter.data.get(i).getValue()));
            }
        }
        return list;
    }*/


    public void onClickPadSendClick(View view) {

        if (SystemClock.elapsedRealtime() - mLastClickSendTime < 1000) {
            Toast.makeText(getApplicationContext(), "2번클릭 방지", Toast.LENGTH_SHORT).show();
            return;
        }
        mLastClickSendTime = SystemClock.elapsedRealtime();

        if (!binding.currentDatetime.getText().equals(DateUtil.getCurrentDateTime())) {
            binding.currentDatetime.setText(DateUtil.getCurrentDateTime());
        }

        float avg = 0;
        float standard = 0;
        try {
            avg = Float.valueOf(binding.avgPenetrationValue.getText().toString());
            standard = Float.valueOf(binding.managedStandart.getText().toString());
            errorMessagehandler.removeCallbacksAndMessages(null);
        } catch (Exception e) {

        }
        boolean result = doValidation();
        if (result) {

            if (binding.balance.getText().toString().length() > 0) {
                float balance = Float.parseFloat(binding.balance.getText().toString());
                if (balance < 0) {
                    AlertDialog.Builder builder = new AlertDialog.Builder(ControllActivity.this);
                    builder.setMessage("공삭공입니다.\n이대로 진행하시겠습니까?");
                    builder.setPositiveButton("확인", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dg, int which) {

                            if (penetrationAbsractCommonAdapter.data.size() < limitCount) {
                                AlertDialog.Builder builder = new AlertDialog.Builder(ControllActivity.this);
                                builder.setMessage("측정횟수가 " + limitCount + "회 미만입니다.\n그래도 전송하시겠습니까?");
                                builder.setPositiveButton("확인", new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface dg, int which) {

                                        if (dialog == null) {
                                            dialog = new ProgressDialog(ControllActivity.this);
                                        }
                                        dialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);
                                        dialog.setMessage(getBigText("서버에 전송중입니다."));
                                        dialog.show();
                                        Handler handler = new Handler();
                                        handler.postDelayed(new Runnable() {
                                            public void run() {
                                                dialog.dismiss();
                                            }
                                        }, 3000);
                                        sendServer();
                                        dg.dismiss();
                                    }
                                });
                                builder.setNegativeButton("취소", new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface dialog, int which) {
                                        dialog.dismiss();
                                    }
                                });
                                //AlertDialog alertDialog = builder.create();
                                //alertDialog.show();
                                AlertDialog alertDialog = builder.show();
                                //alertDialog.show();
                                TextView textView = (TextView) alertDialog.findViewById(android.R.id.message);
                                textView.setTextSize(44);
                            } else if (penetrationAbsractCommonAdapter.data.size() == 0) {
                                AlertDialog.Builder builder = new AlertDialog.Builder(ControllActivity.this);
                                builder.setMessage("측정된 데이터가 없습니다.\n 관입량을 측정해 주세요.");
                                builder.setPositiveButton("확인", new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface dg, int which) {
                                        dg.dismiss();
                                    }
                                });
                                //AlertDialog alertDialog = builder.create();
                                //alertDialog.show();
                                AlertDialog alertDialog = builder.show();
                                //alertDialog.show();
                                TextView textView = (TextView) alertDialog.findViewById(android.R.id.message);
                                textView.setTextSize(4444);
                            } else if (binding.managedFlagText.getText().toString().equals("관리기준 이상입니다.")) {
                                AlertDialog.Builder builder = new AlertDialog.Builder(ControllActivity.this);
                                builder.setMessage("관입량이 관리기준 이상입니다.\n그래도 전송하시겠습니까?");
                                builder.setPositiveButton("확인", new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface dg, int which) {
                                        if (dialog == null) {
                                            dialog = new ProgressDialog(ControllActivity.this);
                                        }
                                        dialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);
                                        dialog.setMessage(getBigText("서버에 전송중입니다."));
                                        dialog.show();
                                        Handler handler = new Handler();
                                        handler.postDelayed(new Runnable() {
                                            public void run() {
                                                dialog.dismiss();
                                            }
                                        }, 3000);
                                        sendServer();
                                        dg.dismiss();
                                    }
                                });
                                builder.setNegativeButton("취소", new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface dialog, int which) {
                                        dialog.dismiss();
                                    }
                                });

                                AlertDialog alertDialog = builder.show();
                                TextView textView = (TextView) alertDialog.findViewById(android.R.id.message);
                                textView.setTextSize(40);
                            } else {

                                if (dialog == null) {
                                    dialog = new ProgressDialog(ControllActivity.this);
                                }
                                dialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);
                                dialog.setMessage(getBigText("서버에 전송중입니다."));
                                dialog.show();
                                Handler handler = new Handler();
                                handler.postDelayed(new Runnable() {
                                    public void run() {
                                        dialog.dismiss();
                                    }
                                }, 3000);
                                sendServer();
                            }
                            dg.dismiss();
                        }
                    });
                    builder.setNegativeButton("취소", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            dialog.dismiss();
                        }
                    });
                    AlertDialog alertDialog = builder.show();
                    TextView textView = (TextView) alertDialog.findViewById(android.R.id.message);
                    textView.setTextSize(48);

                } else if (penetrationAbsractCommonAdapter.data.size() < limitCount) {
                    AlertDialog.Builder builder = new AlertDialog.Builder(ControllActivity.this);
                    builder.setMessage("측정횟수가 " +limitCount+"회 미만입니다.\n그래도 전송하시겠습니까?");
                    builder.setPositiveButton("확인", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dg, int which) {
                            if (dialog == null) {
                                dialog = new ProgressDialog(ControllActivity.this);
                            }
                            dialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);
                            dialog.setMessage(getBigText("서버에 전송중입니다."));
                            dialog.show();
                            Handler handler = new Handler();
                            handler.postDelayed(new Runnable() {
                                public void run() {
                                    dialog.dismiss();
                                }
                            }, 3000);
                            sendServer();
                            dg.dismiss();
                        }
                    });
                    builder.setNegativeButton("취소", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            dialog.dismiss();
                        }
                    });
                    AlertDialog alertDialog = builder.show();
                    //alertDialog.show();
                    TextView textView = (TextView) alertDialog.findViewById(android.R.id.message);
                    textView.setTextSize(44);


                } else if (penetrationAbsractCommonAdapter.data.size() == 0) {
                    AlertDialog.Builder builder = new AlertDialog.Builder(ControllActivity.this);
                    builder.setMessage("측정된 데이터가 없습니다.\n관입량을 측정해 주세요.");
                    builder.setPositiveButton("확인", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dg, int which) {
                            dg.dismiss();
                        }
                    });

                    AlertDialog alertDialog = builder.show();
                    TextView textView = (TextView) alertDialog.findViewById(android.R.id.message);
                    textView.setTextSize(44);

                } else if (avg > standard) {
                    AlertDialog.Builder builder = new AlertDialog.Builder(ControllActivity.this);
                    builder.setMessage("관입량이 관리기준 이상입니다.\n그래도 전송하시겠습니까?");
                    builder.setPositiveButton("확인", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dg, int which) {
                            if (dialog == null) {
                                dialog = new ProgressDialog(ControllActivity.this);
                            }
                            dialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);
                            dialog.setMessage(getBigText("서버에 전송중입니다."));
                            dialog.show();
                            Handler handler = new Handler();
                            handler.postDelayed(new Runnable() {
                                public void run() {
                                    dialog.dismiss();
                                }
                            }, 3000);
                            sendServer();
                            dg.dismiss();
                        }
                    });
                    builder.setNegativeButton("취소", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            dialog.dismiss();
                        }
                    });

                    AlertDialog alertDialog = builder.show();
                    TextView textView = (TextView) alertDialog.findViewById(android.R.id.message);
                    textView.setTextSize(40);
                } else {
                    if (dialog == null) {
                        dialog = new ProgressDialog(ControllActivity.this);
                    }
                    dialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);
                    dialog.setMessage(getBigText("서버에 전송중입니다."));
                    dialog.show();
                    Handler handler = new Handler();
                    handler.postDelayed(new Runnable() {
                        public void run() {
                            dialog.dismiss();
                        }
                    }, 3000);
                    sendServer();
                }
            }
        }
    }


    private boolean doMeasureValidation() {

        if (binding.fileType.getText().length() == 0) {
            showEditTextError(binding.fileType, "필수 입력요소입니다.", true);
            isAllWrite = false;
            return false;
            //공법
        } else if (binding.method.getText().length() == 0) {
            showEditTextError(binding.method, "필수 입력요소입니다.", true);
            isAllWrite = false;
            return false;

            //파일규격
        } else if (binding.pileStandard.getText().length() == 0) {
            showEditTextError(binding.pileStandard, "필수 입력요소입니다.", true);
            isAllWrite = false;
            return false;
            //위치
        } else if (binding.location.getText().length() == 0) {
            showEditTextError(binding.location, "필수 입력요소입니다.", true);
            isAllWrite = false;
            return false;
            //헤머무게
        } else if (binding.hammaT.getText().length() == 0) {
            showEditTextError(binding.hammaT, "필수 입력요소입니다.", true);
            isAllWrite = false;
            return false;
            //낙하높이
        } else if (binding.fallMeter.getText().length() == 0) {
            showEditTextError(binding.fallMeter, "필수 입력요소입니다.", true);
            isAllWrite = false;
            return false;
            //관리기준
        } else if (binding.managedStandart.getText().length() == 0) {
            showEditTextError(binding.managedStandart, "필수 입력요소입니다.", true);
            isAllWrite = false;
            return false;
        } else if (binding.hammaEfficiency.getText().length() == 0) {
            showEditTextError(binding.hammaEfficiency, "필수 입력요소입니다.", true);
            isAllWrite = false;
            return false;
        }

        isAllWrite = true;
        return true;
    }

    private boolean doValidation() {
        //resetEditText();
        //파일종류
        if (binding.fileType.getText().length() == 0) {
            showEditTextError(binding.fileType, "필수 입력요소입니다.", true);
            isAllWrite = false;
            return false;
            //공법
        } else if (binding.method.getText().length() == 0) {
            showEditTextError(binding.method, "필수 입력요소입니다.", true);
            isAllWrite = false;
            return false;

            //파일규격
        } else if (binding.pileStandard.getText().length() == 0) {
            showEditTextError(binding.pileStandard, "필수 입력요소입니다.", true);
            isAllWrite = false;
            return false;

            //위치
        } else if (binding.location.getText().length() == 0) {
            showEditTextError(binding.location, "필수 입력요소입니다.", true);
            isAllWrite = false;
            return false;

            //헤머무게
        } else if (binding.hammaT.getText().length() == 0) {
            showEditTextError(binding.hammaT, "필수 입력요소입니다.", true);
            isAllWrite = false;
            return false;

            //낙하높이
        } else if (binding.fallMeter.getText().length() == 0) {
            showEditTextError(binding.fallMeter, "필수 입력요소입니다.", true);
            isAllWrite = false;
            return false;
            //관리기준
        } else if (binding.managedStandart.getText().length() == 0) {
            showEditTextError(binding.managedStandart, "필수 입력요소입니다.", true);
            isAllWrite = false;
            return false;
        } else if (binding.hammaEfficiency.getText().length() == 0) {
            showEditTextError(binding.hammaEfficiency, "필수 입력요소입니다.", true);
            isAllWrite = false;
            return false;
       /* } else if (binding.screw.getText().length() == 0) {
            showEditTextError(binding.screw, "필수 입력요소입니다.", true);
            isAllWrite = false;
            return false;
        } else if (binding.tacoStandard.getText().length() == 0) {
            showEditTextError(binding.tacoStandard, "필수 입력요소입니다.", true);
            isAllWrite = false;
            return false;
            //파일 넘버*/
        } else if (binding.pileNo.getText().length() == 0) {
            showEditTextError(binding.pileNo, "필수 입력요소입니다.", true);
            isAllWrite = false;
            return false;

            //관잎깊이

        } else if (binding.intrusionDepth.getText().length() == 0) {

            showEditTextError(binding.intrusionDepth, "필수 입력요소입니다.", true);
            isAllWrite = false;
            return false;


        } else if (!isEmptyAllPieseEditText()) {
            //모두 입력하지 않았다면?
            for (int i = 0; i < pieceAbsractCommonAdapter.data.size(); i++) {
                if (getPieseEditText(i).getText().length() == 0) {
                    showEditTextError(getPieseEditText(i), "입력요소", true);
                    isAllWrite = false;
                    return false;
                }
            }
        } else if (getPieseEditText(0).getText().length() == 0) {
            //단본이 입력되아있지 않음.
            getPieseEditText(0).setError(null);
            /*for (int i = 1; i < pieceAbsractCommonAdapter.data.size(); i++) {
                if (getPieseEditText(i).getText().length() == 0) {
                    showEditTextError(getPieseEditText(i), "입력요소", true);
                    isAllWrite = false;
                    return false;
                }

            }
            isAllWrite = true;
            return true;*/

            boolean hasInput = false;
            for (int i = 1; i < pieceAbsractCommonAdapter.data.size(); i++) {
                if (getPieseEditText(i) != null &&
                        getPieseEditText(i).getText() != null &&
                        getPieseEditText(i).getText().length() > 0) {
                    hasInput = true;
                    break; // 하나라도 입력 있으면 바로 종료
                }
            }

            if (hasInput) {
                isAllWrite = true;
                return true;
            } else {
                // 모두 비어있으면 에러 표시
                for (int i = 1; i < pieceAbsractCommonAdapter.data.size(); i++) {
                    if (getPieseEditText(i) != null) {
                        showEditTextError(getPieseEditText(i), "입력요소", true);
                    }
                }
                isAllWrite = false;
                return false;
            }

        } else if (getPieseEditText(0).getText().length() > 0) {
            //단본이 입력되있음..
            for (int i = 0; i < pieceAbsractCommonAdapter.data.size(); i++) {
                if (getPieseEditText(i) != null) {
                    getPieseEditText(i).setError(null);
                }

            }
            isAllWrite = true;
            return true;

            //천공깊이
        } else if (binding.drillingDepth.getText().length() == 0) {

            showEditTextError(binding.drillingDepth, "필수 입수력요소입니다.", true);
            isAllWrite = false;
            return false;
        }

        isAllWrite = true;
        return true;
    }




    /*public boolean isEmptyAllPieseEditText() {
        StringBuilder sb = new StringBuilder();
        if (pieceAbsractCommonAdapter.data.size() <= 0) {
            return false;
        } else {
            for (int i = 0; i < pieceAbsractCommonAdapter.data.size(); i++) {
                View view = binding.pieceListview.getChildAt(i);
                @SuppressLint("WrongViewCast")
                EditText et = (EditText) view.findViewById(R.id.value);
                if(et.getText() != null){
                    sb.append(et.getText().toString());
                }
                ////Log.e("PDAMV2", "et text : " + et.getText().toString());
                sb.append(et.getText().toString());

            }
            return sb.toString().length() > 0 ? true : false;
        }
    }*/


    public boolean isEmptyAllPieseEditText() {
        StringBuilder sb = new StringBuilder();

        if (pieceAbsractCommonAdapter.data.size() <= 0) {
            return false;
        } else {
            for (int i = 0; i < pieceAbsractCommonAdapter.data.size(); i++) {
                View view = binding.pieceListview.getChildAt(i);

                if (view == null) {
                    Log.e("ControllActivity", "Child view at index " + i + " is null!");
                    continue; // null이면 다음 반복으로
                }

                EditText et = view.findViewById(R.id.value);
                if (et == null) {
                    Log.e("ControllActivity", "EditText with id 'value' not found at index " + i);
                    continue;
                }

                String text = et.getText() != null ? et.getText().toString() : "";
                sb.append(text);
            }

            return sb.toString().length() > 0;
        }
    }

    public EditText getPieseEditText(int i) {
        try {
            View view = binding.pieceListview.getChildAt(i);
            @SuppressLint("WrongViewCast")
            EditText edittext = (EditText) view.findViewById(R.id.value);
            return edittext;
        } catch (Exception e) {
            return null;
        }
    }

    public void showEditTextError(EditText editText, String error, boolean enable) {
        editText.setError(error);
        editText.setFocusableInTouchMode(enable);
        editText.requestFocus();
    }

    public void setInterNetStatus(int status) {
        if (status == 1 || status == 2) {
            final int sdk = android.os.Build.VERSION.SDK_INT;
            if (sdk < android.os.Build.VERSION_CODES.JELLY_BEAN) {
                binding.connectInternet.setBackgroundDrawable(ContextCompat.getDrawable(getApplicationContext(), R.drawable.ic_green_network));
            } else {
                binding.connectInternet.setBackground(ContextCompat.getDrawable(getApplicationContext(), R.drawable.ic_green_network));
            }
        } else if (status == 3) {
            final int sdk = android.os.Build.VERSION.SDK_INT;
            if (sdk < android.os.Build.VERSION_CODES.JELLY_BEAN) {
                binding.connectInternet.setBackgroundDrawable(ContextCompat.getDrawable(getApplicationContext(), R.drawable.ic_red_network));
            } else {
                binding.connectInternet.setBackground(ContextCompat.getDrawable(getApplicationContext(), R.drawable.ic_red_network));
            }
        } else {
            final int sdk = android.os.Build.VERSION.SDK_INT;
            if (sdk < android.os.Build.VERSION_CODES.JELLY_BEAN) {
                binding.connectInternet.setBackgroundDrawable(ContextCompat.getDrawable(getApplicationContext(), R.drawable.ic_red_network));
            } else {
                binding.connectInternet.setBackground(ContextCompat.getDrawable(getApplicationContext(), R.drawable.ic_red_network));
            }
        }
    }



    public void setManagedFlagStatus(int status) {
        //binding.manageFlagLayout.setVisibility(View.VISIBLE);
        if (status == 0) {
            final int sdk = android.os.Build.VERSION.SDK_INT;
            if (sdk < android.os.Build.VERSION_CODES.JELLY_BEAN) {
                binding.managedFlag.setBackgroundDrawable(ContextCompat.getDrawable(getApplicationContext(), R.drawable.ic_red_up_arrow));
            } else {
                binding.managedFlag.setBackground(ContextCompat.getDrawable(getApplicationContext(), R.drawable.ic_red_up_arrow));
            }
        } else if (status == 1) {
            final int sdk = android.os.Build.VERSION.SDK_INT;
            if (sdk < android.os.Build.VERSION_CODES.JELLY_BEAN) {
                binding.managedFlag.setBackgroundDrawable(ContextCompat.getDrawable(getApplicationContext(), R.drawable.ic_arrow_downward_black_24dp));
                binding.managedFlagText.setText("관리기준");

                binding.btnSend.setBackgroundDrawable(ContextCompat.getDrawable(getApplicationContext(), R.drawable.custom_gr_btn));
                binding.btnMeasure.setBackgroundDrawable(ContextCompat.getDrawable(getApplicationContext(), R.drawable.custom_gr_rect_btn));
                binding.autoStartMeasureBtn.setBackgroundDrawable(ContextCompat.getDrawable(getApplicationContext(), R.drawable.custom_gr_rect_btn));
            } else {
                binding.managedFlag.setBackground(ContextCompat.getDrawable(getApplicationContext(), R.drawable.ic_arrow_downward_black_24dp));
                binding.managedFlagText.setText("관리기준");

                binding.btnSend.setBackground(ContextCompat.getDrawable(getApplicationContext(), R.drawable.custom_gr_btn));
                binding.btnMeasure.setBackground(ContextCompat.getDrawable(getApplicationContext(), R.drawable.custom_gr_rect_btn));
                binding.autoStartMeasureBtn.setBackground(ContextCompat.getDrawable(getApplicationContext(), R.drawable.custom_gr_rect_btn));
            }
        } else if (status == 2) {
            final int sdk = android.os.Build.VERSION.SDK_INT;
            if (sdk < android.os.Build.VERSION_CODES.JELLY_BEAN) {
                binding.managedFlag.setBackgroundDrawable(ContextCompat.getDrawable(getApplicationContext(), R.drawable.ic_red_up_arrow));
                binding.managedFlagText.setText("관리기준");

                binding.btnSend.setBackgroundDrawable(ContextCompat.getDrawable(getApplicationContext(), R.drawable.custom_gr_btn));
                binding.btnMeasure.setBackgroundDrawable(ContextCompat.getDrawable(getApplicationContext(), R.drawable.custom_gr_rect_btn));
                binding.autoStartMeasureBtn.setBackgroundDrawable(ContextCompat.getDrawable(getApplicationContext(), R.drawable.custom_gr_rect_btn));
            } else {
                binding.managedFlag.setBackground(ContextCompat.getDrawable(getApplicationContext(), R.drawable.ic_red_up_arrow));
                binding.managedFlagText.setText("관리기준");

                binding.btnSend.setBackground(ContextCompat.getDrawable(getApplicationContext(), R.drawable.custom_rd_btn));
                binding.btnMeasure.setBackground(ContextCompat.getDrawable(getApplicationContext(), R.drawable.custom_rd_rect_btn));
                binding.autoStartMeasureBtn.setBackground(ContextCompat.getDrawable(getApplicationContext(), R.drawable.custom_rd_rect_btn));
            }
        }
    }

    public void changeEditTextMode(final EditText editText) {
        editText.setTag(editText.getKeyListener());
        editText.setKeyListener(null);
        editText.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                final int sdk = android.os.Build.VERSION.SDK_INT;
                keyboardTarget = editText;
                if (hasFocus) {
                    if (sdk < android.os.Build.VERSION_CODES.JELLY_BEAN) {
                        editText.setBackgroundDrawable(ContextCompat.getDrawable(getApplicationContext(), R.drawable.common_focus_edit_text));
                    } else {
                        editText.setBackground(ContextCompat.getDrawable(getApplicationContext(), R.drawable.common_focus_edit_text));
                    }

                } else {
                    if (sdk < android.os.Build.VERSION_CODES.JELLY_BEAN) {
                        editText.setBackgroundDrawable(ContextCompat.getDrawable(getApplicationContext(), R.drawable.common_edit_text));
                    } else {
                        editText.setBackground(ContextCompat.getDrawable(getApplicationContext(), R.drawable.common_edit_text));
                    }
                }
            }
        });
    }


    public void changeEditTextModeFileNo(final EditText editText) {
        editText.setTag(editText.getKeyListener());
        editText.setKeyListener(null);
        editText.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                final int sdk = android.os.Build.VERSION.SDK_INT;
                keyboardTarget = editText;
                if (hasFocus) {
                    if (sdk < android.os.Build.VERSION_CODES.JELLY_BEAN) {
                        editText.setBackgroundDrawable(ContextCompat.getDrawable(getApplicationContext(), R.drawable.common_focus_edit_text));
                    } else {
                        editText.setBackground(ContextCompat.getDrawable(getApplicationContext(), R.drawable.common_focus_edit_text));
                    }
                    binding.clearBtn.setText("-");
                } else {
                    if (sdk < android.os.Build.VERSION_CODES.JELLY_BEAN) {
                        editText.setBackgroundDrawable(ContextCompat.getDrawable(getApplicationContext(), R.drawable.common_edit_text));
                    } else {
                        editText.setBackground(ContextCompat.getDrawable(getApplicationContext(), R.drawable.common_edit_text));
                    }
                    binding.clearBtn.setText("C");
                }
            }
        });
    }

    public void showDialogEditText() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(ControllActivity.this);
        EditText text = new EditText(ControllActivity.this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(24, 24, 24, 24);
        text.setLayoutParams(params);
        builder.setView(text);
        builder.setPositiveButton("확인", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        }).setNegativeButton("취소", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        }).show();
    }

    public void showOpenDialog(Context context) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        View view = LayoutInflater.from(context).inflate(R.layout.alert_layout, null);
        final EditText edit = (EditText) view.findViewById(R.id.edit_text);
        builder.setView(view);
        edit.setText(binding.location.getText().toString());
        builder.setPositiveButton("확인", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                binding.location.setText(edit.getText().toString());
                dialog.dismiss();
            }
        });
        builder.setNegativeButton("취소", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });
        AlertDialog alertDialog = builder.create();
        alertDialog.show();
        edit.post(new Runnable() {
            @Override
            public void run() {
                edit.setFocusableInTouchMode(true);
                edit.requestFocus();
                InputMethodManager imm = (InputMethodManager) getSystemService(getApplicationContext().INPUT_METHOD_SERVICE);
                imm.showSoftInput(edit, 0);
            }
        });
    }

    public void showOpenDialog(Context context, final EditText bEdit, String message) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        View view = LayoutInflater.from(context).inflate(R.layout.alert_layout, null);
        final EditText edit = (EditText) view.findViewById(R.id.edit_text);
        builder.setTitle(message);
        builder.setView(view);
        edit.setText(bEdit.getText().toString());
        builder.setPositiveButton("확인", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                bEdit.setText(edit.getText().toString());
                dialog.dismiss();
            }
        });
        builder.setNegativeButton("취소", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });
        AlertDialog alertDialog = builder.create();
        alertDialog.show();
        edit.post(new Runnable() {
            @Override
            public void run() {
                edit.setFocusableInTouchMode(true);
                edit.requestFocus();
                InputMethodManager imm = (InputMethodManager) getSystemService(getApplicationContext().INPUT_METHOD_SERVICE);
                imm.showSoftInput(edit, 0);
            }
        });
    }

    public void showSimpleDialog(Context context, String message) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle(message);
        builder.setPositiveButton("확인", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });
        builder.setNegativeButton("취소", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });
        AlertDialog alertDialog = builder.create();
        alertDialog.show();
    }


    public SpannableString getBigText(String message) {
        SpannableString ss1 = new SpannableString(message);
        ss1.setSpan(new RelativeSizeSpan(5f), 0, ss1.length(), 0);
        ss1.setSpan(new ForegroundColorSpan(getResources().getColor(R.color.colorPrimary)), 0, ss1.length(), 0);
        return ss1;
    }

    @Override
    public void onBackPressed() {
        long tempTime = System.currentTimeMillis();
        long intervalTime = tempTime - backPressedTime;
        if (0 <= intervalTime && FINISH_INTERVAL_TIME >= intervalTime) {
            super.onBackPressed();
        } else {
            backPressedTime = tempTime;
            Toast.makeText(getApplicationContext(), R.string.press_back_message, Toast.LENGTH_SHORT).show();
        }
    }

    public void onClickConnectBluetooth(View view) {
        Toast.makeText(getApplicationContext(),"BLE status change", Toast.LENGTH_SHORT).show();
        //updateConnectionState(true);

        scanRunning = false;
    }

    public boolean isOnline() {
        if (NetworkStatus.getConnectivityStatus(getApplicationContext()) != 1 && NetworkStatus.getConnectivityStatus(getApplicationContext()) != 2) {
            return false;
        } else {
            return true;
        }
    }


    public void onClickStartDrop(View view) {

        Toast.makeText(getApplicationContext(), "DROP RESET", Toast.LENGTH_SHORT).show();

        dropResetCharacteristic();
        maxDropValue = 0;
//dropResetCharacteristic();
        //

        /**cameraDialog.show();

         zeroBtn =(Button)cameraDialog.findViewById(R.id.stop);
         cameraCloseBtn =(Button)cameraDialog.findViewById(R.id.close);
         zeroBtn.setOnClickListener(new View.OnClickListener() {

        @Override
        public void onClick(View v) {
        cameraDialog.dismiss();
        onClickBtnMeasure(v);
        }
        });

         cameraCloseBtn.setOnClickListener(new View.OnClickListener() {

        @Override
        public void onClick(View v) {

        cameraDialog.dismiss();
        }
        });**/

    }
    public void onClickStartBalance(View view){

        doingBalanceCheck = true;

        //측정버튼을 연속으로 누르지 못하게 하기 위한 로직
        if (SystemClock.elapsedRealtime() - mBTConnectionStartTime < 2500) {
            //Toast.makeText(getApplicationContext(), "측정기가 준비중입니다.", Toast.LENGTH_SHORT).show();
            return;
        }
        //두번 클릭 하지 않기 위해 만든 로직
        if (SystemClock.elapsedRealtime() - mLastClickTime < 1000) {
            Toast.makeText(getApplicationContext(), "2번클릭 방지", Toast.LENGTH_SHORT).show();
            return;
        }

        mLastClickTime = SystemClock.elapsedRealtime();

        if (!binding.currentDatetime.equals(DateUtil.getCurrentDateTime())) {
            binding.currentDatetime.setText(DateUtil.getCurrentDateTime());
        }

        try {
            errorMessagehandler.removeCallbacksAndMessages(null);
        } catch (Exception e) {

        }


        if (!connected) {
            AlertDialog.Builder builder = new AlertDialog.Builder(ControllActivity.this);
            builder.setMessage("블루투스에 연결되지 않았습니다.");
            builder.setPositiveButton("확인", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dg, int which) {
                    dg.dismiss();
                }
            });
            builder.setNegativeButton("취소", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    dialog.dismiss();
                }
            });
            AlertDialog dialog = builder.show();
            TextView textView = (TextView) dialog.findViewById(android.R.id.message);
            textView.setTextSize(60);
        } else {

            showDialog("잔량 영점 측정중");

            Handler handler = new Handler();
            handler.postDelayed(new Runnable() {
                public void run() {
                    //측정 시작
                    writeCharacteristic();

                    errorMessagehandler = new Handler();
                    errorMessagehandler.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            //6초 후에 다이얼 로그가 떠있다면?
                            if (dialog.isShowing()) {
                                //기존 다이얼 로그를 닫고
                                dialog.dismiss();
                                runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        //측정기를 확인하세요라는 다이얼 로그를 띄운다.
                                        errorBuilder.show();
                                    }
                                });
                            }
                            errorMessagehandler.removeCallbacksAndMessages(null);
                        }
                    }, 6000);
                }
            }, 0);
        }
    }


    public void onClickStartSimdo(View view) {
        //현재위치
        binding.drillingDepth.setText("");
        //현재위치
        //binding.realtimeDrillingDepthCnt.setText("");
        //타코 CNT 원상태
        //binding.drillingDepthCnt.setText("");
        //심도 0;
        simdoMaxMeter = 0;
        //심도 카운트0;
        simdoMaxCount = 0;

        simdoResetCharacteristic();


        //        dropResetCharacteristic();


    }

    public void resetPiece(View view) {

        if (SystemClock.elapsedRealtime() - mLastClickTime < 1000) {
            //Toast.makeText(getApplicationContext(), "2번클릭 방지",Toast.LENGTH_SHORT).show();
            return;
        }
        mLastClickTime = SystemClock.elapsedRealtime();

        presenter.getPeiceItems();
        //합계 원상태
        binding.totalConnectWidth.setText("0");
        //용접개소 원상태
        binding.connectLength.setText("0");
        //관입깊이 원상태
        binding.intrusionDepth.setText("");
        //천공깊이 원상태
        binding.drillingDepth.setText("");
    }

    public Float getFivePenatrationValue() {
        //int limitSize = 5;
        int limitSize = limitCount;
        try {
            float standard = Float.valueOf(binding.managedStandart.getText().toString());
            float defaultValue;
            if (penetrationAbsractCommonAdapter.data.size() > limitSize) {
                defaultValue = limitSize * standard;
            } else {
                defaultValue = penetrationAbsractCommonAdapter.data.size() * standard;
            }
            Log.e("getFivePenatrationValue", defaultValue + "");
            return defaultValue;
        } catch (Exception e) {
            return null;
        }

    }

    public void startAutoMeasure(View view) {

        if (SystemClock.elapsedRealtime() - mLastClickTime < 1000) {
            Toast.makeText(getApplicationContext(), "2번클릭 방지", Toast.LENGTH_SHORT).show();
            return;
        }
        mLastClickTime = SystemClock.elapsedRealtime();

        if (!binding.currentDatetime.equals(DateUtil.getCurrentDateTime())) {
            binding.currentDatetime.setText(DateUtil.getCurrentDateTime());
        }

        try {
            errorMessagehandler.removeCallbacksAndMessages(null);
        } catch (Exception e) {

        }
        boolean result = doMeasureValidation();
        if (result) {
            if (!connected) {
                AlertDialog.Builder builder = new AlertDialog.Builder(ControllActivity.this);
                builder.setMessage("블루투스에 연결되지 않았습니다.");
                builder.setPositiveButton("확인", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dg, int which) {
                        dg.dismiss();
                    }
                });
                builder.setNegativeButton("취소", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                    }
                });
                //AlertDialog alertDialog = builder.create();
                //alertDialog.show();
                AlertDialog dialog = builder.show();
                TextView textView = (TextView) dialog.findViewById(android.R.id.message);
                textView.setTextSize(60);
            } else {
                //measureStartTime = System.currentTimeMillis();

                if (count == 0) {
                    AlertDialog.Builder builder = new AlertDialog.Builder(ControllActivity.this);
                    builder.setMessage("영점이 측정되지 않았습니다.");
                    builder.setPositiveButton("확인", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dg, int which) {
                            dg.dismiss();
                        }
                    });
                    builder.setNegativeButton("취소", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            dialog.dismiss();
                        }
                    });
                    //AlertDialog alertDialog = builder.create();
                    //alertDialog.show();

                    AlertDialog dialog = builder.show();
                    TextView textView = (TextView) dialog.findViewById(android.R.id.message);
                    textView.setTextSize(60);

                } else {

                    measureResult = true;
                    countDownInterval = Integer.parseInt(binding.autoSpinnerSec.getSelectedItem().toString().replaceAll("초", "").trim()) * 1000;
                    millisInFuture = Integer.parseInt(binding.autoSpinner.getSelectedItem().toString().replaceAll("회", "").trim());

                    Log.e("AUTOTEST", "countDownInterval : " + countDownInterval  +" , millisInFuture : "  + millisInFuture);

                    autoMeasureDialog = new AutoMeasureDialog(this, ControllActivity.this, millisInFuture , countDownInterval);
                    autoMeasureDialog.setCancelable(false);
                    autoMeasureDialog.getWindow().setGravity(Gravity.LEFT);
                    autoMeasureDialog.show();
                    autoMeasureDialog.onStart();
                }
            }
        }
    }


    @Override
    public void doMeasure(final String uuid) {

        Handler handler = new Handler(Looper.getMainLooper());
        handler.postDelayed(new Runnable() {
            public void run() {
                writeCharacteristic();

                errorMessagehandler = new Handler();
                errorMessagehandler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        if(measureResult){
                            if(uuid.equals(autoMeasureDialog.getCurrentUUID())){
                                doMeasureFailed();
                            }
                            errorMessagehandler.removeCallbacksAndMessages(null);
                        }
                    }
                }, 6000);
                //Timer mTimer = new Timer();
                //mTimer.schedule(mTask, 6000);
            }
        }, 0);
    }

    public void doMeasureFailed() {
        measureResult = false;
        autoMeasureDialog.onStop(null);
        errorBuilder.show();
    }

    public void stopReceiver(){
        measureResult = false;
    }


    private class CheckMissReportThread extends Thread {

        private static final String TAG = "ExampleThread";

        public CheckMissReportThread() {
            // 초기화 작업
        }
        public synchronized void run() { // 스레드에게 수행시킬 동작들 구현
            while (missReportThreadStatus){
                Log.e("HJLEE", "CheckMissReportThread ing....");
                try {
                    if(dbHandlerReport.getCount() > 0){
                        checkSendServer();
                    }
                    setMissTranMessage(dbHandlerReport.getCount());
                    //Thread.sleep((1000 * 60) * 5);
                    Thread.sleep(60000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
    }

}
