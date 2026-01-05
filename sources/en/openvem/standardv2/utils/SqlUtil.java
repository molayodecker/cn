package en.openvem.standardv2.utils;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;
import en.openvem.standardv2.module.mysqlite.installdata.DataSQLiteHelper;
import en.openvem.standardv2.module.mysqlite.installdata.DataSql;

/* loaded from: classes3.dex */
public class SqlUtil {
    public static SqlUtil instance;
    private String TAG = getClass().getSimpleName();

    public static SqlUtil getInstance() {
        if (instance == null) {
            instance = new SqlUtil();
        }
        return instance;
    }

    public int sql_Install_Status_Update(Context context, ContentValues values) {
        SQLiteDatabase db = context.openOrCreateDatabase(DataSql.DB_NAME, 0, null);
        int status = db.update(DataSQLiteHelper.TB_NAME_INSTALL, values, "id=1", null);
        db.close();
        if (status != 0) {
            Log.e(this.TAG, "updateCode success");
        } else {
            Log.e(this.TAG, "updateCode failed");
        }
        return status;
    }
}
