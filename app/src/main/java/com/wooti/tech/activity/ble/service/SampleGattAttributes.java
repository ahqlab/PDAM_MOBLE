/*
 * Copyright (C) 2013 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.wooti.tech.activity.ble.service;

import com.wooti.tech.activity.controll.ControllActivity;

import java.util.HashMap;

/**
 * This class includes a small subset of standard GATT attributes for demonstration purposes.
 */
public class SampleGattAttributes {

    private static HashMap<String, String> attributes = new HashMap();
    //WOORI
    public static String WOORI_PARENT_UUID = ControllActivity.bleVersion == "new" ? "0000fff0-0000-1000-8000-00805f9b34fb" : "6e400001-b5a3-f393-e0a9-e50e24dcca9e"; // to be ( WOORISYSTEM )
    //public static String WOORI_PARENT_UUID = "6e400001-b5a3-f393-e0a9-e50e24dcca9e"; // as is (DAS)
    public static String WOORI_NOTI_UUID = ControllActivity.bleVersion == "new" ? "0000fff1-0000-1000-8000-00805f9b34fb" : "6e400003-b5a3-f393-e0a9-e50e24dcca9e"; //to be ( WOORISYSTEM )
    //public static String WOORI_NOTI_UUID = "6e400003-b5a3-f393-e0a9-e50e24dcca9e"; //as is (DAS)


    public static String lookup(String uuid, String defaultName) {
        String name = attributes.get(uuid);
        return name == null ? defaultName : name;
    }
}
