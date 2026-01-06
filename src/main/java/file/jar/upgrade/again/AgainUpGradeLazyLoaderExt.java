package file.jar.upgrade.again;

import org.jetbrains.java.decompiler.main.extern.IBytecodeProvider;
import org.jetbrains.java.decompiler.struct.lazy.LazyLoader;
import org.jetbrains.java.decompiler.util.DataInputFullStream;

import java.io.IOException;

public class AgainUpGradeLazyLoaderExt extends LazyLoader {

    public AgainUpGradeLazyLoaderExt(IBytecodeProvider provider) {
        super(provider);
    }

    @Override
    public DataInputFullStream getClassStream(String qualifiedClassName) throws IOException {
        return new DataInputFullStream(AgainUpGradeClassDecompileUtil.getByte(qualifiedClassName));
    }

    @Override
    public DataInputFullStream getClassStream(String externalPath, String internalPath) throws IOException {
        return new DataInputFullStream(AgainUpGradeClassDecompileUtil.getByte(externalPath));
    }
}
