package com.vtuproject.exampapersystem.util;

import java.util.regex.Pattern;

public final class SubjectCodeValidator {

    // Older schemes (2015/2017/2018/2021): 2 digits, letters, 1-3 digits, optional letter
    //   examples: 18CS51, 21CSL55, 21MATCS41
    // 2022 scheme: letter B, letters, exactly 3 digits, optional letter
    //   examples: BCS401, BCSL305, BMATCS301, BCS405A
    private static final Pattern FORMAT = Pattern.compile(
            "^([0-9]{2}[A-Z]{2,6}[0-9]{1,3}[A-Z]?|B[A-Z]{2,7}[0-9]{3}[A-Z]?)$");

    private SubjectCodeValidator() { }

    public static boolean isValidFormat(String code) {
        return code != null && FORMAT.matcher(code.trim().toUpperCase()).matches();
    }
}