package test;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

public class DateTest {

    public DateTest(){
        System.out.println("我的天 DateTest");
    }

    public static void main(String[] args) {
//        testDate();
//        testStream();
        testDateCom();
    }

    private static void testDateCom() {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        try {
            Date parseDate = simpleDateFormat.parse("2024-07-16 16:30:30");
            Date date = new Date();
            System.out.println("parseDate.compareTo(date) = " + parseDate.compareTo(date));
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 测试 Stream流
     */
    private static void testStream(){
        List<String> names = Arrays.asList("Tom", "Jack", "Harry", "Lucy");
        List<String> result = names.stream()
                .filter(name -> name.length() <= 4)
                .map(name -> "Mr/Ms " + name)
                .collect(Collectors.toList());
        System.out.println("result = " + result);
    }

    /**
     * 测试 日期
     */
    private static void testDate(){
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(new Date());
        calendar.set(Calendar.DAY_OF_MONTH, 1);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
//        String format = simpleDateFormat.format(calendar.getTime());
//        System.out.println("format = " + format);
//        String message = "我的天";
//        System.out.println("message = " + message);
    }


































}
