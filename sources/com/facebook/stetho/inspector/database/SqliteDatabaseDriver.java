package com.facebook.stetho.inspector.database;

import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.database.sqlite.SQLiteStatement;
import com.facebook.stetho.common.Util;
import com.facebook.stetho.inspector.protocol.module.Database;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/* loaded from: classes2.dex */
public class SqliteDatabaseDriver extends Database.DatabaseDriver {
    private static final String[] UNINTERESTING_FILENAME_SUFFIXES = {"-journal", "-shm", "-uid", "-wal"};
    private final DatabaseFilesProvider mDatabaseFilesProvider;
    private List<String> mDatabases;

    @Deprecated
    public SqliteDatabaseDriver(Context context) {
        this(context, new DefaultDatabaseFilesProvider(context));
    }

    public SqliteDatabaseDriver(Context context, DatabaseFilesProvider databaseFilesProvider) {
        super(context);
        this.mDatabaseFilesProvider = databaseFilesProvider;
    }

    @Override // com.facebook.stetho.inspector.protocol.module.Database.DatabaseDriver
    public List<String> getDatabaseNames() {
        if (this.mDatabases == null) {
            this.mDatabases = new ArrayList();
            List<File> potentialDatabaseFiles = this.mDatabaseFilesProvider.getDatabaseFiles();
            Collections.sort(potentialDatabaseFiles);
            Iterable<File> tidiedList = tidyDatabaseList(potentialDatabaseFiles);
            for (File database : tidiedList) {
                String name = database.getName();
                this.mDatabases.add(name);
            }
        }
        return this.mDatabases;
    }

    static List<File> tidyDatabaseList(List<File> databaseFiles) {
        Set<File> originalAsSet = new HashSet<>(databaseFiles);
        List<File> tidiedList = new ArrayList<>();
        for (File databaseFile : databaseFiles) {
            String databaseFilename = databaseFile.getPath();
            String sansSuffix = removeSuffix(databaseFilename, UNINTERESTING_FILENAME_SUFFIXES);
            if (sansSuffix.equals(databaseFilename) || !originalAsSet.contains(new File(sansSuffix))) {
                tidiedList.add(databaseFile);
            }
        }
        return tidiedList;
    }

    private static String removeSuffix(String str, String[] suffixesToRemove) {
        for (String suffix : suffixesToRemove) {
            if (str.endsWith(suffix)) {
                return str.substring(0, str.length() - suffix.length());
            }
        }
        return str;
    }

    @Override // com.facebook.stetho.inspector.protocol.module.Database.DatabaseDriver
    public List<String> getTableNames(String databaseName) throws SQLiteException {
        SQLiteDatabase database = openDatabase(databaseName);
        try {
            Cursor cursor = database.rawQuery("SELECT name FROM sqlite_master WHERE type IN (?, ?)", new String[]{"table", "view"});
            try {
                List<String> tableNames = new ArrayList<>();
                while (cursor.moveToNext()) {
                    tableNames.add(cursor.getString(0));
                }
                return tableNames;
            } finally {
                cursor.close();
            }
        } finally {
            database.close();
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Removed duplicated region for block: B:5:0x001a  */
    @Override // com.facebook.stetho.inspector.protocol.module.Database.DatabaseDriver
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public com.facebook.stetho.inspector.protocol.module.Database.ExecuteSQLResponse executeSQL(java.lang.String r5, java.lang.String r6, com.facebook.stetho.inspector.protocol.module.Database.DatabaseDriver.ExecuteResultHandler<com.facebook.stetho.inspector.protocol.module.Database.ExecuteSQLResponse> r7) throws android.database.sqlite.SQLiteException {
        /*
            r4 = this;
            com.facebook.stetho.common.Util.throwIfNull(r6)
            com.facebook.stetho.common.Util.throwIfNull(r7)
            android.database.sqlite.SQLiteDatabase r0 = r4.openDatabase(r5)
            java.lang.String r1 = getFirstWord(r6)     // Catch: java.lang.Throwable -> L79
            java.lang.String r1 = r1.toUpperCase()     // Catch: java.lang.Throwable -> L79
            r2 = -1
            int r3 = r1.hashCode()     // Catch: java.lang.Throwable -> L79
            switch(r3) {
                case -2130463047: goto L4d;
                case -1926899396: goto L43;
                case -1852692228: goto L39;
                case -1785516855: goto L2f;
                case -591179561: goto L25;
                case 2012838315: goto L1b;
                default: goto L1a;
            }     // Catch: java.lang.Throwable -> L79
        L1a:
            goto L56
        L1b:
            java.lang.String r3 = "DELETE"
            boolean r3 = r1.equals(r3)     // Catch: java.lang.Throwable -> L79
            if (r3 == 0) goto L1a
            r2 = 1
            goto L56
        L25:
            java.lang.String r3 = "EXPLAIN"
            boolean r3 = r1.equals(r3)     // Catch: java.lang.Throwable -> L79
            if (r3 == 0) goto L1a
            r2 = 5
            goto L56
        L2f:
            java.lang.String r3 = "UPDATE"
            boolean r3 = r1.equals(r3)     // Catch: java.lang.Throwable -> L79
            if (r3 == 0) goto L1a
            r2 = 0
            goto L56
        L39:
            java.lang.String r3 = "SELECT"
            boolean r3 = r1.equals(r3)     // Catch: java.lang.Throwable -> L79
            if (r3 == 0) goto L1a
            r2 = 3
            goto L56
        L43:
            java.lang.String r3 = "PRAGMA"
            boolean r3 = r1.equals(r3)     // Catch: java.lang.Throwable -> L79
            if (r3 == 0) goto L1a
            r2 = 4
            goto L56
        L4d:
            java.lang.String r3 = "INSERT"
            boolean r3 = r1.equals(r3)     // Catch: java.lang.Throwable -> L79
            if (r3 == 0) goto L1a
            r2 = 2
        L56:
            switch(r2) {
                case 0: goto L6f;
                case 1: goto L6f;
                case 2: goto L68;
                case 3: goto L5e;
                case 4: goto L5e;
                case 5: goto L5e;
                default: goto L59;
            }     // Catch: java.lang.Throwable -> L79
        L59:
            java.lang.Object r2 = r4.executeRawQuery(r0, r6, r7)     // Catch: java.lang.Throwable -> L79
            goto L76
        L5e:
            java.lang.Object r2 = r4.executeSelect(r0, r6, r7)     // Catch: java.lang.Throwable -> L79
            com.facebook.stetho.inspector.protocol.module.Database$ExecuteSQLResponse r2 = (com.facebook.stetho.inspector.protocol.module.Database.ExecuteSQLResponse) r2     // Catch: java.lang.Throwable -> L79
        L64:
            r0.close()
            return r2
        L68:
            java.lang.Object r2 = r4.executeInsert(r0, r6, r7)     // Catch: java.lang.Throwable -> L79
            com.facebook.stetho.inspector.protocol.module.Database$ExecuteSQLResponse r2 = (com.facebook.stetho.inspector.protocol.module.Database.ExecuteSQLResponse) r2     // Catch: java.lang.Throwable -> L79
            goto L64
        L6f:
            java.lang.Object r2 = r4.executeUpdateDelete(r0, r6, r7)     // Catch: java.lang.Throwable -> L79
            com.facebook.stetho.inspector.protocol.module.Database$ExecuteSQLResponse r2 = (com.facebook.stetho.inspector.protocol.module.Database.ExecuteSQLResponse) r2     // Catch: java.lang.Throwable -> L79
            goto L64
        L76:
            com.facebook.stetho.inspector.protocol.module.Database$ExecuteSQLResponse r2 = (com.facebook.stetho.inspector.protocol.module.Database.ExecuteSQLResponse) r2     // Catch: java.lang.Throwable -> L79
            goto L64
        L79:
            r1 = move-exception
            r0.close()
            goto L7f
        L7e:
            throw r1
        L7f:
            goto L7e
        */
        throw new UnsupportedOperationException("Method not decompiled: com.facebook.stetho.inspector.database.SqliteDatabaseDriver.executeSQL(java.lang.String, java.lang.String, com.facebook.stetho.inspector.protocol.module.Database$DatabaseDriver$ExecuteResultHandler):com.facebook.stetho.inspector.protocol.module.Database$ExecuteSQLResponse");
    }

    private static String getFirstWord(String s) {
        String s2 = s.trim();
        int firstSpace = s2.indexOf(32);
        return firstSpace >= 0 ? s2.substring(0, firstSpace) : s2;
    }

    private <T> T executeUpdateDelete(SQLiteDatabase database, String query, Database.DatabaseDriver.ExecuteResultHandler<T> handler) throws SQLException {
        SQLiteStatement statement = database.compileStatement(query);
        int count = statement.executeUpdateDelete();
        return handler.handleUpdateDelete(count);
    }

    private <T> T executeInsert(SQLiteDatabase database, String query, Database.DatabaseDriver.ExecuteResultHandler<T> handler) throws SQLException {
        SQLiteStatement statement = database.compileStatement(query);
        long count = statement.executeInsert();
        return handler.handleInsert(count);
    }

    private <T> T executeSelect(SQLiteDatabase database, String query, Database.DatabaseDriver.ExecuteResultHandler<T> handler) {
        Cursor cursor = database.rawQuery(query, null);
        try {
            return handler.handleSelect(cursor);
        } finally {
            cursor.close();
        }
    }

    private <T> T executeRawQuery(SQLiteDatabase database, String query, Database.DatabaseDriver.ExecuteResultHandler<T> handler) throws SQLException {
        database.execSQL(query);
        return handler.handleRawQuery();
    }

    private SQLiteDatabase openDatabase(String databaseName) throws SQLiteException {
        Util.throwIfNull(databaseName);
        File databaseFile = this.mContext.getDatabasePath(databaseName);
        return SQLiteDatabase.openDatabase(databaseFile.getAbsolutePath(), null, 0);
    }
}
