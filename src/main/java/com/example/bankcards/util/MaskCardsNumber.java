package com.example.bankcards.util;

public class MaskCardsNumber {

    private MaskCardsNumber() {}

    public static String MaskCardNumber(String number){
        return "**** **** **** " + number.substring(number.length() - 4);
    }
}
