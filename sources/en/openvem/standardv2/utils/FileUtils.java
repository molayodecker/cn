package en.openvem.standardv2.utils;

import android.util.Log;
import en.openvem.standardv2.module.CallBack.ProgressCallBack;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

/* loaded from: classes3.dex */
public class FileUtils {
    public static boolean fileCopy(String oldFilePath, String newFilePath) throws IOException {
        if (!fileExists(oldFilePath)) {
            return false;
        }
        File old_file = new File(oldFilePath);
        File new_file = new File(newFilePath);
        FileInputStream inputStream = new FileInputStream(old_file);
        int len = inputStream.available();
        long size = old_file.length();
        byte[] data = new byte[1024];
        FileOutputStream outputStream = new FileOutputStream(new File(newFilePath));
        while (inputStream.read(data) != -1) {
            outputStream.write(data);
            int length = (int) ((new_file.length() * 100) / size);
            Log.i("FileUtils", "len" + len + "tem:0");
            ProgressCallBack.progress(length, 0);
        }
        inputStream.close();
        outputStream.close();
        return true;
    }

    private static boolean fileExists(String filePath) {
        File file = new File(filePath);
        return file.exists();
    }
}
