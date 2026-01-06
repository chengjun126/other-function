package file.jar.upgrade;

import org.jetbrains.java.decompiler.main.extern.IBytecodeProvider;
import org.jetbrains.java.decompiler.struct.lazy.LazyLoader;
import org.jetbrains.java.decompiler.util.DataInputFullStream;

import java.io.IOException;

public class UpGradeLazyLoaderExt extends LazyLoader {

    public UpGradeLazyLoaderExt(IBytecodeProvider provider) {
        super(provider);
    }

    @Override
    public DataInputFullStream getClassStream(String qualifiedClassName) throws IOException {
//        return super.getClassStream(qualifiedClassName);
        UpGradeClassInfoDto upGradeClassInfoDto = UpGradeClassDecompileUtil.getUpGradeClassInfoDto(qualifiedClassName);
        return new DataInputFullStream(upGradeClassInfoDto.getClassByte());
    }

    @Override
    public DataInputFullStream getClassStream(String externalPath, String internalPath) throws IOException {
//        return super.getClassStream(externalPath, internalPath);
        UpGradeClassInfoDto upGradeClassInfoDto = UpGradeClassDecompileUtil.getUpGradeClassInfoDto(externalPath);
        return new DataInputFullStream(upGradeClassInfoDto.getClassByte());
    }
}
