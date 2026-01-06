package file.jar;

import file.jar.upgrade.again.AgainUpGradeClassDecompileUtil;

import java.io.*;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

public class SearchClassDecompileNoDecompile {

    /**
     * 线程池
     */
    public static ExecutorService executorService = Executors.newFixedThreadPool(20);
    public static String classInfo = "SearchClassDecompileNoDecompile ";

    public static Map<String, String> start(String filePath, String search,boolean isPrint) {
        System.out.println(classInfo+"开始查询");
        Map<String, String> classPathToJarPath = jar(filePath, search, isPrint);
        System.out.println(classInfo+"结束查询");
        return classPathToJarPath;
    }

    /**
     * 查询jar包中的class文件
     *
     * @param filePath
     * @param search
     */
    public static Map<String, String> jar(String filePath, String search,boolean isPrint) {
        Map<String, String> classPathToJarPath = new HashMap<>();
        List<String> jarList = new ArrayList<>();
        File file = new File(filePath);
        AgainUpGradeClassDecompileUtil.getAllFile(file, jarList);
        System.out.println(classInfo+"jarList.size() = " + jarList.size());
        List<List<String>> lists = AgainUpGradeClassDecompileUtil.splitList(jarList, 200);
        // 闭锁
        CountDownLatch countDownLatch = new CountDownLatch(lists.size());
        for (List<String> fileList : lists) {
            executorService.execute(new Runnable() {
                @Override
                public void run() {
                    try {
                        for (String jarFilePath : fileList) {
                            JarFile jarFile = new JarFile(jarFilePath);
                            Enumeration<JarEntry> entries = jarFile.entries();
                            while (entries.hasMoreElements()) {
                                JarEntry entry = entries.nextElement();
                                if (entry.getName().endsWith(".class")) {
                                    InputStream inputStream = jarFile.getInputStream(entry);
                                    String content = readerInputStream(inputStream, search);
                                    if (content != null) {
                                        if (isPrint) {
                                            System.out.println("jar:" + jarFile.getName() + "  class:" + entry.getName());
                                            System.out.println("content:" + content);
                                        }
                                        classPathToJarPath.put(entry.getName(), jarFilePath);
                                    }
                                }
                            }
                        }
                        countDownLatch.countDown();
                    } catch (Exception exception) {
                        exception.printStackTrace();
                    }
                }
            });
        }

        // 等待线程执行完成
        try {
            countDownLatch.await();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        executorService.shutdown();
        return classPathToJarPath;
    }



    /**
     * 读取inputStream的内容
     *
     * @param inputStream 文件流
     * @param search      要读取的信息
     * @return
     */
    private static String readerInputStream(InputStream inputStream, String search) {
        BufferedReader reader = null;
        try {
            String[] searchSplit = search.split(";");
            reader = new BufferedReader(new InputStreamReader(inputStream));
            String line;
            while ((line = reader.readLine()) != null) {
                boolean flag = true;
                for (String str : searchSplit) {
                    if (flag) {
                        flag = line.contains(str);
                    } else {
                        break;
                    }
                }
                if (flag) {
                    // 用正则：把除了中文、英文、符号、数字的值替换成空格；把多个连续的空格替换成一个空格
                    return line.replaceAll("[^\\u4e00-\\u9fa5a-zA-Z\\p{Punct}\\d$]", " ").replaceAll("\\s+", " ");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (reader != null) {
                try {
                    reader.close();
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
        }
        return null;
    }

    /**
     * 读取文件
     */
    private static void readerFile() {
        String filePath = "C:\\amykingdee\\CosmicStudio\\Project\\other-function\\other-function\\out\\production\\classes\\com\\cj\\Test.class";
        try {
            FileReader fileReader = new FileReader(filePath);
            BufferedReader reader = new BufferedReader(fileReader);
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.contains("wdt")) {
                    System.out.println("line = " + line);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
