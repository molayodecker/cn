package passport.tw.com.drpassporttest.util;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.io.Reader;
import java.io.StringWriter;
import java.io.Writer;

/* loaded from: classes3.dex */
public class IO {
    public static int bufferSize = 65536;

    public static void copy(InputStream in, OutputStream out) throws IOException {
        copy(in, out, -1L);
    }

    public static void copy(Reader in, Writer out) throws IOException {
        copy(in, out, -1L);
    }

    public static void copy(InputStream in, OutputStream out, long byteCount) throws IOException {
        byte[] buffer = new byte[bufferSize];
        if (byteCount >= 0) {
            while (byteCount > 0) {
                int max = bufferSize;
                if (byteCount < max) {
                    max = (int) byteCount;
                }
                int len = in.read(buffer, 0, max);
                if (len != -1) {
                    byteCount -= len;
                    out.write(buffer, 0, len);
                } else {
                    return;
                }
            }
            return;
        }
        while (true) {
            int len2 = in.read(buffer, 0, bufferSize);
            if (len2 >= 0) {
                out.write(buffer, 0, len2);
            } else {
                return;
            }
        }
    }

    public static void copy(Reader in, Writer out, long byteCount) throws IOException {
        int len;
        int len2;
        char[] buffer = new char[bufferSize];
        if (byteCount < 0) {
            if (out instanceof PrintWriter) {
                PrintWriter pout = (PrintWriter) out;
                while (!pout.checkError() && (len = in.read(buffer, 0, bufferSize)) != -1) {
                    out.write(buffer, 0, len);
                }
                return;
            }
            while (true) {
                int len3 = in.read(buffer, 0, bufferSize);
                if (len3 != -1) {
                    out.write(buffer, 0, len3);
                } else {
                    return;
                }
            }
        } else {
            while (byteCount > 0) {
                int len4 = bufferSize;
                if (byteCount < len4) {
                    len2 = in.read(buffer, 0, (int) byteCount);
                } else {
                    len2 = in.read(buffer, 0, len4);
                }
                if (len2 != -1) {
                    byteCount -= len2;
                    out.write(buffer, 0, len2);
                } else {
                    return;
                }
            }
        }
    }

    public static void copy(File from, File to) throws IOException {
        if (from.isDirectory()) {
            copyDir(from, to);
        } else {
            copyFile(from, to);
        }
    }

    public static void copyDir(File from, File to) throws IOException {
        if (to.exists()) {
            if (!to.isDirectory()) {
                throw new IllegalArgumentException(to.toString());
            }
        } else {
            to.mkdirs();
        }
        File[] files = from.listFiles();
        if (files != null) {
            for (File file : files) {
                String name = file.getName();
                if (!".".equals(name) && !"..".equals(name)) {
                    copy(file, new File(to, name));
                }
            }
        }
    }

    public static void copyFile(File from, File to) throws IOException {
        FileInputStream in = new FileInputStream(from);
        FileOutputStream out = new FileOutputStream(to);
        copy(in, out);
        in.close();
        out.close();
    }

    public static String toString(InputStream in) throws IOException {
        return toString(in, null);
    }

    public static String toString(InputStream in, String encoding) throws IOException {
        StringWriter writer = new StringWriter();
        InputStreamReader reader = encoding == null ? new InputStreamReader(in) : new InputStreamReader(in, encoding);
        copy(reader, writer);
        return writer.toString();
    }

    public static String toString(Reader in) throws IOException {
        StringWriter writer = new StringWriter();
        copy(in, writer);
        return writer.toString();
    }

    public static boolean delete(File file) {
        if (!file.exists()) {
            return false;
        }
        if (file.isDirectory()) {
            File[] files = file.listFiles();
            for (int i = 0; files != null && i < files.length; i++) {
                delete(files[i]);
            }
        }
        return file.delete();
    }

    public static void close(InputStream is) throws IOException {
        if (is != null) {
            try {
                is.close();
            } catch (IOException e) {
            }
        }
    }

    public static void close(Reader reader) throws IOException {
        if (reader != null) {
            try {
                reader.close();
            } catch (IOException e) {
            }
        }
    }

    public static void close(Writer writer) throws IOException {
        if (writer != null) {
            try {
                writer.close();
            } catch (IOException e) {
            }
        }
    }

    public static byte[] readBytes(InputStream in) throws IOException {
        ByteArrayOutputStream bout = new ByteArrayOutputStream();
        copy(in, bout);
        return bout.toByteArray();
    }

    public static void close(OutputStream os) throws IOException {
        if (os != null) {
            try {
                os.close();
            } catch (IOException e) {
            }
        }
    }
}
