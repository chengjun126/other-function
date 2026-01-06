package file.jar.upgrade.again;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.util.*;

public class AgainUpGradeClassDecompileUtil {

    public static Map<String, ByteArrayOutputStream> classPathToByteArrayOutputStreamMap = new HashMap<>();

    public synchronized static void putClassPathToByteArrayOutputStreamMap(String jarPath, String classPath, InputStream inputStream) {
        classPathToByteArrayOutputStreamMap.put(classPath, cloneInputStream(inputStream));
    }

    public static Map<String, ByteArrayOutputStream> getClassPathToByteArrayOutputStreamMap() {
        return classPathToByteArrayOutputStreamMap;
    }

    public static void setClassPathToByteArrayOutputStreamMap() {
        classPathToByteArrayOutputStreamMap.clear();
    }

    public static void classPathToByteArrayOutputStreamMapRemoveIf(Map<String, String> classPathToJarPath) {
        classPathToByteArrayOutputStreamMap.entrySet().removeIf(s -> !classPathToJarPath.containsKey(s.getKey()));
    }

    public static byte[] getByte(String classPath) {
        ByteArrayOutputStream byteArrayOutputStream = classPathToByteArrayOutputStreamMap.get(classPath);
        if (byteArrayOutputStream == null) {
            byteArrayOutputStream = classPathToByteArrayOutputStreamMap.get(classPath + ".class");
        }
        return byteArrayOutputStream.toByteArray();
    }


    public static ByteArrayOutputStream cloneInputStream(InputStream inputStream) {
        try {
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            byte[] buffer = new byte[1024];
            int len;
            while ((len = inputStream.read(buffer)) > -1) {
                byteArrayOutputStream.write(buffer, 0, len);
            }
            byteArrayOutputStream.flush();
            return byteArrayOutputStream;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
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
    public static List<Map<String, ByteArrayOutputStream>> splitMap(Map<String, ByteArrayOutputStream> map, int batch) {
        List<Map<String, ByteArrayOutputStream>> resultList = new ArrayList<>();
        if (map.size() > batch) {

            Map<String, ByteArrayOutputStream> newMap = null;
            int i = 0;
            // 最后一批
            for (Map.Entry<String, ByteArrayOutputStream> mapEntrySet : map.entrySet()) {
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
