package com.example.cardmanagement.util;

import org.apache.commons.codec.binary.Base64;

public class CardUtils {
    public static String encrypt(String cardNumber) {
        return Base64.encodeBase64String(cardNumber.getBytes());
    }
    public static String decrypt(String enc) {
        return new String(Base64.decodeBase64(enc));
    }
    public static String mask(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < 4) return cardNumber;
        String last4 = cardNumber.substring(cardNumber.length()-4);
        return "**** **** **** " + last4;
    }
}
