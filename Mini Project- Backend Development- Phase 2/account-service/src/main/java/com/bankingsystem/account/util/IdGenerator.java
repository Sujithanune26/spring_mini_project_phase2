package com.bankingsystem.account.util;

import java.util.Random;

public class IdGenerator {
    public static String createAccountNumber(String holderName) {
        String initials = holderName == null ? "USR" :
                holderName.trim().toUpperCase().split("\\s+")[0].substring(0, Math.min(3, holderName.length()));
        int r = new Random().nextInt(9000) + 1000;
        return initials + r;
    }
}
