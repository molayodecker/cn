package com.facebook.stetho.inspector.database;

import android.net.Uri;

/* loaded from: classes2.dex */
public class ContentProviderSchema {
    private final String[] mProjection;
    private final String mTableName;
    private final Uri mUri;

    private ContentProviderSchema(Builder builder) {
        this.mTableName = builder.mTable.mTableName;
        this.mUri = builder.mTable.mUri;
        this.mProjection = builder.mTable.mProjection;
    }

    public String getTableName() {
        return this.mTableName;
    }

    public Uri getUri() {
        return this.mUri;
    }

    public String[] getProjection() {
        return this.mProjection;
    }

    public static class Builder {
        private Table mTable;

        public Builder table(Table table) {
            this.mTable = table;
            return this;
        }

        public ContentProviderSchema build() {
            return new ContentProviderSchema(this);
        }
    }

    public static class Table {
        private String[] mProjection;
        private String mTableName;
        private Uri mUri;

        private Table(Builder builder) {
            this.mUri = builder.mUri;
            this.mProjection = builder.mProjection;
            String str = builder.mTableName;
            this.mTableName = str;
            if (str == null) {
                this.mTableName = this.mUri.getLastPathSegment();
            }
        }

        public static class Builder {
            private String[] mProjection;
            private String mTableName;
            private Uri mUri;

            public Builder uri(Uri contentUri) {
                this.mUri = contentUri;
                return this;
            }

            public Builder projection(String[] columns) {
                this.mProjection = columns;
                return this;
            }

            public Builder name(String tableName) {
                this.mTableName = tableName;
                return this;
            }

            public Table build() {
                return new Table(this);
            }
        }
    }
}
