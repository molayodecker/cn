package com.jude.utils;

import android.content.Context;
import android.graphics.Bitmap;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Reader;
import java.io.Writer;
import java.util.HashMap;

/* loaded from: classes2.dex */
public class JFileManager {
    private static JFileManager instance;
    private HashMap<Enum, Folder> fileHashMap;

    public static JFileManager getInstance() {
        if (instance == null) {
            instance = new JFileManager();
        }
        return instance;
    }

    public void init(Context ctx, Enum[] enums) {
        File root = ctx.getFilesDir();
        this.fileHashMap = new HashMap<>();
        for (Enum dir : enums) {
            File dirFile = new File(root, dir.name());
            if (!dirFile.exists()) {
                dirFile.mkdir();
            }
            this.fileHashMap.put(dir, new Folder(dirFile));
        }
    }

    public Folder getFolder(Enum enumObj) {
        return this.fileHashMap.get(enumObj);
    }

    public void clearAllData() {
        for (Folder folder : this.fileHashMap.values()) {
            folder.clear();
        }
    }

    public class Folder {
        private File local;

        private Folder(File local) {
            this.local = local;
        }

        public void clear() {
            fileDelete(this.local);
            this.local.mkdir();
        }

        public File getChildFile(String name) {
            return new File(this.local, name);
        }

        public Folder getChildFolder(String name) {
            return JFileManager.this.new Folder(new File(this.local, name));
        }

        public void deleteChild(String name) {
            new File(this.local, name).delete();
        }

        public File getFile() {
            return this.local;
        }

        public File[] listChildFile() {
            return this.local.listFiles();
        }

        public String readStringFromFile(String name) throws IOException {
            File src = new File(this.local, name);
            Reader reader = null;
            try {
                reader = new FileReader(src);
                char[] flush = new char[10];
                StringBuilder sb = new StringBuilder();
                Character.isLetter('a');
                while (true) {
                    int len = reader.read(flush);
                    if (-1 == len) {
                        break;
                    }
                    sb.append(flush, 0, len);
                }
                String string = sb.toString();
                try {
                    reader.close();
                } catch (IOException e) {
                }
                return string;
            } catch (FileNotFoundException e2) {
                if (reader != null) {
                    try {
                        reader.close();
                    } catch (IOException e3) {
                    }
                }
                return null;
            } catch (IOException e4) {
                if (reader != null) {
                    try {
                        reader.close();
                    } catch (IOException e5) {
                    }
                }
                return null;
            } catch (Throwable th) {
                if (reader != null) {
                    try {
                        reader.close();
                    } catch (IOException e6) {
                    }
                }
                throw th;
            }
        }

        /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:7:0x001a -> B:24:0x002a). Please report as a decompilation issue!!! */
        public void writeStringToFile(String text, String name) throws IOException {
            File dest = new File(this.local, name);
            Writer wr = null;
            try {
                try {
                    try {
                        wr = new FileWriter(dest);
                        wr.write(text);
                        wr.flush();
                        wr.close();
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                } catch (IOException e2) {
                    e2.printStackTrace();
                    if (wr == null) {
                    } else {
                        wr.close();
                    }
                }
            } catch (Throwable th) {
                if (wr != null) {
                    try {
                        wr.close();
                    } catch (IOException e3) {
                        e3.printStackTrace();
                    }
                }
                throw th;
            }
        }

        public void writeObjectToFile(Object object, String name) throws IOException {
            ObjectOutputStream objectOut = null;
            FileOutputStream fileOut = null;
            try {
                try {
                    try {
                        try {
                            if (!getChildFile(name).exists()) {
                                getChildFile(name).createNewFile();
                            }
                            fileOut = new FileOutputStream(getChildFile(name), false);
                            objectOut = new ObjectOutputStream(fileOut);
                            objectOut.writeObject(object);
                            fileOut.getFD().sync();
                            try {
                                objectOut.close();
                            } catch (IOException e) {
                            }
                            fileOut.close();
                        } catch (NullPointerException e2) {
                            e2.printStackTrace();
                            if (objectOut != null) {
                                try {
                                    objectOut.close();
                                } catch (IOException e3) {
                                }
                            }
                            if (fileOut != null) {
                                fileOut.close();
                            }
                        }
                    } catch (IOException e4) {
                    }
                } catch (IOException e5) {
                    e5.printStackTrace();
                    if (objectOut != null) {
                        try {
                            objectOut.close();
                        } catch (IOException e6) {
                        }
                    }
                    if (fileOut != null) {
                        fileOut.close();
                    }
                }
            } catch (Throwable th) {
                if (0 != 0) {
                    try {
                        objectOut.close();
                    } catch (IOException e7) {
                    }
                }
                if (0 == 0) {
                    throw th;
                }
                try {
                    fileOut.close();
                    throw th;
                } catch (IOException e8) {
                    throw th;
                }
            }
        }

        public <T> T readObjectFromFile(String str) throws IOException {
            ObjectInputStream objectInputStream = null;
            FileInputStream fileInputStream = null;
            try {
                try {
                    fileInputStream = new FileInputStream(getChildFile(str));
                    objectInputStream = new ObjectInputStream(fileInputStream);
                    T t = (T) objectInputStream.readObject();
                    objectInputStream.close();
                    fileInputStream.close();
                    if (t != null) {
                        return t;
                    }
                    throw new IOException("read error");
                } catch (ClassNotFoundException e) {
                    throw new IOException("ClassNotFoundException:" + e.getLocalizedMessage(), e);
                }
            } catch (Throwable th) {
                if (objectInputStream != null) {
                    objectInputStream.close();
                }
                if (fileInputStream != null) {
                    fileInputStream.close();
                }
                throw th;
            }
        }

        public void writeBitmapToFile(Bitmap bitmap, String name) throws IOException {
            deleteChild(name);
            File file = getChildFile(name);
            try {
                file.createNewFile();
                BufferedOutputStream os = new BufferedOutputStream(new FileOutputStream(file));
                bitmap.compress(Bitmap.CompressFormat.JPEG, 100, os);
                os.flush();
                os.close();
            } catch (FileNotFoundException e) {
                e.printStackTrace();
            } catch (IOException e2) {
                e2.printStackTrace();
            }
        }

        private void fileDelete(File file) {
            if (file.isFile()) {
                file.delete();
                return;
            }
            if (file.isDirectory()) {
                File[] childFile = file.listFiles();
                if (childFile == null || childFile.length == 0) {
                    file.delete();
                    return;
                }
                for (File f : childFile) {
                    fileDelete(f);
                }
                file.delete();
            }
        }
    }
}
