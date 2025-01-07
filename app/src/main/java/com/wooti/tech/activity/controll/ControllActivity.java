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
import android.widget.Button;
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
import com.wooti.tech.db.DBHandlerOfFallMeter;
import com.wooti.tech.db.DBHandlerOfPenetration;
import com.wooti.tech.db.DBHandlerOfPiece;
import com.wooti.tech.db.DBHandlerOfReport;
import com.wooti.tech.db.DBHandlerOfSndCount;
import com.wooti.tech.dialog.AutoMeasureDialog;
import com.wooti.tech.dialog.AutoMeasureDialogIn;
import com.wooti.tech.dialog.CameraDialog;
import com.wooti.tech.domain.Penetration;
import com.wooti.tech.domain.Report;
import com.wooti.tech.domain.SndCount;
import com.wooti.tech.domain.report.Piece;
import com.wooti.tech.domain.Ton;
import com.wooti.tech.domain.report.SqlFallMeter;
import com.wooti.tech.domain.report.SqlPenetration;
import com.wooti.tech.domain.report.SqlPiece;
import com.wooti.tech.dialog.sharedPref.SharedPrefKeys;
import com.wooti.tech.dialog.sharedPref.SharedPrefManager;
import com.wooti.tech.util.NetworkStatus;
import com.wooti.tech.dialog.CustomCountDownTimer;
import com.wooti.tech.util.util.DateUtil;
import com.wooti.tech.util.util.MathUtill;
import com.wooti.tech.util.util.Utill;

import java.io.File;
import java.lang.reflect.Type;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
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

    private DBHandlerOfFallMeter dbHandlerOfFallMeter;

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


    // Device scan callback.
    private BluetoothAdapter.LeScanCallback bludtoothScanCallback = new BluetoothAdapter.LeScanCallback() {

        @Override
        public void onLeScan(final BluetoothDevice device, final int rssi, byte[] scanRecord) {

            if(!scanRunning){
                return;
            }


            Log.e("SCAN", "SCAN중 : " + bleManager.getMap().size());

            if (device.getName() != null) {
                if(device.getName().contains("ED")) {

                    Log.e("HJLEE12", "SCAN중 : " + bleManager.getMap().size());

                    if(isAdd(device)){
                        if(device.getName().contains("ED-BT")) {

                            if(sharedBlueNo.equals("1")){
                                if (device.getAddress().equals("DA:8F:72:48:F9:05")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("2")){
                                if (device.getAddress().equals("D5:7A:35:0C:9F:A8")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("3")){
                                if (device.getAddress().equals("D5:81:42:A6:97:A3")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("4")){
                                if (device.getAddress().equals("E9:6D:41:30:49:AE")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("5")){
                                if (device.getAddress().equals("E4:CA:9C:34:A2:F9")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("6")){
                                if (device.getAddress().equals("E5:A8:D3:13:3B:7F")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("7")){
                                if (device.getAddress().equals("C8:F3:58:29:81:4F")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("8")){
                                if (device.getAddress().equals("D2:F5:DF:D3:FC:9B")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("9")){
                                if (device.getAddress().equals("E9:9B:9A:74:73:C1")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("10")){
                                if (device.getAddress().equals("EC:45:25:5E:EE:F1")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("11")){
                                if (device.getAddress().equals("E4:40:5C:37:AA:22")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("12")){
                                if (device.getAddress().equals("CB:B9:AD:7F:02:08")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("13")){
                                if (device.getAddress().equals("FE:19:EE:A0:50:59")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("14")){
                                if (device.getAddress().equals("E2:DF:94:8B:5B:16")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("15")){
                                if (device.getAddress().equals("D9:83:36:F9:A0:7B")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("16")){
                                if (device.getAddress().equals("E0:05:37:F9:8A:87")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("17")){
                                if (device.getAddress().equals("C2:BF:10:B5:FB:9E")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("18")){
                                if (device.getAddress().equals("FA:C8:51:42:87:16")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("19")){
                                if (device.getAddress().equals("ED:85:25:24:89:29")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("20")){
                                if (device.getAddress().equals("F8:82:B5:37:6F:FE")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("21")){
                                if (device.getAddress().equals("CE:4D:86:1E:DE:5D")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("22")){
                                if (device.getAddress().equals("C3:C9:14:AD:0D:3D")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("23")){
                                if (device.getAddress().equals("E4:0C:9D:B7:72:AC")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("24")){
                                if (device.getAddress().equals("DC:89:21:13:C8:40")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("25")){
                                if (device.getAddress().equals("D3:EB:81:BC:65:F3")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("26")){
                                if (device.getAddress().equals("EF:F0:41:D6:A3:DD")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("27")){
                                if (device.getAddress().equals("EE:A7:CB:58:06:04")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("28")){
                                if (device.getAddress().equals("CD:E2:5F:EB:1B:5A")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("29")){
                                if (device.getAddress().equals("EA:2A:0D:EC:26:28")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("30")){
                                if (device.getAddress().equals("D7:8F:33:DB:AF:85")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("31")){
                                if (device.getAddress().equals("E6:BA:44:A4:C0:99")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("32")){
                                if (device.getAddress().equals("DB:CF:E5:DB:9E:2F")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("33")){
                                if (device.getAddress().equals("C5:B8:C1:73:86:53")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("34")){
                                if (device.getAddress().equals("C6:C5:C3:D9:5F:CE")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("35")){
                                if (device.getAddress().equals("C2:1A:67:4F:39:35")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("36")){
                                if (device.getAddress().equals("D6:8D:91:AF:27:BC")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("37")){
                                if (device.getAddress().equals("DE:D6:96:57:D9:F8")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("38")){
                                if (device.getAddress().equals("D6:03:FE:9C:31:86")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("39")){
                                if (device.getAddress().equals("DD:D6:9B:3D:94:EE")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("40")){
                                if (device.getAddress().equals("CE:6A:22:47:CB:AA")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("41")){
                                if (device.getAddress().equals("E1:73:E7:75:81:C4")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("42")){
                                if (device.getAddress().equals("F9:F3:8D:A3:B4:BB")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("43")){
                                if (device.getAddress().equals("D1:AE:7A:E3:BA:78")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("44")){
                                if (device.getAddress().equals("E3:11:D8:61:6B:F4")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("45")){
                                if (device.getAddress().equals("C1:11:EC:FE:3C:71")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("46")){
                                if (device.getAddress().equals("ED:FA:DF:FC:9B:AC")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("47")){
                                if (device.getAddress().equals("E6:3E:5F:91:14:F7")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("48")){
                                if (device.getAddress().equals("E5:83:7F:DD:CF:9E")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("49")){
                                if (device.getAddress().equals("CA:17:C7:78:03:B5")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("50")){
                                if (device.getAddress().equals("DD:18:E6:62:BF:7B")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("51")){
                                if (device.getAddress().equals("EE:2B:C5:52:06:C4")){
                                    Log.e("DTEST", "??");
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("52")){
                                if (device.getAddress().equals("F7:E6:7B:23:4C:7F")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("53")){
                                if (device.getAddress().equals("C7:6E:29:2F:DB:9C")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("54")){
                                if (device.getAddress().equals("E9:F6:B4:FA:BA:F1")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("55")){
                                if (device.getAddress().equals("D2:27:61:1F:B2:45")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("56")){
                                if (device.getAddress().equals("C1:E9:E2:A2:96:94")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("57")){
                                if (device.getAddress().equals("DD:A6:F9:25:C8:2D")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("58")){
                                if (device.getAddress().equals("D3:A9:EB:E6:43:89")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("59")){
                                if (device.getAddress().equals("FD:67:78:8E:10:D9")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("60")){
                                if (device.getAddress().equals("C5:22:FC:C3:93:EE")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("61")){
                                if (device.getAddress().equals("E6:E6:17:B2:C7:72")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("62")){
                                if (device.getAddress().equals("EC:4A:C9:42:D9:78")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("63")){
                                if (device.getAddress().equals("C8:A8:11:3C:84:E0")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("64")){
                                if (device.getAddress().equals("F1:33:2E:A6:17:45")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("65")){
                                if (device.getAddress().equals("E1:64:70:4A:03:B6")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("66")){
                                if (device.getAddress().equals("E9:63:E3:42:96:7A")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("67")){
                                if (device.getAddress().equals("FA:72:F8:72:2C:C7")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("68")){
                                if (device.getAddress().equals("FC:9E:1A:A3:89:4C")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("69")){
                                if (device.getAddress().equals("F7:A6:55:7A:B6:BD")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("70")){
                                if (device.getAddress().equals("E0:8F:70:40:D0:1F")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("71")){
                                if (device.getAddress().equals("D3:0F:21:42:6C:12")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("72")){
                                if (device.getAddress().equals("DF:47:39:0A:96:69")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("73")){
                                if (device.getAddress().equals("F9:A9:70:DE:BB:B9")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("74")){
                                if (device.getAddress().equals("F3:D9:BC:54:0A:37")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("75")){
                                if (device.getAddress().equals("DC:F2:E5:F5:AF:15")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("76")){
                                if (device.getAddress().equals("C2:80:39:4D:60:0E")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("77")){
                                if (device.getAddress().equals("E7:B3:15:41:94:42")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("78")){
                                if (device.getAddress().equals("F0:57:7A:60:8B:22")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("79")){
                                if (device.getAddress().equals("E6:BF:E9:E5:D5:94")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("80")){
                                if (device.getAddress().equals("C3:1E:C8:76:C9:89")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("81")){
                                if (device.getAddress().equals("DC:CF:8C:04:94:90")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("82")){
                                if (device.getAddress().equals("D9:C5:0E:77:70:20")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("83")){
                                if (device.getAddress().equals("FE:91:75:DB:A8:6A")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("84")){
                                if (device.getAddress().equals("C0:50:01:C0:88:BC")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("85")){
                                if (device.getAddress().equals("DA:54:08:28:8E:0E")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("86")){
                                if (device.getAddress().equals("CA:4B:D4:CF:47:D6")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("87")){
                                if (device.getAddress().equals("F5:41:E6:88:D7:E5")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("88")){
                                if (device.getAddress().equals("C7:DF:BD:D4:E4:E9")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("89")){
                                if (device.getAddress().equals("EE:C2:2F:8C:07:FE")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("90")){
                                if (device.getAddress().equals("F4:85:14:8E:69:15")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("91")){
                                if (device.getAddress().equals("E0:9A:45:BF:BA:8E")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("92")){
                                if (device.getAddress().equals("F3:0A:F2:34:2C:3D")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("93")){
                                if (device.getAddress().equals("C9:CB:AC:C2:C8:36")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("94")){
                                if (device.getAddress().equals("DF:15:80:83:A7:E9")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("95")){
                                if (device.getAddress().equals("EE:85:5B:74:75:AF")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("96")){
                                if (device.getAddress().equals("D6:45:01:C8:BA:5D")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("97")){
                                if (device.getAddress().equals("E2:56:65:66:38:2E")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("98")){
                                if (device.getAddress().equals("E6:4A:0C:08:84:A0")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("99")){
                                if (device.getAddress().equals("C4:A7:01:94:EC:1E")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("100")){
                                if (device.getAddress().equals("DE:5D:47:56:6C:D3")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("101")){
                                if (device.getAddress().equals("DA:95:F3:48:2A:D4")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("102")){
                                if (device.getAddress().equals("F8:B9:C2:F3:DA:3E")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("103")){
                                if (device.getAddress().equals("F0:DB:CE:82:3B:8B")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("104")){
                                if (device.getAddress().equals("D5:6A:2E:D0:16:31")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("105")){
                                if (device.getAddress().equals("F5:E5:C0:44:C8:09")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("106")){
                                if (device.getAddress().equals("CB:A6:75:11:3B:39")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("107")){
                                if (device.getAddress().equals("FD:C0:AA:64:08:E5")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("108")){
                                if (device.getAddress().equals("D0:D4:34:70:03:E2")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("109")){
                                if (device.getAddress().equals("DE:79:3F:D1:D5:88")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("110")){
                                if (device.getAddress().equals("F8:9F:1A:80:5A:94")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("111")){
                                if (device.getAddress().equals("C1:5B:DB:C4:3E:5C")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("112")){
                                if (device.getAddress().equals("F6:B1:B7:D8:2D:43")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("113")){
                                if (device.getAddress().equals("E7:89:7E:78:2D:FE")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("114")){
                                if (device.getAddress().equals("C0:AF:47:6F:C0:9F")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("115")){
                                if (device.getAddress().equals("CB:D8:26:53:B6:E0")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("116")){
                                if (device.getAddress().equals("EB:3B:79:41:60:FD")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("117")){
                                if (device.getAddress().equals("DF:79:BD:5E:85:BA")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("118")){
                                if (device.getAddress().equals("E7:16:B6:04:D2:9F")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("119")){
                                if (device.getAddress().equals("C8:18:A2:DD:2E:C7")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("120")){
                                if (device.getAddress().equals("CC:F8:A6:12:60:5F")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("121")){
                                if (device.getAddress().equals("F7:DF:22:32:DE:EA")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("122")){
                                if (device.getAddress().equals("C7:F6:CC:A0:56:63")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("123")){
                                if (device.getAddress().equals("D5:5F:44:D1:F1:D0")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("124")){
                                if (device.getAddress().equals("CF:AA:E2:30:F5:6A")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("125")){
                                if (device.getAddress().equals("F6:D4:62:06:73:DC")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("126")){
                                if (device.getAddress().equals("D9:93:60:07:DF:AD")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("127")){
                                if (device.getAddress().equals("F0:01:52:59:82:C0")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("128")){
                                if (device.getAddress().equals("EE:8B:94:FC:5D:1D")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("129")){
                                if (device.getAddress().equals("D8:91:6C:3E:C4:91")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("130")){
                                if (device.getAddress().equals("CA:8C:66:E5:02:6A")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("131")){
                                if (device.getAddress().equals("C9:8D:7E:B9:91:29")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("132")){
                                if (device.getAddress().equals("EF:B8:C9:84:B2:32")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("133")){
                                if (device.getAddress().equals("C6:35:E9:37:58:7C")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("134")){
                                if (device.getAddress().equals("F7:AF:2D:6A:96:B4")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("135")){
                                if (device.getAddress().equals("F6:C6:85:17:B8:3C")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("136")){
                                if (device.getAddress().equals("D8:83:A6:94:1D:A3")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("200")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:50")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("201")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:2E")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("202")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:52")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("203")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:53")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("204")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:4E")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("205")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:1A")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("206")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:59")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("207")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:5D")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("208")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:51")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("209")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:4F")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("210")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:12")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("211")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:5C")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("212")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:58")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("213")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:5A")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("214")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:81")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("215")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:37")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("216")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:56")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("217")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:54")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("218")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:57")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("219")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:61")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("220")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:9F")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("221")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:1C")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("222")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:99")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("223")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:AB")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("224")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:8C")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("225")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:9A")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("226")){
                                if(device.getAddress().equals("5C:F2:86:45:E3:FA")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("227")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:AD")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("228")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:91")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("229")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:A3")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("230")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:92")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("231")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:0B")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("232")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:A4")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("233")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:9B")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("234")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:95")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("235")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:B1")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("236")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:A8")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("237")){
                                if(device.getAddress().equals("5C:F2:86:45:E3:FB")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("238")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:20")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("239")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:24")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("240")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:5B")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("241")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:55")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("242")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:7B")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("243")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:6E")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("244")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:66")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("245")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:68")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("246")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:65")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("247")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:6C")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("248")){
                                if(device.getAddress().equals("5C:F2:86:45:E9:92")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("249")){
                                if(device.getAddress().equals("5C:F2:86:45:E8:6F")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("250")){
                                if(device.getAddress().equals("5C:F2:86:45:E7:28")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("251")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:84")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("252")){
                                if(device.getAddress().equals("5C:F2:86:45:E9:A9")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("253")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:77")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("254")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:7A")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("255")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:63")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("256")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:80")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("257")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:72")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("258")){
                                if(device.getAddress().equals("5C:F2:86:45:E8:66")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("259")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:71")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("260")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:85")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("261")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:75")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("262")){
                                if(device.getAddress().equals("5C:F2:86:45:E9:C6")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("263")){
                                if(device.getAddress().equals("5C:F2:86:45:E8:51")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("264")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:6A")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("265")){
                                if(device.getAddress().equals("5C:F2:86:46:BF:93")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("266")){
                                if(device.getAddress().equals("5C:F2:86:46:BF:EE")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("267")){
                                if(device.getAddress().equals("5C:F2:86:46:BF:DA")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("268")){
                                if(device.getAddress().equals("5C:F2:86:46:C0:3A")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("269")){
                                if(device.getAddress().equals("5C:F2:86:46:C0:2B")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("270")){
                                if(device.getAddress().equals("5C:F2:86:46:C0:1C")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("271")){
                                if(device.getAddress().equals("5C:F2:86:46:C0:0F")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("272")){
                                if(device.getAddress().equals("5C:F2:86:46:BF:AA")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("273")){
                                //else if(device.getAddress().equals("5C:F2:86:46:BF:95")){

                                if(device.getAddress().equals("5C:F2:86:46:BF:FA")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("274")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:7D")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("275")){
                                if(device.getAddress().equals("5C:F2:86:46:C0:28")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("276")){
                                if(device.getAddress().equals("5C:F2:86:46:BF:C1")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("277")){
                                if(device.getAddress().equals("5C:F2:86:46:BF:E2")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("278")){
                                if(device.getAddress().equals("5C:F2:86:46:BF:F0")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("279")){
                                if(device.getAddress().equals("5C:F2:86:46:BF:E7")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("280")){
                                if(device.getAddress().equals("5C:F2:86:46:C0:21")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("281")){
                                //  else if(device.getAddress().equals("5C:F2:86:46:BF:80")){
                                if(device.getAddress().equals("5C:F2:86:46:BF:F6")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("282")){
                                if(device.getAddress().equals("5C:F2:86:46:C0:25")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("283")){
                                if(device.getAddress().equals("5C:F2:86:46:BF:7D")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("284")){
                                if(device.getAddress().equals("5C:F2:86:46:BF:FC")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("285")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:86")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("286")){
                                //else if(device.getAddress().equals("5C:F2:86:46:C0:23")){
                                if(device.getAddress().equals("5C:F2:86:46:C0:1F")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("287")){
                                if(device.getAddress().equals("5C:F2:86:46:BF:8A")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("288")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:76")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("289")){
                                if(device.getAddress().equals("5C:F2:86:46:BF:F1")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("290")){
                                if(device.getAddress().equals("5C:F2:86:45:E9:8D")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("291")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:8B")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("292")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:60")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("293")){
                                if(device.getAddress().equals("5C:F2:86:46:BF:9B")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("294")){
                                if(device.getAddress().equals("5C:F2:86:46:C0:17")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("295")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:69")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("296")){
                                if(device.getAddress().equals("5C:F2:86:46:C0:0B")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("297")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:2F")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("298")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:83")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("299")){
                                if(device.getAddress().equals("5C:F2:86:46:BF:88")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("300")){
                                if(device.getAddress().equals("5C:F2:86:46:BF:E3")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("301")){
                                if(device.getAddress().equals("5C:F2:86:45:E9:7B")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("302")){
                                if(device.getAddress().equals("5C:F2:86:45:E9:A3")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("303")){
                                if(device.getAddress().equals("5C:F2:86:45:E4:89")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("304")){
                                if(device.getAddress().equals("5C:F2:86:46:C0:1D")){
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("305")) {
                                if (device.getAddress().equals("5C:F2:86:46:BF:EC")) {
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("306")) {
                                if (device.getAddress().equals("5C:F2:86:46:BF:81")) {
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("307")) {
                                if (device.getAddress().equals("5C:F2:86:46:BF:77")) {
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("308")) {
                                if (device.getAddress().equals("5C:F2:86:46:C0:20")) {
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("309")) {
                                if (device.getAddress().equals("5C:F2:86:46:BF:D0")) {
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("310")) {
                                if (device.getAddress().equals("5C:F2:86:46:BF:72")) {
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("311")) {
                                if (device.getAddress().equals("5C:F2:86:45:E9:BA")) {
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("312")) {
                                if (device.getAddress().equals("5C:F2:86:46:C0:2A")) {
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("313")) {
                                if (device.getAddress().equals("5C:F2:86:46:BF:DD")) {
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("314")) {
                                if (device.getAddress().equals("5C:F2:86:46:C0:38")) {
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("315")) {
                                if (device.getAddress().equals("5C:F2:86:46:BF:A0")) {
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("316")) {
                                if (device.getAddress().equals("5C:F2:86:46:BF:B2")) {
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("317")) {
                                if (device.getAddress().equals("5C:F2:86:46:C0:05")) {
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("318")) {
                                if (device.getAddress().equals("5C:F2:86:46:BF:96")) {
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("319")) {
                                if (device.getAddress().equals("5C:F2:86:46:BF:91")) {
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("320")) {
                                if (device.getAddress().equals("5C:F2:86:46:C0:3F")) {
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("321")) {
                                if (device.getAddress().equals("5C:F2:86:46:BF:B3")) {
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("322")) {
                                if (device.getAddress().equals("5C:F2:86:46:C0:01")) {
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("323")) {
                                if (device.getAddress().equals("5C:F2:86:46:BF:71")) {
                                    bleManager.connectToDevice(device);
                                }
                            }else if(sharedBlueNo.equals("324")) {
                                if (device.getAddress().equals("5C:F2:86:45:E4:70")) {
                                    bleManager.connectToDevice(device);
                                }
                            }
                            else if(sharedBlueNo.equals("325")) {
                                if (device.getAddress().equals("5C:F2:86:46:FC:B5")) {
                                    bleManager.connectToDevice(device);
                                }
                            }
                            else if(sharedBlueNo.equals("326")) {
                                if (device.getAddress().equals("5C:F2:86:46:FC:7C")) {
                                    bleManager.connectToDevice(device);
                                }
                            }
                            else if(sharedBlueNo.equals("327")) {
                                if (device.getAddress().equals("5C:F2:86:46:C0:24")) {
                                    bleManager.connectToDevice(device);
                                }
                            }
                            else if(sharedBlueNo.equals("328")) {
                                if (device.getAddress().equals("5C:F2:86:46:FC:A3")) {
                                    bleManager.connectToDevice(device);
                                }
                            }
                            else if(sharedBlueNo.equals("329")) {
                                if (device.getAddress().equals("5C:F2:86:46:FC:AB")) {
                                    bleManager.connectToDevice(device);
                                }
                            }
                            else if(sharedBlueNo.equals("330")) {
                                if (device.getAddress().equals("5C:F2:86:46:FC:A6")) {
                                    bleManager.connectToDevice(device);
                                }
                            }
                            else if(sharedBlueNo.equals("331")) {
                                if (device.getAddress().equals("5C:F2:86:46:FC:A4")) {
                                    bleManager.connectToDevice(device);
                                }
                            }
                            else if(sharedBlueNo.equals("332")) {
                                if (device.getAddress().equals("5C:F2:86:46:FC:A2")) {
                                    bleManager.connectToDevice(device);
                                }
                            }
                            else if(sharedBlueNo.equals("333")) {
                                if (device.getAddress().equals("5C:F2:86:46:BF:D8")) {
                                    bleManager.connectToDevice(device);
                                }
                            }
                            else if(sharedBlueNo.equals("334")) {
                                if (device.getAddress().equals("5C:F2:86:46:BF:D3")) {
                                    bleManager.connectToDevice(device);
                                }
                            }
                            else if(sharedBlueNo.equals("335")) {
                                if (device.getAddress().equals("5C:F2:86:46:BF:FE")) {
                                    bleManager.connectToDevice(device);
                                }
                            }
                            else if(sharedBlueNo.equals("336")) {
                                if (device.getAddress().equals("5C:F2:86:46:FC:9B")) {
                                    bleManager.connectToDevice(device);
                                }
                            }
                            else if(sharedBlueNo.equals("337")) {
                                if (device.getAddress().equals("5C:F2:86:46:BF:A5")) {
                                    bleManager.connectToDevice(device);
                                }
                            }
                            else if(sharedBlueNo.equals("338")) {
                                if (device.getAddress().equals("5C:F2:86:46:BF:F4")) {
                                    bleManager.connectToDevice(device);
                                }
                            }
                            else if(sharedBlueNo.equals("339")) {
                                if (device.getAddress().equals("5C:F2:86:46:FC:B0")) {
                                    bleManager.connectToDevice(device);
                                }
                            }
                            else if(sharedBlueNo.equals("340")) {
                                if (device.getAddress().equals("5C:F2:86:46:FC:AC")) {
                                    bleManager.connectToDevice(device);
                                }
                            }
                            else if(sharedBlueNo.equals("341")) {
                                if (device.getAddress().equals("5C:F2:86:46:BF:F3")) {
                                    bleManager.connectToDevice(device);
                                }
                            }
                            else if(sharedBlueNo.equals("342")) {
                                if (device.getAddress().equals("5C:F2:86:46:C0:39")) {
                                    bleManager.connectToDevice(device);
                                }
                            }
                            else if(sharedBlueNo.equals("343")) {
                                if (device.getAddress().equals("5C:F2:86:46:BF:CB")) {
                                    bleManager.connectToDevice(device);
                                }
                            }
                            else if(sharedBlueNo.equals("344")) {
                                if (device.getAddress().equals("5C:F2:86:46:BF:DE")) {
                                    bleManager.connectToDevice(device);
                                }
                            }
                            else if(sharedBlueNo.equals("345")) {
                                if (device.getAddress().equals("5C:F2:86:46:FC:9E")) {
                                    bleManager.connectToDevice(device);
                                }
                            }
                            else if(sharedBlueNo.equals("346")) {
                                if (device.getAddress().equals("5C:F2:86:46:FC:9D")) {
                                    bleManager.connectToDevice(device);
                                }
                            }
                            else if(sharedBlueNo.equals("347")) {
                                if (device.getAddress().equals("5C:F2:86:46:FC:A7")) {
                                    bleManager.connectToDevice(device);
                                }
                            }
                            else if(sharedBlueNo.equals("348")) {
                                if (device.getAddress().equals("5C:F2:86:46:C0:03")) {
                                    bleManager.connectToDevice(device);
                                }
                            }
                            else if(sharedBlueNo.equals("349")) {
                                if (device.getAddress().equals("5C:F2:86:46:FC:99")) {
                                    bleManager.connectToDevice(device);
                                }
                            }
                            else if(sharedBlueNo.equals("350")) {
                                if (device.getAddress().equals("5C:F2:86:46:FC:A5")) {
                                    bleManager.connectToDevice(device);
                                }
                            }
                            else if(sharedBlueNo.equals("351")) {
                                if (device.getAddress().equals("5C:F2:86:46:FC:86")) {
                                    bleManager.connectToDevice(device);
                                }
                            }
                            else if(sharedBlueNo.equals("352")) {
                                if (device.getAddress().equals("5C:F2:86:46:BF:C3")) {
                                    bleManager.connectToDevice(device);
                                }
                            }
                            else if(sharedBlueNo.equals("353")) {
                                if (device.getAddress().equals("5C:F2:86:46:FC:93")) {
                                    bleManager.connectToDevice(device);
                                }
                            }

                            Log.e("LEEHJ", device.getAddress());
                            bleManager.connectToDevice(device);
                        }else if(device.getName().contains("ED-SIMDO")){
                            bleManager.connectToDevice(device);
                            Log.e("HJLEE12", "ADD ED-SIMDO: " + device.getName() + " : " + bleManager.getMapSize());
                        }else if(device.getName().contains("ED-DROP")) {
                            bleManager.connectToDevice(device);
                            Log.e("HJLEE12", "ADD ED-DROP: " + device.getName() + " : " + bleManager.getMapSize());
                        }

                    }
                    //scanDeviceList.add(device.getName());
                    Log.e("HJLEE12", "List size: " + bleManager.getMapSize());
                }
            }
        }
    };

    private void calBalance(Float measureValue){
        double balanceStandard = 0;
        double bottomBarcodeM = 0;
        double result = 0;

        try{

            balanceStandard = Double.parseDouble(binding.balanceStandard.getText().toString() != null ? binding.balanceStandard.getText().toString() : "0");

            bottomBarcodeM = Double.parseDouble(binding.bottomBarcodeM.getText().toString()  != null ? binding.bottomBarcodeM.getText().toString() : "0");

            result =  balanceStandard - measureValue - bottomBarcodeM;

            DecimalFormat form = new DecimalFormat("#.#");

            binding.balance.setText(form.format(result));

        }catch (Exception e){
            e.printStackTrace();
            Log.e("LEEHJ", "ERROR CATCH");
        }
    }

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

            Log.e("HJLEE ACTION", "action : " + action);


            if (BLEManager.ACTION_GATT_CONNECTED.equals(action)) {
                updateConnectionState(true);
                mBTConnectionStartTime = SystemClock.elapsedRealtime();
                //Toast.makeText(getApplicationContext(), " 연결되었습니다." + bleManager.getConnectedDevices(), Toast.LENGTH_SHORT).show();
                binding.connectDeviceLength.setText("");
            } else if (BLEManager.ACTION_GATT_DISCONNECTED.equals(action)) {
                updateConnectionState(false);
            } else if (BLEManager.ACTION_GATT_SERVICES_DISCOVERED.equals(action)) {
                //Toast.makeText(getApplicationContext(), "ACTION_GATT_SERVICES_DISCOVERED", Toast.LENGTH_SHORT).show();
                //for (BluetoothDevice bluetoothDevice: bleManager.getConnectedDevices()) {
                //    displayGattServices(bleManager.getSupportedGattServices(bluetoothDevice), bluetoothDevice);
                //}
            } else if (BLEManager.ACTION_DATA_AVAILABLE.equals(action)) {
                try {
                    if (measureResult) {
                        if(bleVersion == "new"){
                            //WOORI
                            String rb = intent.getStringExtra(BLEManager.EXTRA_DATA);
                            gReadByte = gReadByte.concat(rb);
                            Log.e("LEEHJ", "gReadByte : " + gReadByte);
                            if (gReadByte.contains("\r\n")) {
                                String readByte = gReadByte;
                                Log.e("LEEHJ", "readByte : " + readByte);
                                gReadByte = "";
                                if (!readByte.contains("#READ_START")) {
                                    //if (readByte.contains("#READ") && (readByte.split(",").length == 3)) {
                                    //if (readByte.contains("#READ")) {
                                    String str[] = readByte.split(",");
                                    final float realValue = Float.parseFloat(str[1]) * 1000;

                                    Log.e("LEEHJ", doingBalanceCheck  + " <<<");

                                    if(doingBalanceCheck){
                                        Log.e("LEEHJ", "CHECK");
                                        doingBalanceCheck = false;
                                        binding.balanceStandard.setText(String.format("%.1f", Float.parseFloat(str[1]) * 1000));
                                        if (dialog != null) {
                                            dialog.dismiss();
                                        }
                                        Log.e("LEEHJ", "realValue : " + realValue);
                                        return;
                                    }else{
                                        //신규 잔량 계산 로직
                                        calBalance(realValue);
                                    }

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
                                            Log.e("HJLEETON", "1 : " + String.valueOf(calDanish(cValue)));
                                            double calValue = 0;
                                            try{
                                                calValue = (Integer.parseInt(binding.fallTic.getText().toString()) * Double.parseDouble(binding.fallStandardcm.getText().toString())) * 0.01;
                                            }catch (Exception e){

                                            }
                                            DecimalFormat fm = new DecimalFormat("#.#");
                                            //tonAbsractCommonAdapter.data.add(new Ton(generateNewItem(penetrationAbsractCommonAdapter.data.size()), String.valueOf(fm.format(calValue))));
                                            int fallTic = 0;
                                            try{
                                                fallTic = Integer.parseInt(binding.fallTic.getText().toString());
                                            }catch (Exception e){
                                                fallTic = 0;
                                            }
                                            tonAbsractCommonAdapter.data.add(new Ton(generateNewItem(penetrationAbsractCommonAdapter.data.size()), String.valueOf(fallTic)));
                                        } else {
                                            if (penetrationAbsractCommonAdapter.data.size() > 9) {
                                                penetrationAbsractCommonAdapter.data.remove(0);
                                                tonAbsractCommonAdapter.data.remove(0);
                                                presenter.getPenetrationItems(penetrationAbsractCommonAdapter.data);
                                                presenter.getTonItems(tonAbsractCommonAdapter.data);
                                            }
                                            penetrationAbsractCommonAdapter.data.add(new Penetration(generateNewItem(penetrationAbsractCommonAdapter.data.size()), String.valueOf(form.format(cValue))));
                                            Log.e("HJLEETON", "2 : " + String.valueOf(calDanish(cValue)));
                                            //tonAbsractCommonAdapter.data.add(new Ton(String.valueOf(calDanish(cValue))));
                                            double calValue = 0;
                                            try{
                                                calValue = (Integer.parseInt(binding.fallTic.getText().toString()) * Double.parseDouble(binding.fallStandardcm.getText().toString())) * 0.01;
                                            }catch (Exception e){

                                            }

                                            DecimalFormat fm = new DecimalFormat("#.#");
                                            //tonAbsractCommonAdapter.data.add(new Ton(generateNewItem(penetrationAbsractCommonAdapter.data.size()), String.valueOf(fm.format(calValue))));
                                            int fallTic = 0;
                                            try{
                                                fallTic = Integer.parseInt(binding.fallTic.getText().toString());
                                            }catch (Exception e){
                                                fallTic = 0;
                                            }

                                            tonAbsractCommonAdapter.data.add(new Ton(generateNewItem(penetrationAbsractCommonAdapter.data.size()), String.valueOf(fallTic)));
                                        }
                                        penetrationAbsractCommonAdapter.notifyDataSetChanged();
                                        tonAbsractCommonAdapter.notifyDataSetChanged();
                                        initValue = realValue;
                                        if (dialog != null) {
                                            dialog.dismiss();
                                        }

                                    }
                                    count++;
                                    onClickStartDrop(null);

                                }

                            }

                        }else{
                            String readByte = intent.getStringExtra(BLEManager.EXTRA_DATA);
                            if (!readByte.contains("#READ_START")) {
                                Log.e("LEEHJ", "gReadByte--ss : " + readByte);
                                String str[] = readByte.split(",");
                                final float realValue = Float.parseFloat(str[1]) * 1000;

                                if(doingBalanceCheck){
                                    Log.e("LEEHJ", "CHECK");
                                    doingBalanceCheck = false;
                                    binding.balanceStandard.setText(String.format("%.1f", Float.parseFloat(str[1]) * 1000));
                                    if (dialog != null) {
                                        dialog.dismiss();
                                    }
                                    Log.e("LEEHJ", "realValue : " + realValue);
                                    return;
                                }else{
                                    calBalance(realValue);
                                }

                                try {
                                    autoMeasureDialog.onMeasureStopCallOfOutside();
                                } catch (Exception e) {}
                                if (count == 0) {
                                    initValue = realValue;
                                    if (dialog != null) {
                                        dialog.dismiss();
                                    }
                                    setMeasureBtnBackgroudchange("green");
                                } else {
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
                                        //tonAbsractCommonAdapter.data.add(new Ton(String.valueOf(calDanish(cValue))));


                                        double calValue = 0;
                                        try{
                                            calValue = (Integer.parseInt(binding.fallTic.getText().toString()) * Double.parseDouble(binding.fallStandardcm.getText().toString())) * 0.01;
                                        }catch (Exception e){

                                        }
                                        DecimalFormat fm = new DecimalFormat("#.#");
                                        //tonAbsractCommonAdapter.data.add(new Ton(generateNewItem(penetrationAbsractCommonAdapter.data.size()), String.valueOf(fm.format(calValue))));
                                        int fallTic = 0;
                                        try{
                                            fallTic = Integer.parseInt(binding.fallTic.getText().toString());
                                        }catch (Exception e){
                                            fallTic = 0;
                                        }
                                        tonAbsractCommonAdapter.data.add(new Ton(generateNewItem(penetrationAbsractCommonAdapter.data.size()), String.valueOf(fallTic)));
                                    } else {
                                        if (penetrationAbsractCommonAdapter.data.size() > 9) {
                                            penetrationAbsractCommonAdapter.data.remove(0);
                                            tonAbsractCommonAdapter.data.remove(0);
                                            presenter.getPenetrationItems(penetrationAbsractCommonAdapter.data);
                                            presenter.getTonItems(tonAbsractCommonAdapter.data);
                                        }
                                        penetrationAbsractCommonAdapter.data.add(new Penetration(generateNewItem(penetrationAbsractCommonAdapter.data.size()), String.valueOf(form.format(cValue))));
                                        //tonAbsractCommonAdapter.data.add(new Ton(String.valueOf(calDanish(cValue))));

                                        double calValue = 0;
                                        try{
                                            calValue = (Integer.parseInt(binding.fallTic.getText().toString()) * Double.parseDouble(binding.fallStandardcm.getText().toString())) * 0.01;
                                        }catch (Exception e){

                                        }
                                        DecimalFormat fm = new DecimalFormat("#.#");
                                        //tonAbsractCommonAdapter.data.add(new Ton(generateNewItem(penetrationAbsractCommonAdapter.data.size()), String.valueOf(fm.format(calValue))));
                                        int fallTic = 0;
                                        try{
                                            fallTic = Integer.parseInt(binding.fallTic.getText().toString());
                                        }catch (Exception e){
                                            fallTic = 0;
                                        }
                                        tonAbsractCommonAdapter.data.add(new Ton(generateNewItem(penetrationAbsractCommonAdapter.data.size()), String.valueOf(fallTic)));
                                    }
                                    penetrationAbsractCommonAdapter.notifyDataSetChanged();
                                    tonAbsractCommonAdapter.notifyDataSetChanged();
                                    initValue = realValue;
                                    if (dialog != null) {
                                        dialog.dismiss();
                                    }

                                }
                                count++;
                                onClickStartDrop(null);
                            }
                        }
                    }
                } catch (Exception e) {
                    Log.e("HJLEE", e.toString());
                }
            }else if(BLEManager.ACTION_SIMDO_DATA_AVAILABLE.equals(action)){

                try{
                    String nrb = intent.getStringExtra(BLEManager.EXTRA_DATA);
                    Log.e("HJLEE READ", "심도측정기는 0 :  " + nrb);
                    gSimdoReadByte = gSimdoReadByte.concat(nrb);
                    if (gSimdoReadByte.contains("\r")) {
                        String readByte2 = gSimdoReadByte;
                        gSimdoReadByte = "";
                        Log.e("HJLEE READ", "심도측정기는 1 :  " + readByte2);
                        Log.e("HJLEE READ", "심도측정기는 2 :  " + readByte2.split(",")[1].trim());

                        try{
                            //setBluetoothStatus(true, "ED-SIMDO");
                            simdoValue = Integer.parseInt(readByte2.split(",")[1].trim());

                            /*if(simdoMaxCount < simdoValue){
                                simdoMaxCount = simdoValue;
                            }*/

                        }catch (Exception e){
                            //simdoValue = 0;
                        }

                        if(simdoValue == 0){

                            new Handler(Looper.getMainLooper()).post(() -> {
                                // 텍스트 뷰의 텍스트를 변경합니다.
                                //binding.drillingDepth.setText("0");

                                double screw = 0;
                                double realtimeValue = 0;
                                try{
                                    screw = Double.parseDouble(binding.screw.getText().toString());
                                    realtimeValue = (0 * 0.01) - screw;
                                }catch (Exception e){
                                    screw = 0;
                                    realtimeValue = 0;
                                }
                                //binding.realtimeDrillingDepthCnt.setText(String.valueOf(realtimeValue));
                                binding.drillingDepthCnt.setText("0");


                            });
                        }else{
                            simdoValue = Integer.parseInt(readByte2.split(",")[1].trim());
                            /*if(simdoMaxCount < simdoValue){
                                simdoMaxCount = simdoValue;
                            }*/
                            double tacoStandard = 0;
                            int cnt = 0;
                            try{
                                tacoStandard = Double.parseDouble(binding.tacoStandard.getText().toString());
                            }catch (Exception e) {
                                tacoStandard = 0;
                            }

                            double finalTacoStandard = tacoStandard;
                            new Handler(Looper.getMainLooper()).post(() -> {
                                // 텍스트 뷰의 텍스트를 변경합니다.
                                double calValue = (simdoValue * finalTacoStandard) * 0.01;
                                if(simdoMaxMeter < calValue){
                                    simdoMaxMeter = calValue;
                                }

                                if(simdoMaxCount < simdoValue){
                                    simdoMaxCount = simdoValue;
                                }

                               /* if(calValue < 1.5){
                                  Log.e("SIMDOMETER", "reset");
                                  simdoMaxMeter = 0;
                                  simdoMaxCount = 0;
                                }*/
                                Log.e("SIMDOMETER", "simdoMaxMeter : " + simdoMaxMeter + ", calValue : " + calValue);

                                double screw = 0;
                                try{
                                    screw = Double.parseDouble(binding.screw.getText().toString());
                                }catch (Exception e){
                                    screw = 0;
                                }

                                double calDrillValue = calValue - screw;

                                binding.drillingDepth.setText( String.format("%.1f", simdoMaxMeter));
                                //binding.realtimeDrillingDepthCnt.setText(String.valueOf(calDrillValue));
                                binding.drillingDepthCnt.setText(String.valueOf(simdoValue));

                                binding.bigo.setText(String.format("%.2f", simdoMaxMeter) + " , " + String.valueOf(simdoMaxCount));
                            });

                        }

                        //double calValue2 = (simdoValue * Double.parseDouble(binding.tacoStandard.getText().toString())) * 0.01;
                        //Log.e("SIMDOMM", "calValue : " + calValue2 + ", simdoValue : " + simdoValue);
                        //


                        gSimdoReadByte = "";
                    }
                }catch (Exception e){
                    e.printStackTrace();
                    Log.e("HJLEE READ", "EX");
                }
            }else if(BLEManager.ACTION_DROP_DATA_AVAILABLE.equals(action)){
                try{
                    String nrb = intent.getStringExtra(BLEManager.EXTRA_DATA);

                    gDropReadByte = gDropReadByte.concat(nrb);
                    if (gDropReadByte.contains("\r")) {
                        String readByte2 = gDropReadByte;
                        gDropReadByte = "";

                        try{
                            dropValue = Integer.parseInt(readByte2.split(",")[1].trim());
                        }catch (Exception e){

                        }

                        if(dropMaxCount < dropValue){
                            dropMaxCount = dropValue;
                        }
                        binding.fallTic.setText(String.valueOf(dropMaxCount));

                    }
                }catch (Exception e){
                    e.printStackTrace();
                    Log.e("HJLEE READ", "EX");
                }
            }
        }
    };

    private void scanLeDevice(final boolean enable) {

        bluetoothAdapter.startLeScan(bludtoothScanCallback);

        if (enable) {
            Log.e(TAG, "BLE scan started");
            bluetoothAdapter.startLeScan(bludtoothScanCallback);

            // 30초 후에 스캔 중지
            scanHandler.postDelayed(() -> {
                bluetoothAdapter.stopLeScan(bludtoothScanCallback);
                Log.e(TAG, "BLE scan stopped");

                // 10초 대기 후 다시 스캔
                scanHandler.postDelayed(() -> {
                    scanLeDevice(true); // 다시 스캔
                }, 2000); // 10초 대기
            }, 5000); // 30초 대기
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

            Log.e("HJLEE RESET", bluetoothDevice.getName());

            if(bluetoothDevice.getName().equals("ED-SIMDO")) {

                List<BluetoothGattService> gattCharacteristics = bleManager.getSupportedGattServices(bluetoothDevice);

                for (BluetoothGattService gattCharacteristic : gattCharacteristics) {

                    if (gattCharacteristic.getUuid().toString().matches(SampleGattAttributes.WOORI_PARENT_UUID)) {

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

        //Toast.makeText(getApplicationContext(), "reset", Toast.LENGTH_SHORT).show();

        for (BluetoothDevice bluetoothDevice: bleManager.getConnectedDevices()) {

            if(bluetoothDevice.getName().equals("ED-DROP")) {

                List<BluetoothGattService> gattCharacteristics = bleManager.getSupportedGattServices(bluetoothDevice);

                for (BluetoothGattService gattCharacteristic : gattCharacteristics) {

                    if (gattCharacteristic.getUuid().toString().matches(SampleGattAttributes.WOORI_PARENT_UUID)) {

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

    public void setBluetoothStatus(boolean status, String deviceName) {

        if (status) {
            final int sdk = android.os.Build.VERSION.SDK_INT;
            if (sdk < android.os.Build.VERSION_CODES.JELLY_BEAN) {

                if(deviceName.contains("ED-BT")){
                    binding.connectBluetooth.setBackgroundDrawable(ContextCompat.getDrawable(getApplicationContext(), R.drawable.ic_green_bluetooth));
                    connected = true;
                }else if(deviceName.contains("ED-SIMDO")){
                    binding.connectSimdoBluetooth.setBackgroundDrawable(ContextCompat.getDrawable(getApplicationContext(), R.drawable.ic_green_bluetooth));
                }else if(deviceName.contains("ED-DROP")){
                    binding.connectDropBluetooth.setBackgroundDrawable(ContextCompat.getDrawable(getApplicationContext(), R.drawable.ic_green_bluetooth));
                }
            } else {
                if(deviceName.contains("ED-BT")){
                    binding.connectBluetooth.setBackground(ContextCompat.getDrawable(getApplicationContext(), R.drawable.ic_green_bluetooth));
                    connected = true;
                }else if(deviceName.contains("ED-SIMDO")){
                    binding.connectSimdoBluetooth.setBackground(ContextCompat.getDrawable(getApplicationContext(), R.drawable.ic_green_bluetooth));
                }else if(deviceName.contains("ED-DROP")){
                    binding.connectDropBluetooth.setBackground(ContextCompat.getDrawable(getApplicationContext(), R.drawable.ic_green_bluetooth));
                }
            }
        } else {
            final int sdk = android.os.Build.VERSION.SDK_INT;
            if (sdk < android.os.Build.VERSION_CODES.JELLY_BEAN) {
                if(deviceName.contains("ED-BT")){
                    binding.connectBluetooth.setBackgroundDrawable(ContextCompat.getDrawable(getApplicationContext(), R.drawable.ic_red_bluetooth));
                    connected = false;
                }else if(deviceName.contains("ED-SIMDO")){
                    binding.connectSimdoBluetooth.setBackgroundDrawable(ContextCompat.getDrawable(getApplicationContext(), R.drawable.ic_red_bluetooth));
                }else if(deviceName.contains("ED-DROP")){
                    binding.connectDropBluetooth.setBackgroundDrawable(ContextCompat.getDrawable(getApplicationContext(), R.drawable.ic_red_bluetooth));
                }
            } else {
                if(deviceName.contains("ED-BT")){
                    binding.connectBluetooth.setBackground(ContextCompat.getDrawable(getApplicationContext(), R.drawable.ic_red_bluetooth));
                    connected = false;
                }else if(deviceName.contains("ED-SIMDO")){
                    binding.connectSimdoBluetooth.setBackground(ContextCompat.getDrawable(getApplicationContext(), R.drawable.ic_red_bluetooth));
                }else
                if(deviceName.contains("ED-DROP")){
                    binding.connectDropBluetooth.setBackground(ContextCompat.getDrawable(getApplicationContext(), R.drawable.ic_red_bluetooth));
                }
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

        //블루투스 관련
        //블루투스시작
        bleManager = new BLEManager(this);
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

        startScan();


        sharedPrefManager = SharedPrefManager.getInstance(ControllActivity.this);

        sharedBlueNo = sharedPrefManager.getStringExtra(SharedPrefKeys.SHARED_BLUE_NO);
        // sharedBlueNo = String.valueOf(33);
        if(Integer.parseInt(sharedBlueNo) >= Integer.parseInt("200")){
            bleVersion = "new";
        }else{
            bleVersion = "origin";
        }

        bleVersion = "new";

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
        dbHandlerOfFallMeter = new DBHandlerOfFallMeter(getApplicationContext());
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
            binding.screw.setText(modulusElasticity);
        }

        String crossSection = sharedPrefManager.getStringExtra(SharedPrefKeys.SHARED_CROSS_SECTION);
        if (crossSection.length() > 0) {
            binding.tacoStandard.setText(crossSection);
        }


        String drillingDepth = sharedPrefManager.getStringExtra(SharedPrefKeys.SHARED_DRILLING_DEPTH);
        if (drillingDepth.length() > 0) {
            binding.drillingDepth.setText(drillingDepth);
        }

        String intructionDepth = sharedPrefManager.getStringExtra(SharedPrefKeys.SHARED_INTRUSCION_DEPTH);
        if (intructionDepth.length() > 0) {
            binding.intrusionDepth.setText(intructionDepth);
        }

        String screw = sharedPrefManager.getStringExtra(SharedPrefKeys.SHARED_SCREW);
        if (screw.length() > 0) {
            binding.screw.setText(screw);
        }

        String tacoStandard = sharedPrefManager.getStringExtra(SharedPrefKeys.SHARED_TACO_STANDARD);
        if (tacoStandard.length() > 0) {
            binding.tacoStandard.setText(tacoStandard);
        }


        String dropStandard = sharedPrefManager.getStringExtra(SharedPrefKeys.SHARED_DROP_STANDARD);
        if (dropStandard.length() > 0) {
            binding.fallStandardcm.setText(dropStandard);
        }

        String bigo = sharedPrefManager.getStringExtra(SharedPrefKeys.SHARED_BIGO);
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
        }





        //dbHandlerReport.allDelete();
        changeEditTextMode(binding.managedStandart);
        changeEditTextMode(binding.avgPenetrationValue);
        changeEditTextMode(binding.totalPenetrationValue);

        //Change Edit Text Mode Version : A
        if(controllerVer == 0){
            changeEditTextModeFileNo(binding.pileNo);
        }

        changeEditTextMode(binding.pileStandard);
        changeEditTextMode(binding.tacoStandard);
        changeEditTextMode(binding.fallStandardcm);
        changeEditTextMode(binding.drillingDepth);
        changeEditTextMode(binding.intrusionDepth);
        // changeEditTextMode(binding.balance);

        changeEditTextMode(binding.hammaT);
        changeEditTextMode(binding.fallMeter);
        changeEditTextMode(binding.fallTic);

        changeEditTextMode(binding.hammaEfficiency);
        changeEditTextMode(binding.screw);

        changeEditTextMode(binding.bigo);

        //changeEditTextMode(binding.screw);

        changeEditTextMode(binding.tacoStandard);
        changeEditTextMode(binding.balanceStandard);
        changeEditTextMode(binding.bottomBarcodeM);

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

        binding.screw.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                binding.screw.setError(null);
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
                        binding.screw.setText(binding.screw.getText().delete(binding.screw.getText().length() - 1, binding.screw.getText().length()));
                    } catch (IndexOutOfBoundsException ex) {

                    }
                }
            }
        });


       /* binding.tacoStandard.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                binding.tacoStandard.setError(null);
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
                        binding.tacoStandard.setText(binding.tacoStandard.getText().delete(binding.tacoStandard.getText().length() - 1, binding.tacoStandard.getText().length()));
                    } catch (IndexOutOfBoundsException ex) {

                    }
                }
            }
        });*/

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

                /** 2024-12-18일 잔량 자동측정을 위해 아래 내용을 주석처리함.
                 *  - 기존 잔량입력 로직 잔량을 자동 측정을 사용하지 않는 경우 아래 로직을 살려야함. **/
                //DecimalFormat form = new DecimalFormat("#.#");
                //binding.balance.setText(form.format(Float.parseFloat(binding.totalConnectWidth.getText().toString()) - iDepth));

                /** 2024-11-13일 낙하높이 측정을 위해 아래 내용을 주석처리함.**/
                //getTotalTonValue();
                //for (int i = 0; i < penetrationAbsractCommonAdapter.data.size(); i++) {
                //    if (Float.parseFloat(penetrationAbsractCommonAdapter.data.get(i).getPenetrationValue()) == 0) {
                //        tonAbsractCommonAdapter.data.get(i).setValue(String.valueOf(calDanish(Float.parseFloat("0"))));
                //    } else {
                //        tonAbsractCommonAdapter.data.get(i).setValue(String.valueOf(calDanish(Float.parseFloat(penetrationAbsractCommonAdapter.data.get(i).getPenetrationValue()))));
                //    }
                //}
                //tonAbsractCommonAdapter.notifyDataSetChanged();
                /** 여기까지.**/
                //수정 심도관련
                //binding.drillingDepth.setText(binding.intrusionDepth.getText().toString());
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


                /** 2024-12-18일 잔량 자동측정을 위해 아래 내용을 주석처리함.
                 *  - 기존 잔량입력 로직 잔량을 자동 측정을 사용하지 않는 경우 아래 로직을 살려야함. **/
                //DecimalFormat form = new DecimalFormat("#.#");
                //binding.balance.setText(form.format(balance));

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


        binding.bigo.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                sharedPrefManager.putStringExtra(SharedPrefKeys.SHARED_BIGO, s.toString());
            }
        });


        binding.tacoStandard.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                sharedPrefManager.putStringExtra(SharedPrefKeys.SHARED_TACO_STANDARD, s.toString());
            }
        });

        binding.balanceStandard.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                sharedPrefManager.putStringExtra(SharedPrefKeys.SHARED_BALANCE_STANDARD, s.toString());
            }
        });

        binding.bottomBarcodeM.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                sharedPrefManager.putStringExtra(SharedPrefKeys.SHARED_BOTTOM_BARCODE_M, s.toString());
            }
        });


        binding.fallStandardcm.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                sharedPrefManager.putStringExtra(SharedPrefKeys.SHARED_DROP_STANDARD, s.toString());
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
        
      /*  binding.tacoStandard.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View view, boolean hasFocus) {
                if (hasFocus) {
                    showOpenDialog(ControllActivity.this, binding.tacoStandard, "파일단면을 입력하세요.");
                }
                binding.tacoStandard.clearFocus();
            }
        });*/

       /* binding.screw.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View view, boolean hasFocus) {
                if (hasFocus) {
                    showOpenDialog(ControllActivity.this, binding.screw, "스크류 길이를 입력하세요.");
                }
                binding.screw.clearFocus();
            }
        });*/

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
        /*binding.bigo.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus) {
                    showOpenDialog(ControllActivity.this, binding.bigo, "비고 내용을 입력하세요.");
                }
                binding.bigo.clearFocus();
            }
        });*/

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
            report.setTons(dbHandlerOfFallMeter.selectOne(report.getReportIdx()));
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

    }





    private double calDanish(float S) {

        if (S < 0) {
            S = Math.abs(S);
        }
        float EH = Float.parseFloat(Utill.stringNullCheck(binding.hammaEfficiency.getText().toString()) ? binding.hammaEfficiency.getText().toString() : "0");
        float WR = Float.parseFloat(Utill.stringNullCheck(binding.hammaT.getText().toString()) ? binding.hammaT.getText().toString() : "0");
        float H = Float.parseFloat(Utill.stringNullCheck(binding.fallMeter.getText().toString()) ? binding.fallMeter.getText().toString() : "0");
        float L = Float.parseFloat(Utill.stringNullCheck(binding.intrusionDepth.getText().toString()) ? binding.intrusionDepth.getText().toString() : "0");
        float A = Float.parseFloat(Utill.stringNullCheck(binding.tacoStandard.getText().toString()) ? binding.tacoStandard.getText().toString() : "0");
        float E = Float.parseFloat(Utill.stringNullCheck(binding.screw.getText().toString()) ? binding.screw.getText().toString() : "0");

        double RU = MathUtill.calDanish(EH, WR, (H * 100), (L * 100), A, E, (S / 10));
        if (Double.isInfinite(RU)) {
            return 0;
        } else if (Double.isNaN(RU)) {
            return 0;
        } else {
            return Double.parseDouble(String.format("%.0f",(RU * 9.8)));
        }
    }

    private double calDanish() {

        float S = Float.parseFloat(Utill.stringNullCheck(binding.avgPenetrationValue.getText().toString()) ? binding.avgPenetrationValue.getText().toString() : "0");
        float EH = Float.parseFloat(Utill.stringNullCheck(binding.hammaEfficiency.getText().toString()) ? binding.hammaEfficiency.getText().toString() : "0");
        float WR = Float.parseFloat(Utill.stringNullCheck(binding.hammaT.getText().toString()) ? binding.hammaT.getText().toString() : "0");
        float H = Float.parseFloat(Utill.stringNullCheck(binding.fallMeter.getText().toString()) ? binding.fallMeter.getText().toString() : "0");
        float L = Float.parseFloat(Utill.stringNullCheck(binding.intrusionDepth.getText().toString()) ? binding.intrusionDepth.getText().toString() : "0");
        float A = Float.parseFloat(Utill.stringNullCheck(binding.tacoStandard.getText().toString()) ? binding.tacoStandard.getText().toString() : "0");
        float E = Float.parseFloat(Utill.stringNullCheck(binding.screw.getText().toString()) ? binding.screw.getText().toString() : "0");

        double RU = MathUtill.calDanish(EH, WR, (H * 100), (L * 100), A, E, (S / 10));
        if (Double.isInfinite(RU)) {
            return 0;
        } else if (Double.isNaN(RU)) {
            return 0;
        } else {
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


        List<Ton> tonList = new ArrayList<Ton>();
        for (Ton tList : tonAbsractCommonAdapter.data) {
            tonList.add(new Ton(tList.getName(), tList.getValue()));
        }
        report.setTons(tonList);


        report.setPenetrations(getTotalPenetrationValueList());
        report.setUltimateBearingCapacity(binding.ultimateBearingCapacity.getText().toString());
        report.setCrossSection(binding.tacoStandard.getText().toString());
        report.setHammaEfficiency(binding.hammaEfficiency.getText().toString());
        report.setModulusElasticity(binding.screw.getText().toString());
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

        for (Ton ton : tonList) {
            dbHandlerOfFallMeter.insertPiece(new SqlFallMeter(ton, one.toString()));
        }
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

        List<Ton> tonList = new ArrayList<Ton>();
        for(int i = 0; i < tonAbsractCommonAdapter.data.size(); i++){
            Log.e("SERVERTEST", (i + 1) + "회");
            tonList.add(new Ton((i + 1) + "회", tonAbsractCommonAdapter.data.get(i).getValue()));
        }

        report.setTons(tonList);

        report.setPiece(pieceList);
        report.setPenetrations(getTotalPenetrationValueList());
        report.setTons(getTotalTonValueList());

        report.setUltimateBearingCapacity(binding.ultimateBearingCapacity.getText().toString());
        report.setCrossSection("");
        report.setHammaEfficiency(binding.hammaEfficiency.getText().toString());
        report.setModulusElasticity("");
        report.setBigo(binding.drillingDepthCnt.getText().toString() + "," + binding.tacoStandard.getText().toString()   + "," +  simdoMaxCount );
        report.setSprCol1(binding.fallStandardcm.getText().toString());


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
            for (Ton ton : tonList) {
                dbHandlerOfFallMeter.insertPiece(new SqlFallMeter(ton, one.toString()));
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
                if (convertView == null) {
                    convertView = pieceAbsractCommonAdapter.inflater.inflate(R.layout.piece_listview_item, null);
                    adapterBinding = DataBindingUtil.bind(convertView);
                    adapterBinding.setDomain(pieceAbsractCommonAdapter.data.get(position));
                    convertView.setTag(adapterBinding);
                } else {
                    adapterBinding = (PieceListviewItemBinding) convertView.getTag();
                    adapterBinding.setDomain(pieceAbsractCommonAdapter.data.get(position));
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
                        if (position == 0) {
                            // Log.e("HJLEE", "size : " + pieceAbsractCommonAdapter.data.size());

                            for (int i = 0; i < pieceAbsractCommonAdapter.data.size(); i++) {
                                getPieseEditText(i).setError(null);
                            }
                        } else {
                            getPieseEditText(0).setError(null);
                            getPieseEditText(position).setError(null);
                        }

                    }

                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {

                    }

                    @Override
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


    public void onClickAddCenperPiece(View view) {

        if (pieceAbsractCommonAdapter.data.size() >= 5) {
            //Toast.makeText(getApplicationContext(), "더이상 추가 할 수 없습니다.", Toast.LENGTH_LONG).show();
        } else {
            pieceAbsractCommonAdapter.data.add(pieceAbsractCommonAdapter.data.size() - 1, new Penetration("중단", ""));
            pieceAbsractCommonAdapter.notifyDataSetChanged();
        }

    }

    public void onClickDeleteCenperPiece(View view) {

        for (int i = 1; i < pieceAbsractCommonAdapter.data.size(); i++) {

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
        }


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

        binding.totalConnectWidth.setText(String.valueOf(totalConnectionWidth));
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


    public List<com.wooti.tech.domain.Ton> getTotalTonValueList() {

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
    }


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
            for (int i = 1; i < pieceAbsractCommonAdapter.data.size(); i++) {
                if (getPieseEditText(i).getText().length() == 0) {
                    showEditTextError(getPieseEditText(i), "입력요소", true);
                    isAllWrite = false;
                    return false;
                }

            }
            isAllWrite = true;
            return true;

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




    public boolean isEmptyAllPieseEditText() {
        StringBuilder sb = new StringBuilder();
        if (pieceAbsractCommonAdapter.data.size() <= 0) {
            return false;
        } else {
            for (int i = 0; i < pieceAbsractCommonAdapter.data.size(); i++) {
                View view = binding.pieceListview.getChildAt(i);
                @SuppressLint("WrongViewCast")
                EditText et = (EditText) view.findViewById(R.id.value);
                sb.append(et.getText().toString());
            }
            return sb.toString().length() > 0 ? true : false;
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
        dropMaxCount = 0;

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
        binding.drillingDepthCnt.setText("");
        //심도 0;
        simdoMaxMeter = 0;
        //심도 카운트0;
        simdoMaxCount = 0;

        simdoResetCharacteristic();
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
