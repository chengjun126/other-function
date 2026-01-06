package file.jar.upgrade;

import java.util.HashMap;
import java.util.Map;

public class UpGradeDto {

    String jarPath;

    Map<String, UpGradeClassInfoDto> classPathToClassInfoMap = new HashMap<>();


    public String getJarPath() {
        return jarPath;
    }

    public void setJarPath(String jarPath) {
        this.jarPath = jarPath;
    }

    public Map<String, UpGradeClassInfoDto> getClassPathToClassInfoMap() {
        return classPathToClassInfoMap;
    }

    public void setClassPathToClassInfoMap(Map<String, UpGradeClassInfoDto> classPathToClassInfoMap) {
        this.classPathToClassInfoMap = classPathToClassInfoMap;
    }

    public UpGradeDto(String jarPath) {
        this.jarPath = jarPath;
    }

    public void  putUpGradeDto(String classPath, UpGradeClassInfoDto upGradeClassInfo) {
        classPathToClassInfoMap.put(classPath,upGradeClassInfo);
    }

    public UpGradeClassInfoDto getUpGradeClassInfoDto(String path) {
        UpGradeClassInfoDto upGradeClassInfoDto = classPathToClassInfoMap.get(path);
        if (upGradeClassInfoDto == null) {
            upGradeClassInfoDto = classPathToClassInfoMap.get(path + ".class");
        }
        return upGradeClassInfoDto;
    }
}
