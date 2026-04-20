package com.example.movie.utils;

import java.security.MessageDigest;

public class Md5Utils {

    // 加盐使其更难通过彩虹表破解
    private static final String SALT = "Movie_B1sh3&";

    public static String encrypt(String rawText) {
        try {
            String salted = rawText + SALT;
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] array = md.digest(salted.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte item : array) {
                sb.append(Integer.toHexString((item & 0xFF) | 0x100).substring(1, 3));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException("MD5 加密异常", e);
        }
    }
}
