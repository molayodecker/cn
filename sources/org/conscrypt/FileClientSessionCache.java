package org.conscrypt;

import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.net.ssl.SSLSession;

/* loaded from: classes3.dex */
public final class FileClientSessionCache {
    public static final int MAX_SIZE = 12;
    private static final Logger logger = Logger.getLogger(FileClientSessionCache.class.getName());
    static final Map<File, Impl> caches = new HashMap();

    private FileClientSessionCache() {
    }

    static class Impl implements SSLClientSessionCache {
        Map<String, File> accessOrder = newAccessOrder();
        final File directory;
        String[] initialFiles;
        int size;

        Impl(File directory) throws IOException {
            boolean exists = directory.exists();
            if (exists && !directory.isDirectory()) {
                throw new IOException(directory + " exists but is not a directory.");
            }
            if (exists) {
                String[] list = directory.list();
                this.initialFiles = list;
                if (list == null) {
                    throw new IOException(directory + " exists but cannot list contents.");
                }
                Arrays.sort(list);
                this.size = this.initialFiles.length;
            } else {
                if (!directory.mkdirs()) {
                    throw new IOException("Creation of " + directory + " directory failed.");
                }
                this.size = 0;
            }
            this.directory = directory;
        }

        private static Map<String, File> newAccessOrder() {
            return new LinkedHashMap(12, 0.75f, true);
        }

        private static String fileName(String host, int port) {
            if (host == null) {
                throw new NullPointerException("host == null");
            }
            return host + "." + port;
        }

        /* JADX WARN: Multi-variable type inference failed */
        /* JADX WARN: Type inference failed for: r3v1, types: [java.io.FileInputStream] */
        /* JADX WARN: Type inference failed for: r3v3, types: [java.io.FileInputStream, java.io.InputStream] */
        /* JADX WARN: Type inference failed for: r3v7, types: [java.util.Map, java.util.Map<java.lang.String, java.io.File>] */
        @Override // org.conscrypt.SSLClientSessionCache
        public synchronized byte[] getSessionData(String host, int port) {
            ?? fileInputStream;
            String name = fileName(host, port);
            File file = this.accessOrder.get(name);
            if (file == null) {
                String[] strArr = this.initialFiles;
                if (strArr == null) {
                    return null;
                }
                if (Arrays.binarySearch(strArr, name) < 0) {
                    return null;
                }
                file = new File(this.directory, name);
                fileInputStream = this.accessOrder;
                fileInputStream.put(name, file);
            }
            try {
                try {
                    fileInputStream = new FileInputStream(file);
                    try {
                        int size = (int) file.length();
                        byte[] data = new byte[size];
                        new DataInputStream(fileInputStream).readFully(data);
                        return data;
                    } catch (IOException e) {
                        logReadError(host, file, e);
                        try {
                            fileInputStream.close();
                        } catch (Exception e2) {
                        }
                        return null;
                    }
                } catch (FileNotFoundException e3) {
                    logReadError(host, file, e3);
                    return null;
                }
            } finally {
                try {
                    fileInputStream.close();
                } catch (Exception e4) {
                }
            }
        }

        static void logReadError(String host, File file, Throwable t) {
            FileClientSessionCache.logger.log(Level.WARNING, "FileClientSessionCache: Error reading session data for " + host + " from " + file + ".", t);
        }

        @Override // org.conscrypt.SSLClientSessionCache
        public synchronized void putSessionData(SSLSession session, byte[] sessionData) {
            boolean closeSuccessful;
            Map<String, File> map;
            boolean closeSuccessful2;
            Map<String, File> map2;
            Map<String, File> map3;
            String host = session.getPeerHost();
            if (sessionData == null) {
                throw new NullPointerException("sessionData == null");
            }
            String name = fileName(host, session.getPeerPort());
            File file = new File(this.directory, name);
            boolean existedBefore = file.exists();
            try {
                FileOutputStream out = new FileOutputStream(file);
                if (!existedBefore) {
                    this.size++;
                    makeRoom();
                }
                boolean writeSuccessful = false;
                try {
                    try {
                        out.write(sessionData);
                        writeSuccessful = true;
                        closeSuccessful = false;
                        try {
                            try {
                                out.close();
                                closeSuccessful = true;
                            } catch (IOException e) {
                                logWriteError(host, file, e);
                                if (1 != 0 && 0 != 0) {
                                    map3 = this.accessOrder;
                                }
                            }
                        } catch (Throwable th) {
                            if (writeSuccessful && closeSuccessful2) {
                                throw th;
                            }
                            throw th;
                        }
                    } catch (Throwable th2) {
                        closeSuccessful2 = false;
                        try {
                            try {
                                out.close();
                            } catch (IOException e2) {
                                logWriteError(host, file, e2);
                                if (writeSuccessful && closeSuccessful2) {
                                    map2 = this.accessOrder;
                                    map2.put(name, file);
                                    throw th2;
                                }
                                delete(file);
                                throw th2;
                            }
                            if (writeSuccessful && 1 != 0) {
                                map2 = this.accessOrder;
                                map2.put(name, file);
                                throw th2;
                            }
                            delete(file);
                            throw th2;
                        } finally {
                            if (writeSuccessful && closeSuccessful2) {
                                this.accessOrder.put(name, file);
                            } else {
                                delete(file);
                            }
                        }
                    }
                } catch (IOException e3) {
                    logWriteError(host, file, e3);
                    closeSuccessful = false;
                    try {
                        try {
                            out.close();
                            closeSuccessful = true;
                        } catch (Throwable th3) {
                            if (writeSuccessful && closeSuccessful) {
                                this.accessOrder.put(name, file);
                                throw th3;
                            }
                            delete(file);
                            throw th3;
                        }
                    } catch (IOException e4) {
                        logWriteError(host, file, e4);
                        if (0 != 0 && 0 != 0) {
                            map = this.accessOrder;
                            map.put(name, file);
                        }
                        delete(file);
                    }
                    if (0 != 0 && 1 != 0) {
                        map = this.accessOrder;
                        map.put(name, file);
                    }
                    delete(file);
                }
                if (1 != 0 && 1 != 0) {
                    map3 = this.accessOrder;
                    map3.put(name, file);
                }
                delete(file);
            } catch (FileNotFoundException e5) {
                logWriteError(host, file, e5);
            }
        }

        private void makeRoom() {
            if (this.size <= 12) {
                return;
            }
            indexFiles();
            int removals = this.size - 12;
            Iterator<File> i = this.accessOrder.values().iterator();
            do {
                delete(i.next());
                i.remove();
                removals--;
            } while (removals > 0);
        }

        private void indexFiles() {
            String[] initialFiles = this.initialFiles;
            if (initialFiles != null) {
                this.initialFiles = null;
                Set<CacheFile> diskOnly = new TreeSet<>();
                for (String name : initialFiles) {
                    if (!this.accessOrder.containsKey(name)) {
                        diskOnly.add(new CacheFile(this.directory, name));
                    }
                }
                if (!diskOnly.isEmpty()) {
                    Map<String, File> newOrder = newAccessOrder();
                    for (CacheFile cacheFile : diskOnly) {
                        newOrder.put(cacheFile.name, cacheFile);
                    }
                    newOrder.putAll(this.accessOrder);
                    this.accessOrder = newOrder;
                }
            }
        }

        private void delete(File file) {
            if (!file.delete()) {
                Exception e = new IOException("FileClientSessionCache: Failed to delete " + file + ".");
                FileClientSessionCache.logger.log(Level.WARNING, e.getMessage(), (Throwable) e);
            }
            this.size--;
        }

        static void logWriteError(String host, File file, Throwable t) {
            FileClientSessionCache.logger.log(Level.WARNING, "FileClientSessionCache: Error writing session data for " + host + " to " + file + ".", t);
        }
    }

    public static synchronized SSLClientSessionCache usingDirectory(File directory) throws IOException {
        Impl cache;
        Map<File, Impl> map = caches;
        cache = map.get(directory);
        if (cache == null) {
            cache = new Impl(directory);
            map.put(directory, cache);
        }
        return cache;
    }

    static synchronized void reset() {
        caches.clear();
    }

    static class CacheFile extends File {
        long lastModified;
        final String name;

        CacheFile(File dir, String name) {
            super(dir, name);
            this.lastModified = -1L;
            this.name = name;
        }

        @Override // java.io.File
        public long lastModified() {
            long lastModified = this.lastModified;
            if (lastModified == -1) {
                long lastModified2 = super.lastModified();
                this.lastModified = lastModified2;
                return lastModified2;
            }
            return lastModified;
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // java.lang.Comparable
        public int compareTo(File another) {
            long result = lastModified() - another.lastModified();
            if (result == 0) {
                return super.compareTo(another);
            }
            return result < 0 ? -1 : 1;
        }
    }
}
