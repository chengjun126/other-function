//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package file.jar.reliance;

import org.jetbrains.java.decompiler.main.DecompilerContext;
import org.jetbrains.java.decompiler.main.Fernflower;
import org.jetbrains.java.decompiler.main.extern.IBytecodeProvider;
import org.jetbrains.java.decompiler.main.extern.IFernflowerLogger;
import org.jetbrains.java.decompiler.main.extern.IFernflowerLogger.Severity;
import org.jetbrains.java.decompiler.main.extern.IResultSaver;
import org.jetbrains.java.decompiler.util.InterpreterUtil;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.jar.JarOutputStream;
import java.util.jar.Manifest;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

public class ConsoleDecompiler implements IBytecodeProvider, IResultSaver {
    private final File root;
    private final Fernflower engine;
    private final Map<String, ZipOutputStream> mapArchiveStreams = new HashMap();
    private final Map<String, Set<String>> mapArchiveEntries = new HashMap();

    public static void main(String[] args) {
        Map<String, Object> mapOptions = new HashMap();
        List<File> sources = new ArrayList();
        List<File> libraries = new ArrayList();
        String bytecodeFile = "C:\\amykingdee\\CosmicStudio\\Project\\cmhk-server\\cmhk\\mservice\\libnew";
        File outFile = new File(bytecodeFile + "\\wdt");
        sources.add(new File(bytecodeFile+"\\FolderJarTest.class"));
//        libraries.add(new File(bytecodeFile + "\\gyyq-repc-ext-prd.jar"));
        libraries.add(new File(bytecodeFile + "\\wdt.jar"));

        IFernflowerLogger logger = new IFernflowerLogger() {
            @Override
            public void writeMessage(String s, Severity severity) {
                System.out.println("writeMessage:"+s);
            }

            @Override
            public void writeMessage(String s, Severity severity, Throwable throwable) {
                System.out.println("writeMessage:"+s);
                if (throwable != null) {
                }
            }
        };
        ConsoleDecompiler decompiler = new ConsoleDecompiler(outFile, mapOptions, logger);
//        decompiler.addLibrary(inFile);
        Iterator<File> sourceIterator = sources.iterator();
        while (sourceIterator.hasNext()) {
            decompiler.addSource(sourceIterator.next());
        }
        Iterator<File> librariesIterator = libraries.iterator();
        while (librariesIterator.hasNext()) {
            decompiler.addLibrary(librariesIterator.next());
        }

        decompiler.decompileContext();

        // 重点：org.jetbrains.java.decompiler.main.Fernflower#getClassContent
        // file.jar.ConsoleDecompiler.saveClassFile
        // org.jetbrains.java.decompiler.main.ClassesProcessor#writeClass
    }

    private static void addPath(List<? super File> list, String path) {
        File file = new File(path);
        if (file.exists()) {
            list.add(file);
        } else {
            System.out.println("warn: missing '" + path + "', ignored");
        }

    }

    public ConsoleDecompiler(File destination, Map<String, Object> options, IFernflowerLogger logger) {
        this.root = destination;
        this.engine = new Fernflower(this, this, options, logger);
    }

    public void addSource(File source) {
        this.engine.addSource(source);
    }

    public void addLibrary(File library) {
        this.engine.addLibrary(library);
    }

    public void decompileContext() {
        try {
            this.engine.decompileContext();
        } finally {
            this.engine.clearContext();
        }

    }

    public byte[] getBytecode(String externalPath, String internalPath) throws IOException {
        File file = new File(externalPath);
        if (internalPath == null) {
            return InterpreterUtil.getBytes(file);
        } else {
            ZipFile archive = new ZipFile(file);
            Throwable var5 = null;

            byte[] var7;
            try {
                ZipEntry entry = archive.getEntry(internalPath);
                if (entry == null) {
                    throw new IOException("Entry not found: " + internalPath);
                }

                var7 = InterpreterUtil.getBytes(archive, entry);
            } catch (Throwable var16) {
                var5 = var16;
                throw var16;
            } finally {
                if (archive != null) {
                    if (var5 != null) {
                        try {
                            archive.close();
                        } catch (Throwable var15) {
                            var5.addSuppressed(var15);
                        }
                    } else {
                        archive.close();
                    }
                }

            }

            return var7;
        }
    }

    private String getAbsolutePath(String path) {
        return (new File(this.root, path)).getAbsolutePath();
    }

    public void saveFolder(String path) {
        File dir = new File(this.getAbsolutePath(path));
        if (!dir.mkdirs() && !dir.isDirectory()) {
            throw new RuntimeException("Cannot create directory " + dir);
        }
    }

    public void copyFile(String source, String path, String entryName) {
        try {
            InterpreterUtil.copyFile(new File(source), new File(this.getAbsolutePath(path), entryName));
        } catch (IOException var5) {
            DecompilerContext.getLogger().writeMessage("Cannot copy " + source + " to " + entryName, var5);
        }

    }

    public void saveClassFile(String path, String qualifiedName, String entryName, String content, int[] mapping) {
        File file = new File(this.getAbsolutePath(path), entryName);

        try {
            Writer out = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8);
            Throwable var8 = null;

            try {
                out.write(content);
            } catch (Throwable var18) {
                var8 = var18;
                throw var18;
            } finally {
                if (out != null) {
                    if (var8 != null) {
                        try {
                            out.close();
                        } catch (Throwable var17) {
                            var8.addSuppressed(var17);
                        }
                    } else {
                        out.close();
                    }
                }

            }
        } catch (IOException var20) {
            DecompilerContext.getLogger().writeMessage("Cannot write class file " + file, var20);
        }

    }



    public void createArchive(String path, String archiveName, Manifest manifest) {
        File file = new File(this.getAbsolutePath(path), archiveName);

        try {
            if (!file.createNewFile() && !file.isFile()) {
                throw new IOException("Cannot create file " + file);
            }

            FileOutputStream fileStream = new FileOutputStream(file);
            ZipOutputStream zipStream = manifest != null ? new JarOutputStream(fileStream, manifest) : new ZipOutputStream(fileStream);
            this.mapArchiveStreams.put(file.getPath(), zipStream);
        } catch (IOException var7) {
            DecompilerContext.getLogger().writeMessage("Cannot create archive " + file, var7);
        }

    }

    public void saveDirEntry(String path, String archiveName, String entryName) {
        this.saveClassEntry(path, archiveName, (String) null, entryName, (String) null);
    }

    public void copyEntry(String source, String path, String archiveName, String entryName) {
        String file = (new File(this.getAbsolutePath(path), archiveName)).getPath();
        if (this.checkEntry(entryName, file)) {
            try {
                ZipFile srcArchive = new ZipFile(new File(source));
                Throwable var40 = null;

                try {
                    ZipEntry entry = srcArchive.getEntry(entryName);
                    if (entry != null) {
                        InputStream in = srcArchive.getInputStream(entry);
                        Throwable var10 = null;

                        try {
                            ZipOutputStream out = (ZipOutputStream) this.mapArchiveStreams.get(file);
                            out.putNextEntry(new ZipEntry(entryName));
                            InterpreterUtil.copyStream(in, out);
                        } catch (Throwable var35) {
                            var10 = var35;
                            throw var35;
                        } finally {
                            if (in != null) {
                                if (var10 != null) {
                                    try {
                                        in.close();
                                    } catch (Throwable var34) {
                                        var10.addSuppressed(var34);
                                    }
                                } else {
                                    in.close();
                                }
                            }

                        }
                    }
                } catch (Throwable var37) {
                    var40 = var37;
                    throw var37;
                } finally {
                    if (srcArchive != null) {
                        if (var40 != null) {
                            try {
                                srcArchive.close();
                            } catch (Throwable var33) {
                                var40.addSuppressed(var33);
                            }
                        } else {
                            srcArchive.close();
                        }
                    }

                }
            } catch (IOException var39) {
                String message = "Cannot copy entry " + entryName + " from " + source + " to " + file;
                DecompilerContext.getLogger().writeMessage(message, var39);
            }

        }
    }

    public synchronized void saveClassEntry(String path, String archiveName, String qualifiedName, String entryName, String content) {
        String file = (new File(this.getAbsolutePath(path), archiveName)).getPath();
        if (this.checkEntry(entryName, file)) {
            try {
                ZipOutputStream out = (ZipOutputStream) this.mapArchiveStreams.get(file);
                out.putNextEntry(new ZipEntry(entryName));
                if (content != null) {
                    out.write(content.getBytes(StandardCharsets.UTF_8));
                }
            } catch (IOException var9) {
                String message = "Cannot write entry " + entryName + " to " + file;
                DecompilerContext.getLogger().writeMessage(message, var9);
            }

        }
    }

    private boolean checkEntry(String entryName, String file) {
        Set<String> set = (Set) this.mapArchiveEntries.computeIfAbsent(file, (k) -> {
            return new HashSet();
        });
        boolean added = set.add(entryName);
        if (!added) {
            String message = "Zip entry " + entryName + " already exists in " + file;
            DecompilerContext.getLogger().writeMessage(message, Severity.WARN);
        }

        return added;
    }

    public void closeArchive(String path, String archiveName) {
        String file = (new File(this.getAbsolutePath(path), archiveName)).getPath();

        try {
            this.mapArchiveEntries.remove(file);
            ((ZipOutputStream) this.mapArchiveStreams.remove(file)).close();
        } catch (IOException var5) {
            DecompilerContext.getLogger().writeMessage("Cannot close " + file, Severity.WARN);
        }

    }
}
