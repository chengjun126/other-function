package test;


import java.math.BigDecimal;
import java.math.RoundingMode;

public class BaseTest {

    public static void main(String[] args) {
        testString();
        Object ts = "hwfzsybbb.0081.MSKYDXCSWZXhwfzsybbb-yx-2024-03-0004hwfzsybbb.0081.MSKYDXCSWZXhwfzsybbb-yx-2024-03-0004";
        BigDecimal oriAmount = new BigDecimal("151121.73");
//        BigDecimal oriAmount = new BigDecimal("151121");
//        BigDecimal rate = new BigDecimal("0.74095");
        BigDecimal rate = new BigDecimal("0.74095");
        int locPrecision = 2;
        BigDecimal amount = oriAmount.multiply(rate).setScale(locPrecision, RoundingMode.HALF_UP);
        // 错误 111973.53
        System.out.println("amount = " + amount);
    }

    private static void testString() {
        String s1 = new String("wdt1");
        String s2 = "wdt2";
        testStringChange(s1, s2);
        System.out.println("s1 = " + s1);
        System.out.println("s2 = " + s2);
    }

    private static void testStringChange(String s1, String s2) {
        s1 = "wdt1c";
        s2 = "wdt2c";
    }

}
