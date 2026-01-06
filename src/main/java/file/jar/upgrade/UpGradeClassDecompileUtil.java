package file.jar.upgrade;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.*;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

public class UpGradeClassDecompileUtil {

    public static final int loadNumber = 1;

    public static Map<String, String> jarPathToClassPathMap = new HashMap<>();
    public static Map<String, String> classPathToJarPathMap = new HashMap<>();
    public static List<UpGradeDto> upGradeDtoList = new ArrayList<>();

    public synchronized static List<UpGradeDto> getUpGradeDtoList(){
        return upGradeDtoList;
    }

    public synchronized static void setUpGradeDtoList(List<UpGradeDto> list){
        upGradeDtoList = list;
    }

    public synchronized static void addUpGradeDtoList(UpGradeDto upGradeDto){
        upGradeDtoList.add(upGradeDto);
    }

    public static UpGradeClassInfoDto getUpGradeClassInfoDto(String path) {
        for (UpGradeDto upGradeDto : upGradeDtoList) {
            if (upGradeDto.getUpGradeClassInfoDto(path) != null) {
                return upGradeDto.getUpGradeClassInfoDto(path);
            }
        }
        return null;
    }

    public static void putClassPathToJarPathMap(String jarPath, String classPath) {
        classPathToJarPathMap.put(classPath, jarPath);
    }

    /**
     * 获取inputStream集合
     *
     * @param filePath         jar路径或class路径
     * @param specifyClassPath 指定class路径，没有的话传null
     * @param loadNumber       加载次数
     * @return key-》classPath或filePath，value-》输入流集合
     */
    public static Map<String, List<InputStream>> getInputStreamList(String filePath, String specifyClassPath, int loadNumber) {
        Map<String, List<InputStream>> resultMap = new HashMap<>();
        for (int i = 0; i < loadNumber; i++) {
            Map<String, InputStream> classPathOrFilePathToInputStream = getInputStream(filePath, specifyClassPath);
            for (Map.Entry<String, InputStream> classPathOrFilePathToInputStreamEntrySet : classPathOrFilePathToInputStream.entrySet()) {
                String key = classPathOrFilePathToInputStreamEntrySet.getKey();
                InputStream value = classPathOrFilePathToInputStreamEntrySet.getValue();
                List<InputStream> inputStreamList = resultMap.getOrDefault(key, new ArrayList<>());
                if (inputStreamList.isEmpty()) {
                    resultMap.put(key, inputStreamList);
                }
                inputStreamList.add(value);
            }
        }
        return resultMap;
    }

    /**
     * 获取inputStream，指定classPath
     *
     * @param filePath         jar路径或class路径
     * @param specifyClassPath 指定class路径，没有的话传null
     * @return key-》classPath或filePath，value-》输入流
     */
    public static Map<String, InputStream> getInputStream(String filePath, String specifyClassPath) {
        Map<String, InputStream> resultMap = new HashMap<>();
        try {
            if (filePath.endsWith(".jar")) {
                JarFile jarFile = new JarFile(filePath);
                Enumeration<JarEntry> entries = jarFile.entries();
                while (entries.hasMoreElements()) {
                    JarEntry entry = entries.nextElement();
                    if (entry.getName().endsWith(".class") && (specifyClassPath == null || (specifyClassPath != null && specifyClassPath.equals(entry.getName())))) {
                        InputStream inputStream = jarFile.getInputStream(entry);
                        resultMap.put(entry.getName(), inputStream);
                    }
                }
            } else if (filePath.endsWith(".class")) {
                File jarFile = new File(filePath);
                resultMap.put(filePath, new FileInputStream(jarFile));
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return resultMap;
    }


    /**
     * 获取InputStream的大小
     *
     * @param filePath 文件路径
     * @return classPath或filePath，value-》输入流大小
     */
    public static Map<String, Long> getInputStreamSize(String filePath) {
        Map<String, Long> resultMap = new HashMap<>();
        try {
            if (filePath.endsWith(".jar")) {
                JarFile jarFile = new JarFile(filePath);
                Enumeration<JarEntry> entries = jarFile.entries();
                while (entries.hasMoreElements()) {
                    JarEntry entry = entries.nextElement();
                    if (entry.getName().endsWith(".class")) {
                        resultMap.put(entry.getName(), entry.getSize());
                    }
                }
            } else if (filePath.endsWith(".class")) {
                File file = new File(filePath);
                resultMap.put(filePath, file.length());
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return resultMap;
    }

    /**
     * 获取所有的jar包绝对路径
     *
     * @param file    文件
     * @param jarList jar包绝对路径集合
     */
    public static void getAllFile(File file, List<String> jarList) {
        if (file.isDirectory()) {
            File[] files = file.listFiles();
            for (File subFile : files) {
                getAllFile(subFile, jarList);
            }
        } else if (file.getName().endsWith(".jar")) {
            jarList.add(file.getAbsolutePath());
        } else if (file.getName().endsWith(".class")) {
            jarList.add(file.getAbsolutePath());
        }
    }

    /**
     * 把数据进行分批
     *
     * @param map   集合
     * @param batch 每批多大
     * @return 集合
     */
    public static List<Map<String, UpGradeClassInfoDto>> splitMap(Map<String, UpGradeClassInfoDto> map, int batch) {
        List<Map<String, UpGradeClassInfoDto>> resultList = new ArrayList<>();
        if (map.size() > batch) {

            Map<String, UpGradeClassInfoDto> newMap = null;
            // 最后一批
            int i = 0;
            for (Map.Entry<String, UpGradeClassInfoDto> mapEntrySet : map.entrySet()) {
                if (i == batch || newMap == null) {
                    newMap = new HashMap<>();
                    resultList.add(newMap);
                    i = 0;
                }
                newMap.put(mapEntrySet.getKey(), mapEntrySet.getValue());
                i++;
            }
        } else {
            resultList.add(map);
        }

        return resultList;
    }

    /**
     * 把数据进行分批
     *
     * @param map   集合
     * @param batch 每批多大
     * @param <T>   泛型
     * @return 集合
     */
    public static <T> List<Map<T, T>> splitMapTest(Map<T, T> map, int batch) {
        List<Map<T, T>> resultList = new ArrayList<>();
        if (map.size() > batch) {

            Map<T, T> newMap = new HashMap<>();
            // 最后一批
            for (Map.Entry<T, T> mapEntrySet : map.entrySet()) {
                if (newMap.size() >= batch) {
                    newMap = new HashMap<>();
                    resultList.add(newMap);
                }
                newMap.put(mapEntrySet.getKey(), mapEntrySet.getValue());
            }
        } else {
            resultList.add(map);
        }

        return resultList;
    }

    /**
     * 把数据进行分批
     *
     * @param list  集合
     * @param batch 每批多大
     * @param <T>   泛型
     * @return 集合
     */
    public static <T> List<List<T>> splitList(List<T> list, int batch) {
        List<List<T>> resultList = new ArrayList<>();
        if (list.size() > batch) {
            int loop = list.size() / batch + (list.size() % batch > 0 ? 1 : 0);
            for (int i = 0; i < loop; i++) {
                if (i == (loop - 1)) {
                    // 最后一批
                    resultList.add(list.subList(i * batch, list.size()));
                } else {
                    resultList.add(list.subList(i * batch, (i + 1) * batch));
                }
            }
        } else {
            resultList.add(list);
        }

        return resultList;
    }

}
