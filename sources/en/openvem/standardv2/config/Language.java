package en.openvem.standardv2.config;

import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Properties;

/* loaded from: classes3.dex */
public class Language {
    public static String getProperties_3(String keyWord) throws IOException {
        int lastUnderscoreIndex = keyWord.lastIndexOf("_");
        String filePath = "";
        if (lastUnderscoreIndex != -1) {
            String langSuffix = keyWord.substring(lastUnderscoreIndex + 1);
            filePath = "/assets/language_new_" + langSuffix + ".properties";
        }
        try {
            Properties props = new Properties();
            InputStreamReader in = new InputStreamReader(Language.class.getResourceAsStream(filePath), "GBK");
            props.load(in);
            String value = props.getProperty(keyWord);
            return value;
        } catch (IOException e) {
            e.printStackTrace();
            return "";
        }
    }

    public static String getProperties_new(String keyWord) throws IOException {
        int lastUnderscoreIndex = keyWord.lastIndexOf("_");
        String filePath = "";
        if (lastUnderscoreIndex != -1) {
            String langSuffix = keyWord.substring(lastUnderscoreIndex + 1);
            filePath = "/assets/language_new_" + langSuffix + ".properties";
        }
        try {
            Properties props = new Properties();
            InputStreamReader in = new InputStreamReader(Language.class.getResourceAsStream(filePath), "GBK");
            props.load(in);
            String value = props.getProperty(keyWord);
            return value;
        } catch (IOException e) {
            e.printStackTrace();
            return "";
        }
    }
}
