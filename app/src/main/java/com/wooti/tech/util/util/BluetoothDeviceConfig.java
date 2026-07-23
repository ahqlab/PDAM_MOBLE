package com.wooti.tech.util.util;

import android.content.Context;
import android.util.Log;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.wooti.tech.dialog.sharedPref.SharedPrefKeys;
import com.wooti.tech.dialog.sharedPref.SharedPrefManager;
import com.wooti.tech.domain.BleDeviceMap;
import com.wooti.tech.domain.CommonListResponse;
import com.wooti.tech.retrofit.NetRetrofit;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BluetoothDeviceConfig {

    private static final String TAG = "BleDeviceConfig";
    private static final String CHECKMAC = "CHECKMAC";

    // 현재 activeMap 의 출처: LOCAL(하드코딩) | CACHE(서버값 로컬캐시) | SERVER(서버 최신)
    private static volatile String source = "LOCAL";

    public static String getSource() { return source; }

    // 서버에서 유래한 매핑인지(캐시 포함). false 면 로컬 하드코딩(DEFAULT_MAP) 사용 중.
    public static boolean isFromServer() { return !"LOCAL".equals(source); }

    // 1) 기존 하드코딩 매핑 = "기본값". 컴파일에 포함되어 항상 즉시 사용 가능(네트워크 불필요).
    //    서버 미배포/오프라인/무응답 시 이 값이 그대로 fallback 으로 쓰인다.
    private static final Map<String, String> DEFAULT_MAP = new HashMap<>();

    static {
        DEFAULT_MAP.put("1", "DA:8F:72:48:F9:05");
        DEFAULT_MAP.put("2", "D5:7A:35:0C:9F:A8");
        DEFAULT_MAP.put("3", "D5:81:42:A6:97:A3");
        DEFAULT_MAP.put("4", "E9:6D:41:30:49:AE");
        DEFAULT_MAP.put("5", "E4:CA:9C:34:A2:F9");
        DEFAULT_MAP.put("6", "E5:A8:D3:13:3B:7F");
        DEFAULT_MAP.put("7", "C8:F3:58:29:81:4F");
        DEFAULT_MAP.put("8", "D2:F5:DF:D3:FC:9B");
        DEFAULT_MAP.put("9", "E9:9B:9A:74:73:C1");
        DEFAULT_MAP.put("10", "EC:45:25:5E:EE:F1");
        DEFAULT_MAP.put("11", "E4:40:5C:37:AA:22");
        DEFAULT_MAP.put("12", "CB:B9:AD:7F:02:08");
        DEFAULT_MAP.put("13", "FE:19:EE:A0:50:59");
        DEFAULT_MAP.put("14", "E2:DF:94:8B:5B:16");
        DEFAULT_MAP.put("15", "D9:83:36:F9:A0:7B");
        DEFAULT_MAP.put("16", "E0:05:37:F9:8A:87");
        DEFAULT_MAP.put("17", "C2:BF:10:B5:FB:9E");
        DEFAULT_MAP.put("18", "FA:C8:51:42:87:16");
        DEFAULT_MAP.put("19", "ED:85:25:24:89:29");
        DEFAULT_MAP.put("20", "F8:82:B5:37:6F:FE");
        DEFAULT_MAP.put("21", "CE:4D:86:1E:DE:5D");
        DEFAULT_MAP.put("22", "C3:C9:14:AD:0D:3D");
        DEFAULT_MAP.put("23", "E4:0C:9D:B7:72:AC");
        DEFAULT_MAP.put("24", "DC:89:21:13:C8:40");
        DEFAULT_MAP.put("25", "D3:EB:81:BC:65:F3");
        DEFAULT_MAP.put("26", "EF:F0:41:D6:A3:DD");
        DEFAULT_MAP.put("27", "EE:A7:CB:58:06:04");
        DEFAULT_MAP.put("28", "CD:E2:5F:EB:1B:5A");
        DEFAULT_MAP.put("29", "EA:2A:0D:EC:26:28");
        DEFAULT_MAP.put("30", "D7:8F:33:DB:AF:85");
        DEFAULT_MAP.put("31", "E6:BA:44:A4:C0:99");
        DEFAULT_MAP.put("32", "DB:CF:E5:DB:9E:2F");
        DEFAULT_MAP.put("33", "C5:B8:C1:73:86:53");
        DEFAULT_MAP.put("34", "C6:C5:C3:D9:5F:CE");
        DEFAULT_MAP.put("35", "C2:1A:67:4F:39:35");
        DEFAULT_MAP.put("36", "D6:8D:91:AF:27:BC");
        DEFAULT_MAP.put("37", "DE:D6:96:57:D9:F8");
        DEFAULT_MAP.put("38", "D6:03:FE:9C:31:86");
        DEFAULT_MAP.put("39", "DD:D6:9B:3D:94:EE");
        DEFAULT_MAP.put("40", "CE:6A:22:47:CB:AA");
        DEFAULT_MAP.put("41", "E1:73:E7:75:81:C4");
        DEFAULT_MAP.put("42", "F9:F3:8D:A3:B4:BB");
        DEFAULT_MAP.put("43", "D1:AE:7A:E3:BA:78");
        DEFAULT_MAP.put("44", "E3:11:D8:61:6B:F4");
        DEFAULT_MAP.put("45", "C1:11:EC:FE:3C:71");
        DEFAULT_MAP.put("46", "ED:FA:DF:FC:9B:AC");
        DEFAULT_MAP.put("47", "E6:3E:5F:91:14:F7");
        DEFAULT_MAP.put("48", "E5:83:7F:DD:CF:9E");
        DEFAULT_MAP.put("49", "CA:17:C7:78:03:B5");
        DEFAULT_MAP.put("50", "DD:18:E6:62:BF:7B");
        DEFAULT_MAP.put("51", "EE:2B:C5:52:06:C4");
        DEFAULT_MAP.put("52", "F7:E6:7B:23:4C:7F");
        DEFAULT_MAP.put("53", "C7:6E:29:2F:DB:9C");
        DEFAULT_MAP.put("54", "E9:F6:B4:FA:BA:F1");
        DEFAULT_MAP.put("55", "D2:27:61:1F:B2:45");
        DEFAULT_MAP.put("56", "C1:E9:E2:A2:96:94");
        DEFAULT_MAP.put("57", "DD:A6:F9:25:C8:2D");
        DEFAULT_MAP.put("58", "D3:A9:EB:E6:43:89");
        DEFAULT_MAP.put("59", "FD:67:78:8E:10:D9");
        DEFAULT_MAP.put("60", "C5:22:FC:C3:93:EE");
        DEFAULT_MAP.put("61", "E6:E6:17:B2:C7:72");
        DEFAULT_MAP.put("62", "EC:4A:C9:42:D9:78");
        DEFAULT_MAP.put("63", "C8:A8:11:3C:84:E0");
        DEFAULT_MAP.put("64", "F1:33:2E:A6:17:45");
        DEFAULT_MAP.put("65", "E1:64:70:4A:03:B6");
        DEFAULT_MAP.put("66", "E9:63:E3:42:96:7A");
        DEFAULT_MAP.put("67", "FA:72:F8:72:2C:C7");
        DEFAULT_MAP.put("68", "FC:9E:1A:A3:89:4C");
        DEFAULT_MAP.put("69", "F7:A6:55:7A:B6:BD");
        DEFAULT_MAP.put("70", "E0:8F:70:40:D0:1F");
        DEFAULT_MAP.put("71", "D3:0F:21:42:6C:12");
        DEFAULT_MAP.put("72", "DF:47:39:0A:96:69");
        DEFAULT_MAP.put("73", "F9:A9:70:DE:BB:B9");
        DEFAULT_MAP.put("74", "F3:D9:BC:54:0A:37");
        DEFAULT_MAP.put("75", "DC:F2:E5:F5:AF:15");
        DEFAULT_MAP.put("76", "C2:80:39:4D:60:0E");
        DEFAULT_MAP.put("77", "E7:B3:15:41:94:42");
        DEFAULT_MAP.put("78", "F0:57:7A:60:8B:22");
        DEFAULT_MAP.put("79", "E6:BF:E9:E5:D5:94");
        DEFAULT_MAP.put("80", "C3:1E:C8:76:C9:89");
        DEFAULT_MAP.put("81", "DC:CF:8C:04:94:90");
        DEFAULT_MAP.put("82", "D9:C5:0E:77:70:20");
        DEFAULT_MAP.put("83", "FE:91:75:DB:A8:6A");
        DEFAULT_MAP.put("84", "C0:50:01:C0:88:BC");
        DEFAULT_MAP.put("85", "DA:54:08:28:8E:0E");
        DEFAULT_MAP.put("86", "CA:4B:D4:CF:47:D6");
        DEFAULT_MAP.put("87", "F5:41:E6:88:D7:E5");
        DEFAULT_MAP.put("88", "C7:DF:BD:D4:E4:E9");
        DEFAULT_MAP.put("89", "EE:C2:2F:8C:07:FE");
        DEFAULT_MAP.put("90", "F4:85:14:8E:69:15");
        DEFAULT_MAP.put("91", "E0:9A:45:BF:BA:8E");
        DEFAULT_MAP.put("92", "F3:0A:F2:34:2C:3D");
        DEFAULT_MAP.put("93", "C9:CB:AC:C2:C8:36");
        DEFAULT_MAP.put("94", "DF:15:80:83:A7:E9");
        DEFAULT_MAP.put("95", "EE:85:5B:74:75:AF");
        DEFAULT_MAP.put("96", "D6:45:01:C8:BA:5D");
        DEFAULT_MAP.put("97", "E2:56:65:66:38:2E");
        DEFAULT_MAP.put("98", "E6:4A:0C:08:84:A0");
        DEFAULT_MAP.put("99", "C4:A7:01:94:EC:1E");
        DEFAULT_MAP.put("100", "DE:5D:47:56:6C:D3");
        DEFAULT_MAP.put("101", "DA:95:F3:48:2A:D4");
        DEFAULT_MAP.put("102", "F8:B9:C2:F3:DA:3E");
        DEFAULT_MAP.put("103", "F0:DB:CE:82:3B:8B");
        DEFAULT_MAP.put("104", "D5:6A:2E:D0:16:31");
        DEFAULT_MAP.put("105", "F5:E5:C0:44:C8:09");
        DEFAULT_MAP.put("106", "CB:A6:75:11:3B:39");
        DEFAULT_MAP.put("107", "FD:C0:AA:64:08:E5");
        DEFAULT_MAP.put("108", "D0:D4:34:70:03:E2");
        DEFAULT_MAP.put("109", "DE:79:3F:D1:D5:88");
        DEFAULT_MAP.put("110", "F8:9F:1A:80:5A:94");
        DEFAULT_MAP.put("111", "C1:5B:DB:C4:3E:5C");
        DEFAULT_MAP.put("112", "F6:B1:B7:D8:2D:43");
        DEFAULT_MAP.put("113", "E7:89:7E:78:2D:FE");
        DEFAULT_MAP.put("114", "C0:AF:47:6F:C0:9F");
        DEFAULT_MAP.put("115", "CB:D8:26:53:B6:E0");
        DEFAULT_MAP.put("116", "EB:3B:79:41:60:FD");
        DEFAULT_MAP.put("117", "DF:79:BD:5E:85:BA");
        DEFAULT_MAP.put("118", "E7:16:B6:04:D2:9F");
        DEFAULT_MAP.put("119", "C8:18:A2:DD:2E:C7");
        DEFAULT_MAP.put("120", "CC:F8:A6:12:60:5F");
        DEFAULT_MAP.put("121", "F7:DF:22:32:DE:EA");
        DEFAULT_MAP.put("122", "C7:F6:CC:A0:56:63");
        DEFAULT_MAP.put("123", "D5:5F:44:D1:F1:D0");
        DEFAULT_MAP.put("124", "CF:AA:E2:30:F5:6A");
        DEFAULT_MAP.put("125", "F6:D4:62:06:73:DC");
        DEFAULT_MAP.put("126", "D9:93:60:07:DF:AD");
        DEFAULT_MAP.put("127", "F0:01:52:59:82:C0");
        DEFAULT_MAP.put("128", "EE:8B:94:FC:5D:1D");
        DEFAULT_MAP.put("129", "D8:91:6C:3E:C4:91");
        DEFAULT_MAP.put("130", "CA:8C:66:E5:02:6A");
        DEFAULT_MAP.put("131", "C9:8D:7E:B9:91:29");
        DEFAULT_MAP.put("132", "EF:B8:C9:84:B2:32");
        DEFAULT_MAP.put("133", "C6:35:E9:37:58:7C");
        DEFAULT_MAP.put("134", "F7:AF:2D:6A:96:B4");
        DEFAULT_MAP.put("135", "F6:C6:85:17:B8:3C");
        DEFAULT_MAP.put("136", "D8:83:A6:94:1D:A3");
        DEFAULT_MAP.put("200", "5C:F2:86:45:E4:50");
        DEFAULT_MAP.put("201", "5C:F2:86:45:E4:2E");
        DEFAULT_MAP.put("202", "5C:F2:86:45:E4:52");
        DEFAULT_MAP.put("203", "5C:F2:86:45:E4:53");
        DEFAULT_MAP.put("204", "5C:F2:86:45:E4:4E");
        DEFAULT_MAP.put("205", "5C:F2:86:45:E4:1A");
        DEFAULT_MAP.put("206", "5C:F2:86:45:E4:59");
        DEFAULT_MAP.put("207", "5C:F2:86:45:E4:5D");
        DEFAULT_MAP.put("208", "5C:F2:86:45:E4:51");
        DEFAULT_MAP.put("209", "5C:F2:86:45:E4:4F");
        DEFAULT_MAP.put("210", "5C:F2:86:45:E4:12");
        DEFAULT_MAP.put("211", "5C:F2:86:45:E4:5C");
        DEFAULT_MAP.put("212", "5C:F2:86:45:E4:58");
        DEFAULT_MAP.put("213", "5C:F2:86:45:E4:5A");
        DEFAULT_MAP.put("214", "5C:F2:86:45:E4:81");
        DEFAULT_MAP.put("215", "5C:F2:86:45:E4:37");
        DEFAULT_MAP.put("216", "5C:F2:86:45:E4:56");
        DEFAULT_MAP.put("217", "5C:F2:86:45:E4:54");
        DEFAULT_MAP.put("218", "5C:F2:86:45:E4:57");
        DEFAULT_MAP.put("219", "5C:F2:86:45:E4:61");
        DEFAULT_MAP.put("220", "5C:F2:86:45:E4:9F");
        DEFAULT_MAP.put("221", "5C:F2:86:45:E4:1C");
        DEFAULT_MAP.put("222", "5C:F2:86:45:E4:99");
        DEFAULT_MAP.put("223", "5C:F2:86:45:E4:AB");
        DEFAULT_MAP.put("224", "5C:F2:86:45:E4:8C");
        DEFAULT_MAP.put("225", "5C:F2:86:45:E4:9A");
        DEFAULT_MAP.put("226", "5C:F2:86:45:E3:FA");
        DEFAULT_MAP.put("227", "5C:F2:86:45:E4:AD");
        DEFAULT_MAP.put("228", "5C:F2:86:45:E4:91");
        DEFAULT_MAP.put("229", "5C:F2:86:45:E4:A3");
        DEFAULT_MAP.put("230", "5C:F2:86:45:E4:92");
        DEFAULT_MAP.put("231", "5C:F2:86:45:E4:0B");
        DEFAULT_MAP.put("232", "5C:F2:86:45:E4:A4");
        DEFAULT_MAP.put("233", "5C:F2:86:45:E4:9B");
        DEFAULT_MAP.put("234", "5C:F2:86:45:E4:95");
        DEFAULT_MAP.put("235", "5C:F2:86:45:E4:B1");
        DEFAULT_MAP.put("236", "5C:F2:86:45:E4:A8");
        DEFAULT_MAP.put("237", "5C:F2:86:45:E3:FB");
        DEFAULT_MAP.put("238", "5C:F2:86:45:E4:20");
        DEFAULT_MAP.put("239", "5C:F2:86:45:E4:24");
        DEFAULT_MAP.put("240", "5C:F2:86:45:E4:5B");
        DEFAULT_MAP.put("241", "5C:F2:86:45:E4:55");
        DEFAULT_MAP.put("242", "5C:F2:86:45:E4:7B");
        DEFAULT_MAP.put("243", "5C:F2:86:45:E4:6E");
        DEFAULT_MAP.put("244", "5C:F2:86:45:E4:66");
        DEFAULT_MAP.put("245", "5C:F2:86:45:E4:68");
        DEFAULT_MAP.put("246", "5C:F2:86:45:E4:65");
        DEFAULT_MAP.put("247", "5C:F2:86:45:E4:6C");
        DEFAULT_MAP.put("248", "5C:F2:86:45:E9:92");
        DEFAULT_MAP.put("249", "5C:F2:86:45:E8:6F");
        DEFAULT_MAP.put("250", "5C:F2:86:45:E7:28");
        DEFAULT_MAP.put("251", "5C:F2:86:45:E4:84");
        DEFAULT_MAP.put("252", "5C:F2:86:45:E9:A9");
        DEFAULT_MAP.put("253", "5C:F2:86:45:E4:77");
        DEFAULT_MAP.put("254", "5C:F2:86:45:E4:7A");
        DEFAULT_MAP.put("255", "5C:F2:86:45:E4:63");
        DEFAULT_MAP.put("256", "5C:F2:86:45:E4:80");
        DEFAULT_MAP.put("257", "5C:F2:86:45:E4:72");
        DEFAULT_MAP.put("258", "5C:F2:86:45:E8:66");
        DEFAULT_MAP.put("259", "5C:F2:86:45:E4:71");
        DEFAULT_MAP.put("260", "5C:F2:86:45:E4:85");
        DEFAULT_MAP.put("261", "5C:F2:86:45:E4:75");
        DEFAULT_MAP.put("262", "5C:F2:86:45:E9:C6");
        DEFAULT_MAP.put("263", "5C:F2:86:45:E8:51");
        DEFAULT_MAP.put("264", "5C:F2:86:45:E4:6A");
        DEFAULT_MAP.put("265", "5C:F2:86:46:BF:93");
        DEFAULT_MAP.put("266", "5C:F2:86:46:BF:EE");
        DEFAULT_MAP.put("267", "5C:F2:86:46:BF:DA");
        DEFAULT_MAP.put("268", "5C:F2:86:46:C0:3A");
        DEFAULT_MAP.put("269", "5C:F2:86:46:C0:2B");
        DEFAULT_MAP.put("270", "5C:F2:86:46:C0:1C");
        DEFAULT_MAP.put("271", "5C:F2:86:46:C0:0F");
        DEFAULT_MAP.put("272", "5C:F2:86:46:BF:AA");
        DEFAULT_MAP.put("273", "5C:F2:86:46:BF:FA");
        DEFAULT_MAP.put("274", "5C:F2:86:45:E4:7D");
        DEFAULT_MAP.put("275", "5C:F2:86:46:C0:28");
        DEFAULT_MAP.put("276", "5C:F2:86:46:BF:C1");
        DEFAULT_MAP.put("277", "5C:F2:86:46:BF:E2");
        DEFAULT_MAP.put("278", "5C:F2:86:46:BF:F0");
        DEFAULT_MAP.put("279", "5C:F2:86:46:BF:E7");
        DEFAULT_MAP.put("280", "5C:F2:86:46:C0:21");
        DEFAULT_MAP.put("281", "5C:F2:86:46:BF:F6");
        DEFAULT_MAP.put("282", "5C:F2:86:46:C0:25");
        DEFAULT_MAP.put("283", "5C:F2:86:46:BF:7D");
        DEFAULT_MAP.put("284", "5C:F2:86:46:BF:FC");
        DEFAULT_MAP.put("285", "5C:F2:86:45:E4:86");
        DEFAULT_MAP.put("286", "5C:F2:86:46:C0:1F");
        DEFAULT_MAP.put("287", "5C:F2:86:46:BF:8A");
        DEFAULT_MAP.put("288", "5C:F2:86:45:E4:76");
        DEFAULT_MAP.put("289", "5C:F2:86:46:BF:F1");
        DEFAULT_MAP.put("290", "5C:F2:86:45:E9:8D");
        DEFAULT_MAP.put("291", "5C:F2:86:45:E4:8B");
        DEFAULT_MAP.put("292", "5C:F2:86:45:E4:60");
        DEFAULT_MAP.put("293", "5C:F2:86:46:BF:9B");
        DEFAULT_MAP.put("294", "5C:F2:86:46:C0:17");
        DEFAULT_MAP.put("295", "5C:F2:86:45:E4:69");
        DEFAULT_MAP.put("296", "5C:F2:86:46:C0:0B");
        DEFAULT_MAP.put("297", "5C:F2:86:45:E4:2F");
        DEFAULT_MAP.put("298", "5C:F2:86:45:E4:83");
        DEFAULT_MAP.put("299", "5C:F2:86:46:BF:88");
        DEFAULT_MAP.put("300", "5C:F2:86:46:BF:E3");
        DEFAULT_MAP.put("301", "5C:F2:86:45:E9:7B");
        DEFAULT_MAP.put("302", "5C:F2:86:45:E9:A3");
        DEFAULT_MAP.put("303", "5C:F2:86:45:E4:89");
        DEFAULT_MAP.put("304", "5C:F2:86:46:C0:1D");
        DEFAULT_MAP.put("305", "5C:F2:86:46:BF:EC");
        DEFAULT_MAP.put("306", "5C:F2:86:46:BF:81");
        DEFAULT_MAP.put("307", "5C:F2:86:46:BF:77");
        DEFAULT_MAP.put("308", "5C:F2:86:46:C0:20");
        DEFAULT_MAP.put("309", "5C:F2:86:46:BF:D0");
        DEFAULT_MAP.put("310", "5C:F2:86:46:BF:72");
        DEFAULT_MAP.put("311", "5C:F2:86:45:E9:BA");
        DEFAULT_MAP.put("312", "5C:F2:86:46:C0:2A");
        DEFAULT_MAP.put("313", "5C:F2:86:46:BF:DD");
        DEFAULT_MAP.put("314", "5C:F2:86:46:C0:38");
        DEFAULT_MAP.put("315", "5C:F2:86:46:BF:A0");
        DEFAULT_MAP.put("316", "5C:F2:86:46:BF:B2");
        DEFAULT_MAP.put("317", "5C:F2:86:46:C0:05");
        DEFAULT_MAP.put("318", "5C:F2:86:46:BF:96");
        DEFAULT_MAP.put("319", "5C:F2:86:46:BF:91");
        DEFAULT_MAP.put("320", "5C:F2:86:46:C0:3F");
        DEFAULT_MAP.put("321", "5C:F2:86:46:BF:B3");
        DEFAULT_MAP.put("322", "5C:F2:86:46:C0:01");
        DEFAULT_MAP.put("323", "5C:F2:86:46:BF:71");
        DEFAULT_MAP.put("324", "5C:F2:86:45:E4:70");
        DEFAULT_MAP.put("325", "5C:F2:86:46:FC:B5");
        DEFAULT_MAP.put("326", "5C:F2:86:46:FC:7C");
        DEFAULT_MAP.put("327", "5C:F2:86:46:C0:24");
        DEFAULT_MAP.put("328", "5C:F2:86:46:FC:A3");
        DEFAULT_MAP.put("329", "5C:F2:86:46:FC:AB");
        DEFAULT_MAP.put("330", "5C:F2:86:46:FC:A6");
        DEFAULT_MAP.put("331", "5C:F2:86:46:FC:A4");
        DEFAULT_MAP.put("332", "5C:F2:86:46:FC:A2");
        DEFAULT_MAP.put("333", "5C:F2:86:46:BF:D8");
        DEFAULT_MAP.put("334", "5C:F2:86:46:BF:D3");
        DEFAULT_MAP.put("335", "5C:F2:86:46:BF:FE");
        DEFAULT_MAP.put("336", "5C:F2:86:46:FC:9B");
        DEFAULT_MAP.put("337", "5C:F2:86:46:BF:A5");
        DEFAULT_MAP.put("338", "5C:F2:86:46:BF:F4");
        DEFAULT_MAP.put("339", "5C:F2:86:46:FC:B0");
        DEFAULT_MAP.put("340", "5C:F2:86:46:FC:AC");
        DEFAULT_MAP.put("341", "5C:F2:86:46:BF:F3");
        DEFAULT_MAP.put("342", "5C:F2:86:46:C0:39");
        DEFAULT_MAP.put("343", "5C:F2:86:46:BF:CB");
        DEFAULT_MAP.put("344", "5C:F2:86:46:BF:DE");
        DEFAULT_MAP.put("345", "5C:F2:86:46:FC:9E");
        DEFAULT_MAP.put("346", "5C:F2:86:46:FC:9D");
        DEFAULT_MAP.put("347", "5C:F2:86:46:FC:A7");
        DEFAULT_MAP.put("348", "5C:F2:86:46:C0:03");
        DEFAULT_MAP.put("349", "5C:F2:86:46:FC:99");
        DEFAULT_MAP.put("350", "5C:F2:86:46:FC:A5");
        DEFAULT_MAP.put("351", "5C:F2:86:46:FC:86");
        DEFAULT_MAP.put("352", "5C:F2:86:46:BF:C3");
        DEFAULT_MAP.put("353", "5C:F2:86:46:FC:93");
        DEFAULT_MAP.put("354", "5C:F2:86:46:FC:9C");
        DEFAULT_MAP.put("355", "5C:F2:86:46:FC:88");
        DEFAULT_MAP.put("356", "5C:F2:86:46:FC:7F");
        DEFAULT_MAP.put("357", "5C:F2:86:46:FC:90");
        DEFAULT_MAP.put("358", "5C:F2:86:46:FC:73");
        DEFAULT_MAP.put("359", "5C:F2:86:46:FC:A0");
        DEFAULT_MAP.put("360", "5C:F2:86:46:FC:84");
        DEFAULT_MAP.put("361", "5C:F2:86:46:FC:8C");
        DEFAULT_MAP.put("362", "5C:F2:86:46:FC:74");
        DEFAULT_MAP.put("363", "5C:F2:86:46:FB:B8");
        DEFAULT_MAP.put("364", "5C:F2:86:46:FB:BF");
        DEFAULT_MAP.put("365", "5C:F2:86:46:FC:AA");
        DEFAULT_MAP.put("366", "5C:F2:86:46:FB:C4");
        DEFAULT_MAP.put("367", "5C:F2:86:46:FC:BB");
        DEFAULT_MAP.put("368", "5C:F2:86:46:FC:89");
        DEFAULT_MAP.put("369", "5C:F2:86:46:FC:92");
        DEFAULT_MAP.put("370", "5C:F2:86:46:FC:C5");
        DEFAULT_MAP.put("371", "5C:F2:86:46:FC:8B");
        DEFAULT_MAP.put("372", "5C:F2:86:46:FC:7B");
        DEFAULT_MAP.put("373", "5C:F2:86:46:FC:70");
        DEFAULT_MAP.put("374", "5C:F2:86:46:FC:7A");
        DEFAULT_MAP.put("375", "5C:F2:86:46:FC:6B");
        DEFAULT_MAP.put("376", "5C:F2:86:46:FC:76");
        DEFAULT_MAP.put("377", "5C:F2:86:46:FC:71");
        DEFAULT_MAP.put("378", "5C:F2:86:46:FD:11");
        DEFAULT_MAP.put("379", "5C:F2:86:46:FC:3E");
        DEFAULT_MAP.put("380", "5C:F2:86:46:FD:14");
        DEFAULT_MAP.put("381", "5C:F2:86:46:FD:17");
        DEFAULT_MAP.put("382", "5C:F2:86:46:FD:13");
        DEFAULT_MAP.put("383", "5C:F2:86:46:FD:1D");
        DEFAULT_MAP.put("384", "5C:F2:86:46:FC:3F");
        DEFAULT_MAP.put("385", "5C:F2:86:46:FC:72");
        DEFAULT_MAP.put("386", "5C:F2:86:46:FC:28");
        DEFAULT_MAP.put("387", "5C:F2:86:46:FC:98");
        DEFAULT_MAP.put("388", "5C:F2:86:46:FC:77");
        DEFAULT_MAP.put("389", "5C:F2:86:46:FC:69");
        DEFAULT_MAP.put("390", "5C:F2:86:46:FC:27");
        DEFAULT_MAP.put("391", "5C:F2:86:46:FC:3D");
        DEFAULT_MAP.put("392", "5C:F2:86:46:FD:18");
        DEFAULT_MAP.put("393", "5C:F2:86:46:FD:1C");
        DEFAULT_MAP.put("394", "5C:F2:86:46:FC:78");
        DEFAULT_MAP.put("395", "5C:F2:86:46:FC:25");
        DEFAULT_MAP.put("396", "5C:F2:86:46:FC:4F");
        DEFAULT_MAP.put("397", "5C:F2:86:46:FD:19");
        DEFAULT_MAP.put("398", "5C:F2:86:46:FC:26");
        DEFAULT_MAP.put("399", "5C:F2:86:46:FC:31");
        DEFAULT_MAP.put("400", "5C:F2:86:46:FC:6F");
        DEFAULT_MAP.put("401", "5C:F2:86:46:FC:5A");
        DEFAULT_MAP.put("402", "5C:F2:86:46:FB:D8");
        DEFAULT_MAP.put("403", "5C:F2:86:49:36:6A");
        DEFAULT_MAP.put("404", "5C:F2:86:46:FC:24");
        DEFAULT_MAP.put("405", "5C:F2:86:46:FC:6D");
        DEFAULT_MAP.put("406", "5C:F2:86:46:FC:A8");
        DEFAULT_MAP.put("407", "5C:F2:86:46:FC:C0");
        DEFAULT_MAP.put("408", "5C:F2:86:46:FC:4D");
        DEFAULT_MAP.put("409", "5C:F2:86:46:FD:10");
        DEFAULT_MAP.put("410", "5C:F2:86:46:FD:15");
        DEFAULT_MAP.put("411", "5C:F2:86:46:FD:12");
        DEFAULT_MAP.put("412", "5C:F2:86:46:FC:6A");
        DEFAULT_MAP.put("413", "5C:F2:86:46:FC:B9");
        DEFAULT_MAP.put("414", "5C:F2:86:49:81:0B");
        DEFAULT_MAP.put("415", "5C:F2:86:46:FC:6E");
        DEFAULT_MAP.put("416", "5C:F2:86:46:FC:46");
        DEFAULT_MAP.put("417", "5C:F2:86:49:7F:ED");
        DEFAULT_MAP.put("418", "5C:F2:86:46:FC:B4");
        DEFAULT_MAP.put("419", "5C:F2:86:46:FC:2A");
        DEFAULT_MAP.put("420", "5C:F2:86:46:FC:75");
        DEFAULT_MAP.put("421", "5C:F2:86:46:FD:16");
        DEFAULT_MAP.put("422", "5C:F2:86:46:FC:4E");
        DEFAULT_MAP.put("423", "5C:F2:86:46:FC:1F");
        DEFAULT_MAP.put("424", "5C:F2:86:46:FC:4B");
        DEFAULT_MAP.put("425", "5C:F2:86:46:FC:50");
        DEFAULT_MAP.put("426", "5C:F2:86:46:FC:48");
        DEFAULT_MAP.put("427", "5C:F2:86:49:7F:EB");
        DEFAULT_MAP.put("428", "5C:F2:86:46:FC:B1");
        DEFAULT_MAP.put("429", "5C:F2:86:46:FC:C9");
        DEFAULT_MAP.put("430", "5C:F2:86:46:FC:19");
        DEFAULT_MAP.put("431", "5C:F2:86:46:FC:1D");
        DEFAULT_MAP.put("432", "5C:F2:86:49:7B:1E");
        DEFAULT_MAP.put("433", "5C:F2:86:49:7B:21");
        DEFAULT_MAP.put("434", "5C:F2:86:49:7B:1D");
        DEFAULT_MAP.put("435", "5C:F2:86:49:7A:EC");
        DEFAULT_MAP.put("436", "5C:F2:86:49:80:4A");
        DEFAULT_MAP.put("437", "5C:F2:86:49:80:5D");
        DEFAULT_MAP.put("438", "5C:F2:86:49:7B:2E");
        DEFAULT_MAP.put("439", "5C:F2:86:49:7B:0B");
        DEFAULT_MAP.put("440", "5C:F2:86:49:7A:FC");
        DEFAULT_MAP.put("441", "5C:F2:86:49:80:5C");
        DEFAULT_MAP.put("442", "5C:F2:86:49:80:24");
        DEFAULT_MAP.put("443", "5C:F2:86:49:80:3C");
        DEFAULT_MAP.put("444", "5C:F2:86:49:80:2A");
        DEFAULT_MAP.put("445", "5C:F2:86:49:7B:2B");
        DEFAULT_MAP.put("446", "5C:F2:86:49:7B:4D");
        DEFAULT_MAP.put("447", "5C:F2:86:49:7B:16");
        DEFAULT_MAP.put("448", "5C:F2:86:49:7B:5B");
        DEFAULT_MAP.put("449", "5C:F2:86:49:7A:FB");
        DEFAULT_MAP.put("450", "5C:F2:86:49:80:59");
        DEFAULT_MAP.put("451", "5C:F2:86:49:7B:4E");
        DEFAULT_MAP.put("452", "5C:F2:86:49:7B:04");
        DEFAULT_MAP.put("453", "5C:F2:86:49:7B:12");
        DEFAULT_MAP.put("454", "5C:F2:86:49:80:58");
        //main
    }

    // 2) 실제 조회에 쓰는 맵. 시작부터 DEFAULT_MAP 으로 채운다(네트워크 불필요).
    //    서버 갱신이 성공했을 때만 이 참조가 교체된다. volatile 로 스캔 스레드에서 최신 참조를 본다.
    private static volatile Map<String, String> activeMap = new HashMap<>(DEFAULT_MAP);

    // 3) BLE 스캔이 호출하는 함수. 순수 메모리 조회 → 네트워크 절대 안 탐 → 연결 지연 0.
    public static String getAddress(String key) {
        Map<String, String> m = activeMap;
        String addr = (m != null) ? m.get(key) : null;
        if (addr == null) {
            addr = DEFAULT_MAP.get(key); // 안전장치: 어떤 이유로든 activeMap 이 비면 기본값
        }
        return addr;
    }

    // 4) 로컬 캐시(SharedPreferences)에서 매핑 로딩. 메모리 로딩만, 네트워크 아님.
    //    앱 시작/로그인 시 먼저 호출해두면 서버 응답 전에도 최신 캐시로 동작한다.
    public static void loadFromCache(Context ctx) {
        try {
            String json = SharedPrefManager.getInstance(ctx).getStringExtra(SharedPrefKeys.SHARED_BLE_MAP_JSON);
            if (json != null && !json.isEmpty()) {
                Type type = new TypeToken<Map<String, String>>() {}.getType();
                Map<String, String> cached = new Gson().fromJson(json, type);
                if (cached != null && !cached.isEmpty()) {
                    activeMap = cached;
                    source = "CACHE";
                    Log.d(CHECKMAC, "BLE 매핑 캐시 로딩 완료(서버값 캐시). size=" + cached.size());
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "loadFromCache fail: " + e.getMessage());
            // 실패해도 activeMap(기본값/기존 캐시) 유지
        }
    }

    // 5) 서버에서 최신 매핑을 "백그라운드"로 갱신. BLE 스캔 경로와 무관한 시점(로그인 등)에만 호출할 것.
    //    - enqueue(비동기)라 메인/BLE 스레드를 막지 않음.
    //    - 서버 미배포(404)/빈 응답/타임아웃 → 아무것도 안 바꿈 → 기존(하드코딩/캐시) 그대로 사용.
    //    - 성공했을 때만 activeMap 교체 + 캐시 저장.
    public static void refreshFromServerAsync(final Context ctx) {
        // 우선 캐시가 있으면 즉시 반영(네트워크 아님)
        loadFromCache(ctx);

        try {
            NetRetrofit.getInstance().getLoginService().getBleDeviceMap()
                    .enqueue(new Callback<CommonListResponse<BleDeviceMap>>() {
                        @Override
                        public void onResponse(Call<CommonListResponse<BleDeviceMap>> call,
                                               Response<CommonListResponse<BleDeviceMap>> response) {
                            // 1) HTTP 실패(404=엔드포인트 미배포/경로없음, 5xx=서버오류 등) → 기존 매핑 유지
                            if (!response.isSuccessful()) {
                                Log.d(CHECKMAC, "서버 엔드포인트 응답 실패(code=" + response.code()
                                        + " / 404=아직 미배포 또는 경로없음) → 기존 매핑 유지. source=" + source);
                                return;
                            }
                            // 2) 200 이지만 데이터가 비어있음(body/domain null 또는 빈 배열) → 기존 매핑 유지
                            if (response.body() == null
                                    || response.body().getDomain() == null
                                    || response.body().getDomain().isEmpty()) {
                                Log.d(CHECKMAC, "서버 응답 정상(code=" + response.code() + ") 이나 데이터 없음("
                                        + (response.body() == null ? "body=null"
                                        : (response.body().getDomain() == null ? "domain=null" : "empty"))
                                        + ") → 기존 매핑 유지. source=" + source);
                                return;
                            }
                            List<BleDeviceMap> list = response.body().getDomain();
                            Map<String, String> fresh = new HashMap<>();
                            for (BleDeviceMap item : list) {
                                if (item != null && item.getBlueNo() != null && item.getMacAddress() != null) {
                                    fresh.put(item.getBlueNo(), item.getMacAddress());
                                }
                            }
                            if (fresh.isEmpty()) {
                                // 항목은 있으나 유효한 blueNo/MAC이 하나도 없음 → 기존 매핑 유지
                                Log.d(CHECKMAC, "서버 데이터에 유효한 blueNo/MAC 없음 → 기존 매핑 유지. source=" + source);
                                return;
                            }
                            activeMap = fresh; // 성공 시에만 교체
                            source = "SERVER";
                            try {
                                String json = new Gson().toJson(fresh);
                                SharedPrefManager.getInstance(ctx)
                                        .putStringExtra(SharedPrefKeys.SHARED_BLE_MAP_JSON, json);
                            } catch (Exception e) {
                                Log.e(TAG, "cache save fail: " + e.getMessage());
                            }
                            Log.d(CHECKMAC, "BLE 매핑 서버 갱신 완료(서버 최신). size=" + fresh.size());
                        }

                        @Override
                        public void onFailure(Call<CommonListResponse<BleDeviceMap>> call, Throwable t) {
                            // 실제 무응답: 인터넷 끊김/DNS실패/연결거부/타임아웃(6초 초과)/파싱실패 등
                            // → 아무것도 안 바꿈. activeMap(기존 캐시/하드코딩) 그대로 사용.
                            Log.d(CHECKMAC, "서버 통신 실패(인터넷불가/타임아웃 등: "
                                    + (t != null ? t.getClass().getSimpleName() + " " + t.getMessage() : "unknown")
                                    + ") → 기존 매핑 유지. source=" + source);
                        }
                    });
        } catch (Exception e) {
            Log.e(TAG, "refresh enqueue fail: " + e.getMessage());
        }
    }
}
