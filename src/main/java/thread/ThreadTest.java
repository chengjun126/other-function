package thread;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ThreadTest {

    public static void main(String[] args) {
        try {
            threadRun();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    public static void threadRun() throws InterruptedException {
        // 线程数量
        int task = 10;
        // 线程池
        ExecutorService executorService = Executors.newFixedThreadPool(task);
        Map<Object, List<Object>> paramMap = new HashMap<>();
        Map<Object, List<Object>> resultMap = new HashMap<>();
        int batch = 1000;
        int total = 13200;
        int loop = total % batch > 0 ? total / batch + 1 : total / batch;
        List<Object> dataList = new ArrayList<>();
        for (int i = 0; i < total; i++) {
            dataList.add(i);
        }
        for (int i = 0; i < loop; i++) {
            int begin = (i) * batch;
            int end = 0;
            if (i == loop - 1) {
                // 最后一批
                end = total - 1;
            } else {
                end = (i+1) * batch;
            }
            paramMap.put(i, dataList.subList(begin, end));
        }
        // 闭锁
        CountDownLatch countDownLatch = new CountDownLatch(loop);
        for (Map.Entry<Object, List<Object>> paramMapEntry : paramMap.entrySet()) {
            resultMap.put(paramMapEntry.getKey(), execute(executorService, countDownLatch, paramMapEntry.getValue()));
        }

        countDownLatch.await();
        System.out.println("paramMap result print");
        for (Map.Entry<Object, List<Object>> m : paramMap.entrySet()) {
            System.out.println(m.getKey() + ":" + m.getValue().size());
        }
        System.out.println("resultMap result print");
        for (Map.Entry<Object, List<Object>> m : resultMap.entrySet()) {
            System.out.println(m.getKey() + ":" + m.getValue().size());
        }

        System.out.println("\"执行完成\" = " + "执行完成");
        executorService.shutdown();
    }

    public static List<Object> execute(ExecutorService executorService, CountDownLatch countDownLatch, List<Object> dataList) {
        List<Object> list = new ArrayList<>();
        executorService.execute(new Runnable() {
            @Override
            public void run() {
                for (Object data : dataList) {
                    list.add(Thread.currentThread().getName() + ":" + data);
                }
                countDownLatch.countDown();
            }
        });
        return list;
    }

}
