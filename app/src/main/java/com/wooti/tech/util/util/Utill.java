package com.wooti.tech.util.util;

public class Utill {

    public static boolean stringNullCheck(String str){
        if(str != null){
            return !str.isEmpty();
        }
        return false;
    }

    public static boolean isEmptyOrBlank(String s) {
        return s == null || s.trim().replaceAll("\\s+", "").isEmpty();
    }

    public static boolean hasActualValue(String s) {
        if (s == null) return false;
        String t = s.trim();
        if (t.isEmpty()) return false;
        try {
            // > 0 으로 볼지, != 0 으로 볼지 선택
            return new java.math.BigDecimal(t).compareTo(java.math.BigDecimal.ZERO) > 0;
            // return new BigDecimal(t).compareTo(BigDecimal.ZERO) != 0; // "0/-0/0.0"도 미입력으로
        } catch (NumberFormatException e) {
            // 숫자가 아니면 "입력했다"로 볼지 "무시"할지 정책 선택
            return false; // 보수적으로 무시
        }
    }
}
