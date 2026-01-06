package debug;

import file.jar.SearchClassDecompileNoDecompile;
import file.jar.upgrade.UpGradeSearchClassDecompile;
import file.jar.upgrade.again.AgainUpGradeSearchClassDecompile;

import java.text.SimpleDateFormat;
import java.util.Date;

public class Debug {

    public static SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    public static void main(String[] args) {
        Date begin = new Date();
        System.out.println("开始:" + simpleDateFormat.format(begin));

//        executeUpGradeSearchClass();
        executeAgainUpGradeSearchClass();
//        executeSearchClassDecompileNoDecompile();

        Date end = new Date();
        System.out.println("结束:" + simpleDateFormat.format(end));
        System.out.println("耗时(秒):" + (end.getTime() - begin.getTime()) / 1000);
    }


    private static void executeUpGradeSearchClass() {
        String filePath;
        String search;
        filePath = "C:\\amykingdee\\CosmicStudio\\Project\\cmhk-server\\cmhk\\mservice\\libnew\\fi-er-business-1.0.jar";


        search = "原币金额、汇率、本位币金额不满足换算关系"; // CommonAmountCheckCondition
        UpGradeSearchClassDecompile.start(filePath, search);
        UpGradeSearchClassDecompile.executorService.shutdown();
    }

    private static void executeAgainUpGradeSearchClass() {
        String filePath;
        String search;
        filePath = "C:\\amykingdee\\CosmicStudio\\Project\\cmhk-server\\cmhk\\mservice\\libnew";
        filePath = "C:\\amykingdee\\CosmicStudio\\Project\\cmhk-server-new\\lib";

        search = "cwg";
        AgainUpGradeSearchClassDecompile.start(filePath, search);
    }

    private static void executeSearchClassDecompileNoDecompile() {
        String filePath;
        String search;
//        filePath = "C:\\amykingdee\\CosmicStudio\\Project\\cmhk-server\\cmhk\\mservice\\libnew";
        filePath = "C:\\amykingdee\\CosmicStudio\\Project\\cmhk-server\\cmhk\\mservice\\libnew";


        search = "FormSetting"; // CommonAmountCheckCondition
        SearchClassDecompileNoDecompile.start(filePath, search,true);
    }


}
