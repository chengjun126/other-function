package test;

import java.io.File;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 删除其它版本的jar包（例：bos-monitor-5.0.jar和bos-monitor-1.0.jar，需要把1.0的删除）
 *
 * @Author: chengjun
 * @Date: 2024/4/3
 */
public class DeleteOtherVersionJar {

    public static void main(String[] args) {
//        deleteDuplicateFiles("C:/amykingdee/cosmic/bos-dev-tool/debug-service/gyy-server/cosmic/bos");
        deleteDuplicateFiles("C:\\amykingdee\\CosmicStudio\\Project\\cmhk-server\\cmhk\\mservice-dev-lib\\lib\\bos");
    }

    public static void deleteDuplicateFiles(String folder) {
        int count = 0;
        File file = new File(folder);
        List<String> nameList = new ArrayList<>();
        List<String> removeNameList = new ArrayList<>();
        // 获取所有的文件
        judgeFile(nameList, file.listFiles());
        // 判断重复的文件
        for (String fileName : nameList) {
            BigDecimal version = getFileVersion(fileName);
            String preFileName = getFileNameAndRemoveVersion(fileName);
            for (String loopFileName : nameList) {
                String loopPreFileName = getFileNameAndRemoveVersion(loopFileName);
                if (preFileName.equals(loopPreFileName)) {
                    BigDecimal loopVersion = getFileVersion(loopFileName);
                    if (version.compareTo(loopVersion) < 0) {
                        removeNameList.add(fileName);
                    }
                }
            }
        }
        // 删除重复的文件
        if (file.isDirectory()) {
            File[] files = file.listFiles();
            for (File file1 : files) {
                String name = file1.getName();
                if (!file1.isDirectory() && removeNameList.contains(name)) {
                    boolean delete = file1.delete();
                    if (delete) {
                        count++;
                    }
                }
            }
        }
        System.out.println("folder = " + folder + " ;count = " + count);
        System.out.println("nameList = " + nameList);
        System.out.println("removeNameList = " + removeNameList);
    }

    public static BigDecimal getFileVersion(String fileName){
        try {
            String[] split = fileName.split("-");
            String version = split[split.length - 1].replace(".jar","").replace(".RELEASE","").replace(".","");
            if (!version.matches("-?\\d+(\\.\\d+)?")) {
                version = "0";
            }
            return new BigDecimal(version);
        }catch (Exception exception){
            exception.printStackTrace();
        }
        return BigDecimal.ZERO;
    }

    /**
     * 获取文件名称并且去掉版本（例：bos-monitor-5.0.jar -》 bos-monitor）
     * @param fileName
     * @return
     */
    public static String getFileNameAndRemoveVersion(String fileName){
        String[] split = fileName.split("-");
        return String.join("-",Arrays.asList(Arrays.copyOf(split,split.length - 1)));
    }

    private static void judgeFile(List<String> nameList, File[] files) {
        for (File file : files) {
            if (!file.isDirectory()) {
                String name = file.getName();
                if (name.endsWith(".jar")) {
                    nameList.add(name);
                }
            } else {
                judgeFile(nameList, file.listFiles());
            }
        }
    }
}
