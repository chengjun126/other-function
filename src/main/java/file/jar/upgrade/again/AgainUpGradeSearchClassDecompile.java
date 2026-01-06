package file.jar.upgrade.again;

import file.jar.SearchClassDecompileNoDecompile;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

public class AgainUpGradeSearchClassDecompile {

    /**
     * 线程池
     */
    public static ExecutorService executorService = Executors.newFixedThreadPool(50);
    public static int jarBatch = 1000;
    public static int classSearchBatch = 1000;
    public static boolean isEnableSearchClassDecompileNoDecompile = true;

    public static void start(String filePath, String search) {
        jar(filePath, search);
    }


    /**
     * 查询jar包中的class文件
     *
     * @param filePath
     * @param search
     */
    public static void jar(String filePath, String search) {
        List<String> jarList = new ArrayList<>();
        File file = new File(filePath);
        AgainUpGradeClassDecompileUtil.getAllFile(file, jarList);
        System.out.println("jarList.size() = " + jarList.size());
        // 不用反翻译查询一次
        Map<String, String> classPathToJarPath = new HashMap<>();
        if (isEnableSearchClassDecompileNoDecompile) {
            classPathToJarPath = SearchClassDecompileNoDecompile.start(filePath, search, false);
            Collection<String> containsValues = classPathToJarPath.values();
            // 排查没有查询到的jar包
            jarList.removeIf(s -> !containsValues.contains(s));
        }
        List<List<String>> jarLists = AgainUpGradeClassDecompileUtil.splitList(jarList, jarBatch);
        int i = 1;
        for (List<String> list : jarLists) {
            String info = "第" + i + "批 ";
            // 闭锁
            List<List<String>> againJarLists = AgainUpGradeClassDecompileUtil.splitList(list, 100);
            CountDownLatch countDownLatch = new CountDownLatch(againJarLists.size());
            for (List<String> againJarList : againJarLists) {
                // 使用多线程进行数据加载
                executorService.execute(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            for (String filePath : againJarList) {
                                if (filePath.endsWith(".jar")) {
                                    JarFile jarFile = new JarFile(filePath);
                                    Enumeration<JarEntry> entries = jarFile.entries();
                                    while (entries.hasMoreElements()) {
                                        JarEntry entry = entries.nextElement();
                                        if (entry.getName().endsWith(".class")) {
                                            AgainUpGradeClassDecompileUtil.putClassPathToByteArrayOutputStreamMap(filePath, entry.getName(), jarFile.getInputStream(entry));
                                        }
                                    }
                                } else if (filePath.endsWith(".class")) {
                                    AgainUpGradeClassDecompileUtil.putClassPathToByteArrayOutputStreamMap(filePath, filePath, new FileInputStream(filePath));
                                }
                            }
                        } catch (Exception exception) {
                            exception.printStackTrace();
                        } finally {
                            countDownLatch.countDown();
                        }
                    }
                });
            }


            // 等待多线程数据加载完成
            try {
                System.out.println(info + "countDownLatch await");
                countDownLatch.await();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }

            // 排除没有查询到的class文件
            AgainUpGradeClassDecompileUtil.classPathToByteArrayOutputStreamMapRemoveIf(classPathToJarPath);

            System.out.println(info + "加载完成 开始进行反编译");
            Map<String, ByteArrayOutputStream> classPathToByteArrayOutputStreamMap = AgainUpGradeClassDecompileUtil.getClassPathToByteArrayOutputStreamMap();
            System.out.println(info + "总共类：" + classPathToByteArrayOutputStreamMap.size());
            List<Map<String, ByteArrayOutputStream>> classPathToByteArrayOutputStreamMaps = AgainUpGradeClassDecompileUtil.splitMap(classPathToByteArrayOutputStreamMap, classSearchBatch);
            CountDownLatch classCountDownLatch = new CountDownLatch(classPathToByteArrayOutputStreamMaps.size());
            try {
                for (Map<String, ByteArrayOutputStream> map : classPathToByteArrayOutputStreamMaps) {
                    executorService.execute(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                // 初始化一些东西
                                AgainUpGradeSearchClassDecompileDto againUpGradeSearchClassDecompileDto = new AgainUpGradeSearchClassDecompileDto();
                                for (Map.Entry<String, ByteArrayOutputStream> m : map.entrySet()) {
                                    againUpGradeSearchClassDecompileDto.searchClassDecompile(m, search);
                                }
                            } catch (Exception e) {
                                throw new RuntimeException(e);
                            } finally {
                                classCountDownLatch.countDown();
                            }

                        }
                    });
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            // 等待多线程数据加载完成
            try {
                System.out.println(info + "classCountDownLatch await");
                classCountDownLatch.await();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            System.out.println(info + "反编译完成");
            // 重新赋值
            AgainUpGradeClassDecompileUtil.setClassPathToByteArrayOutputStreamMap();
            i++;
        }

        System.out.println("所有类都翻译完成");
        // 关闭线程
        executorService.shutdown();
    }


}
