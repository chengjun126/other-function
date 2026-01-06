package file.jar.upgrade;

import org.jetbrains.java.decompiler.util.InterpreterUtil;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;

public class UpGradeClassInfoDto {

    /**
     * jar包的路径
     */
    private String jarPath;
    /**
     * class的路径
     */
    private String classPath;
    /**
     * class的输入流集合
     */
    private List<InputStream> inputStreamList;
    /**
     * class文件的大小
     */
    private Long size;
    /**
     * 当前InputStream使用到第几个了
     */
    private int record = 1;

    private ByteArrayOutputStream byteArrayOutputStream;

    public UpGradeClassInfoDto(String jarPath, String classPath, List<InputStream> inputStreamList, Long size) {
        this.jarPath = jarPath;
        this.classPath = classPath;
        this.inputStreamList = inputStreamList;
        this.size = size;
    }

    public byte[] getClassByte() {
        /*if (record > inputStreamList.size()) {
            // 说明inputStream被用完了，需要从新加载
            Map<String, List<InputStream>> classPathToInputStreamListMap = UpGradeClassDecompileUtil.getInputStreamList(jarPath, classPath, 10);
            List<InputStream> currInputStreamList = classPathToInputStreamListMap.get(classPath);
            if (currInputStreamList == null || currInputStreamList.isEmpty()) {
                throw new RuntimeException("重新加载class文件的输入流失败");
            } else {
                inputStreamList.addAll(currInputStreamList);
            }
        }
        InputStream inputStream = inputStreamList.get(record - 1);
        record++;*/
        try {
//            return getBytes(inputStream);
            return getBytes(new ByteArrayInputStream(byteArrayOutputStream.toByteArray()));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }


    public byte[] getBytes(InputStream inputStream) throws IOException {
        Throwable var2 = null;

        byte[] var3;
        try {
            var3 = InterpreterUtil.readBytes(inputStream, Math.toIntExact(size));
        } catch (Throwable var12) {
            var2 = var12;
            throw var12;
        } finally {
            if (inputStream != null) {
                if (var2 != null) {
                    try {
                        inputStream.close();
                    } catch (Throwable var11) {
                        var2.addSuppressed(var11);
                    }
                } else {
                    inputStream.close();
                }
            }

        }

        return var3;
    }

    public String getJarPath() {
        return jarPath;
    }

    public String getClassPath() {
        return classPath;
    }

    public List<InputStream> getInputStreamList() {
        return inputStreamList;
    }

    public Long getSize() {
        return size;
    }

    public int getRecord() {
        return record;
    }


    public ByteArrayOutputStream getByteArrayOutputStream() {
        return byteArrayOutputStream;
    }

    public void setByteArrayOutputStream(ByteArrayOutputStream byteArrayOutputStream) {
        this.byteArrayOutputStream = byteArrayOutputStream;
    }
}
