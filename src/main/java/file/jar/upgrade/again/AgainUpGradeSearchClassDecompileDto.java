package file.jar.upgrade.again;

import file.jar.reliance.ConsoleDecompiler;
import org.jetbrains.java.decompiler.main.ClassWriter;
import org.jetbrains.java.decompiler.main.ClassesProcessor;
import org.jetbrains.java.decompiler.main.DecompilerContext;
import org.jetbrains.java.decompiler.main.collectors.BytecodeMappingTracer;
import org.jetbrains.java.decompiler.main.collectors.BytecodeSourceMapper;
import org.jetbrains.java.decompiler.main.collectors.ImportCollector;
import org.jetbrains.java.decompiler.main.extern.IBytecodeProvider;
import org.jetbrains.java.decompiler.main.extern.IFernflowerLogger;
import org.jetbrains.java.decompiler.main.rels.ClassWrapper;
import org.jetbrains.java.decompiler.main.rels.LambdaProcessor;
import org.jetbrains.java.decompiler.main.rels.NestedClassProcessor;
import org.jetbrains.java.decompiler.main.rels.NestedMemberAccess;
import org.jetbrains.java.decompiler.struct.StructClass;
import org.jetbrains.java.decompiler.util.TextBuffer;

import java.io.*;
import java.lang.reflect.Method;
import java.util.*;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

public class AgainUpGradeSearchClassDecompileDto {

    IFernflowerLogger logger;
    IBytecodeProvider provider;
    AgainUpGradeLazyLoaderExt loader;
    Map<String, Object> mapOptions;

    /**
     * 打印匹配内容的前后长度
     */
    public static int contentSize = 60;

    public AgainUpGradeSearchClassDecompileDto() {

        logger = new IFernflowerLogger() {
            @Override
            public void writeMessage(String s, Severity severity) {
                printInfo(s);
            }

            @Override
            public void writeMessage(String s, Severity severity, Throwable throwable) {
                printInfo(s);
            }

            public void printInfo(String s) {
                if (!s.startsWith("Unable to simplify switch on enum")) {
                    System.out.println("writeMessage:" + s);
                }
            }
        };

        provider = new IBytecodeProvider() {
            @Override
            public byte[] getBytecode(String s, String s1) throws IOException {
                return null;
            }

        };

        loader = new AgainUpGradeLazyLoaderExt(provider);
        String bytecodeFile = "C:\\amykingdee\\CosmicStudio\\Project\\cmhk-server\\cmhk\\mservice\\libnew";
        File outFile = new File(bytecodeFile + "\\wdt");
        // 初始化一些数据，否则会报错
        ConsoleDecompiler decompiler = new ConsoleDecompiler(outFile, mapOptions, logger);
    }


    public void searchClassDecompile(Map.Entry<String, ByteArrayOutputStream> classPathToByteArrayOutputStreamMapEntrySet, String search) {
        try {
            byte[] bytes = AgainUpGradeClassDecompileUtil.getByte(classPathToByteArrayOutputStreamMapEntrySet.getKey());

            // 用来排查错误的
            /*String classPath = upGradeClassInfoDto.getClassPath();
            System.out.println("classPath = " + classPath);
            if ("kd/fi/er/business/datacheck/validator/CommonAmountCheckCondition.class".equals(classPath) || classPath.endsWith("CommonAmountCheckCondition")){
                int i = 1;
            }*/

            StructClass structClass = new StructClass(bytes, true, loader);
            TextBuffer buffer = new TextBuffer(16384);
            writeClass(structClass, buffer);
            String content = buffer.toString();
            if (content.contains(search)) {
                int index = content.indexOf(search);
                System.out.println("classPath:" + classPathToByteArrayOutputStreamMapEntrySet.getKey().replaceAll("/",".").replace(".class",""));
                int begin = index - contentSize < 0 ? 0 : index - contentSize;
                int end = index + contentSize > content.length() ? content.length() : index + contentSize;
                System.out.println("content:" + content.subSequence(begin, end));
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }


    /**
     * 参考：org.jetbrains.java.decompiler.main.ClassesProcessor#writeClass(org.jetbrains.java.decompiler.struct.StructClass, org.jetbrains.java.decompiler.util.TextBuffer)
     *
     * @param cl
     * @param buffer
     * @throws IOException
     */
    public static void writeClass(StructClass cl, TextBuffer buffer) throws IOException {
        ClassesProcessor.ClassNode root = new ClassesProcessor.ClassNode(0, cl);
        ClassWrapper wrapper = root.getWrapper();
        if (root.type == 0) {
            DecompilerContext.getLogger().startReadingClass(cl.qualifiedName);

            try {
                ImportCollector importCollector = new ImportCollector(root);
                DecompilerContext.startClass(importCollector);
                (new LambdaProcessor()).processClass(root);
//                addClassnameToImport(root, importCollector);
//                initWrappers(root);

                Method initWrappers = ClassesProcessor.class.getDeclaredMethod("initWrappers", ClassesProcessor.ClassNode.class);
                initWrappers.setAccessible(true);
                initWrappers.invoke(root, root);

                Map<String, ClassesProcessor.ClassNode> mapRootClasses = DecompilerContext.getClassProcessor().getMapRootClasses();
                mapRootClasses.put(cl.qualifiedName, root);

                (new NestedClassProcessor()).processClass(root, root);
                (new NestedMemberAccess()).propagateMemberAccess(root);
                TextBuffer classBuffer = new TextBuffer(16384);
                (new ClassWriter()).classToJava(root, classBuffer, 0, (BytecodeMappingTracer) null);
                int index = cl.qualifiedName.lastIndexOf("/");
                if (index >= 0) {
                    String packageName = cl.qualifiedName.substring(0, index).replace('/', '.');
                    buffer.append("package ");
                    buffer.append(packageName);
                    buffer.append(";");
                    buffer.appendLineSeparator();
                    buffer.appendLineSeparator();
                }

                int import_lines_written = importCollector.writeImports(buffer);
                if (import_lines_written > 0) {
                    buffer.appendLineSeparator();
                }

                int offsetLines = buffer.countLines();
                buffer.append(classBuffer);
                if (DecompilerContext.getOption("bsm")) {
                    BytecodeSourceMapper mapper = DecompilerContext.getBytecodeSourceMapper();
                    mapper.addTotalOffset(offsetLines);
                    if (DecompilerContext.getOption("__dump_original_lines__")) {
                        buffer.dumpOriginalLineNumbers(mapper.getOriginalLinesMapping());
                    }

                    if (DecompilerContext.getOption("__unit_test_mode__")) {
                        buffer.appendLineSeparator();
                        mapper.dumpMapping(buffer, true);
                    }
                }
            } catch (Exception exception) {
                System.out.println("编译错误，类：" + cl.qualifiedName + " ；异常信息：" + exception.getMessage());
                exception.printStackTrace();
            } finally {
                DecompilerContext.getLogger().endReadingClass();
            }

        }
    }

    /**
     * 获取inputStream集合
     *
     * @param filePath         jar路径或class路径
     * @param specifyClassPath 指定class路径，没有的话传null
     * @param loadNumber       加载次数
     * @return key-》classPath或filePath，value-》输入流集合
     */
    public Map<String, List<InputStream>> getInputStreamList(String filePath, String specifyClassPath, int loadNumber) {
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
    public Map<String, InputStream> getInputStream(String filePath, String specifyClassPath) {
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
    public Map<String, Long> getInputStreamSize(String filePath) {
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

    public ByteArrayOutputStream cloneInputStream(InputStream inputStream){
        try {
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            byte[] buffer = new byte[1024];
            int len;
            while ( (len = inputStream.read(buffer)) > -1 ){
                byteArrayOutputStream.write(buffer,0,len);
            }
            byteArrayOutputStream.flush();
            return byteArrayOutputStream;
        }catch (Exception e){
            e.printStackTrace();
        }
        return null;
    }

}
