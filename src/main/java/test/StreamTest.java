package test;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class StreamTest {

    public static void main(String[] args) {
        List<String> collect = Stream.of("123", "wdt", "tt").collect(Collectors.toList());
        System.out.println("collect = " + collect);
    }

}
