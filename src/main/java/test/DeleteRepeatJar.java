package test;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * 删除重复的jar包
 * @Author: chengjun
 * @Date: 2024/4/3
 */
public class DeleteRepeatJar {

    public static void main(String[] args) {
//        deleteDuplicateFiles("C:/Users/Acer/Desktop/amyProject/工业园/test");
        deleteDuplicateFiles("C:/amykingdee/cosmic/bos-dev-tool/debug-service/gyy-server/cosmic/bos");
        deleteDuplicateFiles("C:/amykingdee/cosmic/bos-dev-tool/debug-service/gyy-server/cosmic/trd");
    }

    public static void deleteDuplicateFiles(String folder) {
        int count = 0;
        File file = new File(folder);
        List<String> nameList = new ArrayList<>();
        List<String> removeNameList = new ArrayList<>();
        // 获取重复的文件
        judgeFile(nameList, removeNameList, file.listFiles());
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

    private static void judgeFile(List<String> nameList, List<String> removeNameList, File[] files) {
        for (File file : files) {
            if (!file.isDirectory()) {
                String name = file.getName();
                if (nameList.contains(name)) {
                    removeNameList.add(name);
                } else {
                    nameList.add(name);
                }
            } else {
                judgeFile(nameList, removeNameList, file.listFiles());
            }
        }
    }
}
