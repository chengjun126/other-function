package file.jar.upgrade;

import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class UpGradeSearchClassDecompile {

    /**
     * 线程池
     */
    public static ExecutorService executorService = Executors.newFixedThreadPool(20);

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
        UpGradeClassDecompileUtil.getAllFile(file, jarList);
        System.out.println("jarList.size() = " + jarList.size());
        List<List<String>> jarLists = UpGradeClassDecompileUtil.splitList(jarList, 20);

        // 所有的类
        List<String> allClassList = new ArrayList<>();
        for (String jarFile : jarList) {
            Map<String, Long> inputStreamSizeMap = UpGradeClassDecompileUtil.getInputStreamSize(jarFile);
            allClassList.addAll(inputStreamSizeMap.keySet());
        }
        System.out.println("allClassList.size() = " + allClassList.size());

        // 加载classPath信息
        int loadNumber = UpGradeClassDecompileUtil.loadNumber;


        for (List<String> list : jarLists) {
            // 闭锁
            CountDownLatch countDownLatch = new CountDownLatch(list.size());


            for (String jarFilePath : list) {

                // 使用多线程进行数据加载
                executorService.execute(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            UpGradeDto upGradeDto = new UpGradeDto(jarFilePath);
                            UpGradeClassDecompileUtil.addUpGradeDtoList(upGradeDto);
                            UpGradeSearchClassDecompileDto upGradeSearchClassDecompileDto = new UpGradeSearchClassDecompileDto();
                            Map<String, Long> classPathToInputStreamSize = upGradeSearchClassDecompileDto.getInputStreamSize(jarFilePath);
                            Map<String, List<InputStream>> classPathToInputStreamListMap = upGradeSearchClassDecompileDto.getInputStreamList(jarFilePath, null, loadNumber);
                            for (Map.Entry<String, Long> classPathToInputStreamSizeEntrySet : classPathToInputStreamSize.entrySet()) {
                                String key = classPathToInputStreamSizeEntrySet.getKey();
                                Long value = classPathToInputStreamSizeEntrySet.getValue();
                                UpGradeClassInfoDto upGradeClassInfoDto = new UpGradeClassInfoDto(jarFilePath, key, classPathToInputStreamListMap.get(key), value);
                                upGradeClassInfoDto.setByteArrayOutputStream(upGradeSearchClassDecompileDto.cloneInputStream(upGradeClassInfoDto.getInputStreamList().get(0)));
                                upGradeDto.putUpGradeDto(key, upGradeClassInfoDto);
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
                System.out.println("countDownLatch await");
                countDownLatch.await();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }

            System.out.println("加载完成 开始进行反编译");
            try {
                List<UpGradeDto> upGradeDtoList = UpGradeClassDecompileUtil.getUpGradeDtoList();
                for (UpGradeDto upGradeDto : upGradeDtoList) {
                    if (upGradeDto == null) {
                        break;
                    }
                    /*String jarPath = upGradeDto.getJarPath();
                    System.out.println("正在进行反编译的 jarPath = " + jarPath);
                    if (jarPath.endsWith("fi-er-business-1.0.jar")) {
                        int i =2;
                    }*/
                    Map<String, UpGradeClassInfoDto> classPathToClassInfoMap = upGradeDto.getClassPathToClassInfoMap();
                    ExecutorService classExecutorService = Executors.newFixedThreadPool(5);
                    List<Map<String, UpGradeClassInfoDto>> maps = UpGradeClassDecompileUtil.splitMap(classPathToClassInfoMap, 200);
                    CountDownLatch classCountDownLatch = new CountDownLatch(maps.size());
                    for (Map<String, UpGradeClassInfoDto> map : maps) {
                        classExecutorService.execute(new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    UpGradeSearchClassDecompileDto upGradeSearchClassDecompileDto = new UpGradeSearchClassDecompileDto();
                                    for (Map.Entry<String, UpGradeClassInfoDto> classPathToClassInfoMapEntrySet : map.entrySet()) {
                                        upGradeSearchClassDecompileDto.searchClassDecompile(classPathToClassInfoMapEntrySet, search);
                                    }
                                } catch (Exception e) {
                                    throw new RuntimeException(e);
                                } finally {
                                    classCountDownLatch.countDown();
                                }


                            }
                        });

                    }
                    classCountDownLatch.await();
                    classExecutorService.shutdown();
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            System.out.println("反编译完成");
            System.out.println("UpGradeClassDecompileUtil.upGradeDtoList.size() = " + UpGradeClassDecompileUtil.upGradeDtoList.size());
            UpGradeClassDecompileUtil.setUpGradeDtoList(new ArrayList<>());
        }
        // 关闭线程
        executorService.shutdown();
    }


}
