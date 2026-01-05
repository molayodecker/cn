package org.eclipse.paho.client.mqttv3.persist;

import java.io.File;
import java.io.FileFilter;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FilenameFilter;
import java.io.IOException;
import java.util.Enumeration;
import java.util.Vector;
import org.apache.commons.cli.HelpFormatter;
import org.eclipse.paho.client.mqttv3.MqttClientPersistence;
import org.eclipse.paho.client.mqttv3.MqttPersistable;
import org.eclipse.paho.client.mqttv3.MqttPersistenceException;
import org.eclipse.paho.client.mqttv3.internal.FileLock;
import org.eclipse.paho.client.mqttv3.internal.MqttPersistentData;

/* loaded from: classes3.dex */
public class MqttDefaultFilePersistence implements MqttClientPersistence {
    private static final FilenameFilter FILE_FILTER = new FilenameFilter() { // from class: org.eclipse.paho.client.mqttv3.persist.MqttDefaultFilePersistence.1
        @Override // java.io.FilenameFilter
        public boolean accept(File dir, String name) {
            return name.endsWith(MqttDefaultFilePersistence.MESSAGE_FILE_EXTENSION);
        }
    };
    private static final String LOCK_FILENAME = ".lck";
    private static final String MESSAGE_BACKUP_FILE_EXTENSION = ".bup";
    private static final String MESSAGE_FILE_EXTENSION = ".msg";
    private File clientDir;
    private File dataDir;
    private FileLock fileLock;

    public MqttDefaultFilePersistence() {
        this(System.getProperty("user.dir"));
    }

    public MqttDefaultFilePersistence(String directory) {
        this.clientDir = null;
        this.fileLock = null;
        this.dataDir = new File(directory);
    }

    @Override // org.eclipse.paho.client.mqttv3.MqttClientPersistence
    public void open(String clientId, String theConnection) throws MqttPersistenceException {
        if (this.dataDir.exists() && !this.dataDir.isDirectory()) {
            throw new MqttPersistenceException();
        }
        if (!this.dataDir.exists() && !this.dataDir.mkdirs()) {
            throw new MqttPersistenceException();
        }
        if (!this.dataDir.canWrite()) {
            throw new MqttPersistenceException();
        }
        StringBuffer keyBuffer = new StringBuffer();
        for (int i = 0; i < clientId.length(); i++) {
            char c = clientId.charAt(i);
            if (isSafeChar(c)) {
                keyBuffer.append(c);
            }
        }
        keyBuffer.append(HelpFormatter.DEFAULT_OPT_PREFIX);
        for (int i2 = 0; i2 < theConnection.length(); i2++) {
            char c2 = theConnection.charAt(i2);
            if (isSafeChar(c2)) {
                keyBuffer.append(c2);
            }
        }
        synchronized (this) {
            if (this.clientDir == null) {
                String key = keyBuffer.toString();
                File file = new File(this.dataDir, key);
                this.clientDir = file;
                if (!file.exists()) {
                    this.clientDir.mkdir();
                }
            }
            try {
                this.fileLock = new FileLock(this.clientDir, LOCK_FILENAME);
            } catch (Exception e) {
            }
            restoreBackups(this.clientDir);
        }
    }

    private void checkIsOpen() throws MqttPersistenceException {
        if (this.clientDir == null) {
            throw new MqttPersistenceException();
        }
    }

    @Override // org.eclipse.paho.client.mqttv3.MqttClientPersistence
    public void close() throws MqttPersistenceException {
        synchronized (this) {
            FileLock fileLock = this.fileLock;
            if (fileLock != null) {
                fileLock.release();
            }
            if (getFiles().length == 0) {
                this.clientDir.delete();
            }
            this.clientDir = null;
        }
    }

    @Override // org.eclipse.paho.client.mqttv3.MqttClientPersistence
    public void put(String key, MqttPersistable message) throws MqttPersistenceException {
        checkIsOpen();
        File file = this.clientDir;
        StringBuffer stringBuffer = new StringBuffer(String.valueOf(key));
        stringBuffer.append(MESSAGE_FILE_EXTENSION);
        File file2 = new File(file, stringBuffer.toString());
        File file3 = this.clientDir;
        StringBuffer stringBuffer2 = new StringBuffer(String.valueOf(key));
        stringBuffer2.append(MESSAGE_FILE_EXTENSION);
        stringBuffer2.append(MESSAGE_BACKUP_FILE_EXTENSION);
        File backupFile = new File(file3, stringBuffer2.toString());
        if (file2.exists()) {
            boolean result = file2.renameTo(backupFile);
            if (!result) {
                backupFile.delete();
                file2.renameTo(backupFile);
            }
        }
        try {
            try {
                FileOutputStream fos = new FileOutputStream(file2);
                fos.write(message.getHeaderBytes(), message.getHeaderOffset(), message.getHeaderLength());
                if (message.getPayloadBytes() != null) {
                    fos.write(message.getPayloadBytes(), message.getPayloadOffset(), message.getPayloadLength());
                }
                fos.getFD().sync();
                fos.close();
                if (backupFile.exists()) {
                    backupFile.delete();
                }
            } catch (IOException ex) {
                throw new MqttPersistenceException(ex);
            }
        } finally {
            if (backupFile.exists()) {
                boolean result2 = backupFile.renameTo(file2);
                if (!result2) {
                    file2.delete();
                    backupFile.renameTo(file2);
                }
            }
        }
    }

    @Override // org.eclipse.paho.client.mqttv3.MqttClientPersistence
    public MqttPersistable get(String key) throws IOException, MqttPersistenceException {
        checkIsOpen();
        try {
            File file = this.clientDir;
            StringBuffer stringBuffer = new StringBuffer(String.valueOf(key));
            stringBuffer.append(MESSAGE_FILE_EXTENSION);
            File file2 = new File(file, stringBuffer.toString());
            FileInputStream fis = new FileInputStream(file2);
            int size = fis.available();
            byte[] data = new byte[size];
            for (int read = 0; read < size; read += fis.read(data, read, size - read)) {
            }
            fis.close();
            MqttPersistable result = new MqttPersistentData(key, data, 0, data.length, null, 0, 0);
            return result;
        } catch (IOException ex) {
            throw new MqttPersistenceException(ex);
        }
    }

    @Override // org.eclipse.paho.client.mqttv3.MqttClientPersistence
    public void remove(String key) throws MqttPersistenceException {
        checkIsOpen();
        File file = this.clientDir;
        StringBuffer stringBuffer = new StringBuffer(String.valueOf(key));
        stringBuffer.append(MESSAGE_FILE_EXTENSION);
        File file2 = new File(file, stringBuffer.toString());
        if (file2.exists()) {
            file2.delete();
        }
    }

    @Override // org.eclipse.paho.client.mqttv3.MqttClientPersistence
    public Enumeration keys() throws MqttPersistenceException {
        checkIsOpen();
        File[] files = getFiles();
        Vector result = new Vector(files.length);
        for (File file : files) {
            String filename = file.getName();
            String key = filename.substring(0, filename.length() - MESSAGE_FILE_EXTENSION.length());
            result.addElement(key);
        }
        return result.elements();
    }

    private File[] getFiles() throws MqttPersistenceException {
        checkIsOpen();
        File[] files = this.clientDir.listFiles(FILE_FILTER);
        if (files == null) {
            throw new MqttPersistenceException();
        }
        return files;
    }

    private boolean isSafeChar(char c) {
        return Character.isJavaIdentifierPart(c) || c == '-';
    }

    private void restoreBackups(File dir) throws MqttPersistenceException {
        File[] files = dir.listFiles(new FileFilter() { // from class: org.eclipse.paho.client.mqttv3.persist.MqttDefaultFilePersistence.2
            @Override // java.io.FileFilter
            public boolean accept(File f) {
                return f.getName().endsWith(MqttDefaultFilePersistence.MESSAGE_BACKUP_FILE_EXTENSION);
            }
        });
        if (files == null) {
            throw new MqttPersistenceException();
        }
        for (int i = 0; i < files.length; i++) {
            File originalFile = new File(dir, files[i].getName().substring(0, files[i].getName().length() - MESSAGE_BACKUP_FILE_EXTENSION.length()));
            boolean result = files[i].renameTo(originalFile);
            if (!result) {
                originalFile.delete();
                files[i].renameTo(originalFile);
            }
        }
    }

    @Override // org.eclipse.paho.client.mqttv3.MqttClientPersistence
    public boolean containsKey(String key) throws MqttPersistenceException {
        checkIsOpen();
        File file = this.clientDir;
        StringBuffer stringBuffer = new StringBuffer(String.valueOf(key));
        stringBuffer.append(MESSAGE_FILE_EXTENSION);
        File file2 = new File(file, stringBuffer.toString());
        return file2.exists();
    }

    @Override // org.eclipse.paho.client.mqttv3.MqttClientPersistence
    public void clear() throws MqttPersistenceException {
        checkIsOpen();
        File[] files = getFiles();
        for (File file : files) {
            file.delete();
        }
    }
}
