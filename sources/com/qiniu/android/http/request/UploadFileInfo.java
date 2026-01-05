package com.qiniu.android.http.request;

import androidx.core.app.NotificationCompat;
import java.util.ArrayList;
import java.util.Iterator;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import tv.danmaku.ijk.media.player.IjkMediaPlayer;

/* loaded from: classes2.dex */
public class UploadFileInfo {
    public final long modifyTime;
    public final long size;
    public final ArrayList<UploadBlock> uploadBlocks;

    private UploadFileInfo(long size, long modifyTime, ArrayList<UploadBlock> uploadBlocks) {
        this.size = size;
        this.modifyTime = modifyTime;
        this.uploadBlocks = uploadBlocks;
    }

    public UploadFileInfo(long fileSize, long blockSize, long dataSize, long modifyTime) {
        this.size = fileSize;
        this.modifyTime = modifyTime;
        this.uploadBlocks = createBlocks(blockSize, dataSize);
    }

    public static UploadFileInfo fileFromJson(JSONObject jsonObject) throws JSONException {
        if (jsonObject == null) {
            return null;
        }
        long size = 0;
        long modifyTime = 0;
        ArrayList<UploadBlock> uploadBlocks = new ArrayList<>();
        try {
            size = jsonObject.getLong("size");
            modifyTime = jsonObject.getLong("modifyTime");
            JSONArray blockJsonArray = jsonObject.getJSONArray("uploadBlocks");
            for (int i = 0; i < blockJsonArray.length(); i++) {
                JSONObject blockJson = blockJsonArray.getJSONObject(i);
                UploadBlock block = UploadBlock.blockFromJson(blockJson);
                if (block != null) {
                    uploadBlocks.add(block);
                }
            }
        } catch (JSONException e) {
        }
        UploadFileInfo fileInfo = new UploadFileInfo(size, modifyTime, uploadBlocks);
        return fileInfo;
    }

    private ArrayList<UploadBlock> createBlocks(long blockSize, long dataSize) {
        long offset = 0;
        int blockIndex = 0;
        ArrayList<UploadBlock> blocks = new ArrayList<>();
        while (true) {
            long j = this.size;
            if (offset < j) {
                long lastSize = j - offset;
                long blockSizeP = Math.min(lastSize, blockSize);
                UploadBlock block = new UploadBlock(offset, blockSizeP, dataSize, blockIndex);
                blocks.add(block);
                offset += blockSizeP;
                blockIndex++;
            } else {
                return blocks;
            }
        }
    }

    public double progress() {
        ArrayList<UploadBlock> arrayList = this.uploadBlocks;
        if (arrayList == null || arrayList.size() == 0) {
            return 0.0d;
        }
        double progress = 0.0d;
        Iterator<UploadBlock> it = this.uploadBlocks.iterator();
        while (it.hasNext()) {
            UploadBlock block = it.next();
            double dProgress = block.progress();
            double d = block.size;
            double d2 = this.size;
            Double.isNaN(d);
            Double.isNaN(d2);
            progress += dProgress * (d / d2);
        }
        return progress;
    }

    public UploadData nextUploadData() {
        ArrayList<UploadBlock> arrayList = this.uploadBlocks;
        if (arrayList == null || arrayList.size() == 0) {
            return null;
        }
        UploadData data = null;
        Iterator<UploadBlock> it = this.uploadBlocks.iterator();
        while (it.hasNext()) {
            UploadBlock block = it.next();
            data = block.nextUploadData();
            if (data != null) {
                break;
            }
        }
        return data;
    }

    public void clearUploadState() {
        ArrayList<UploadBlock> arrayList = this.uploadBlocks;
        if (arrayList == null || arrayList.size() == 0) {
            return;
        }
        Iterator<UploadBlock> it = this.uploadBlocks.iterator();
        while (it.hasNext()) {
            UploadBlock block = it.next();
            block.clearUploadState();
        }
    }

    public UploadBlock blockWithIndex(int blockIndex) {
        ArrayList<UploadBlock> arrayList = this.uploadBlocks;
        if (arrayList == null || arrayList.size() == 0 || blockIndex >= this.uploadBlocks.size()) {
            return null;
        }
        UploadBlock block = this.uploadBlocks.get(blockIndex);
        return block;
    }

    public boolean isAllUploaded() {
        ArrayList<UploadBlock> arrayList = this.uploadBlocks;
        if (arrayList == null || arrayList.size() == 0) {
            return true;
        }
        Iterator<UploadBlock> it = this.uploadBlocks.iterator();
        while (it.hasNext()) {
            UploadBlock block = it.next();
            if (!block.isCompleted()) {
                return false;
            }
        }
        return true;
    }

    public ArrayList<String> allBlocksContexts() {
        ArrayList<UploadBlock> arrayList = this.uploadBlocks;
        if (arrayList == null || arrayList.size() == 0) {
            return null;
        }
        ArrayList<String> contexts = new ArrayList<>();
        Iterator<UploadBlock> it = this.uploadBlocks.iterator();
        while (it.hasNext()) {
            UploadBlock block = it.next();
            if (block.context != null) {
                contexts.add(block.context);
            }
        }
        return contexts;
    }

    public JSONObject toJsonObject() throws JSONException {
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("size", this.size);
            jsonObject.put("modifyTime", this.modifyTime);
            ArrayList<UploadBlock> arrayList = this.uploadBlocks;
            if (arrayList != null && arrayList.size() > 0) {
                JSONArray blockJsonArray = new JSONArray();
                Iterator<UploadBlock> it = this.uploadBlocks.iterator();
                while (it.hasNext()) {
                    UploadBlock block = it.next();
                    JSONObject blockJson = block.toJsonObject();
                    if (blockJson != null) {
                        blockJsonArray.put(blockJson);
                    }
                }
                jsonObject.put("uploadBlocks", blockJsonArray);
            }
        } catch (JSONException e) {
        }
        return jsonObject;
    }

    public static class UploadBlock {
        public String context;
        public final int index;
        public final long offset;
        public final long size;
        public final ArrayList<UploadData> uploadDataList;

        public UploadBlock(long offset, long blockSize, long dataSize, int index) {
            this.offset = offset;
            this.size = blockSize;
            this.index = index;
            this.uploadDataList = createDataList(dataSize);
        }

        private UploadBlock(long offset, long blockSize, int index, ArrayList<UploadData> uploadDataList) {
            this.offset = offset;
            this.size = blockSize;
            this.index = index;
            this.uploadDataList = uploadDataList;
        }

        public static UploadBlock blockFromJson(JSONObject jsonObject) throws JSONException {
            if (jsonObject == null) {
                return null;
            }
            long offset = 0;
            long size = 0;
            int index = 0;
            String context = null;
            ArrayList<UploadData> uploadDataList = new ArrayList<>();
            try {
                offset = jsonObject.getLong(IjkMediaPlayer.OnNativeInvokeListener.ARG_OFFSET);
                size = jsonObject.getLong("size");
                index = jsonObject.getInt("index");
                context = jsonObject.getString("context");
                JSONArray dataJsonArray = jsonObject.getJSONArray("uploadDataList");
                for (int i = 0; i < dataJsonArray.length(); i++) {
                    JSONObject dataJson = dataJsonArray.getJSONObject(i);
                    UploadData data = UploadData.dataFromJson(dataJson);
                    if (data != null) {
                        uploadDataList.add(data);
                    }
                }
            } catch (JSONException e) {
            }
            UploadBlock block = new UploadBlock(offset, size, index, uploadDataList);
            if (context != null && context.length() > 0) {
                block.context = context;
            }
            return block;
        }

        public boolean isCompleted() {
            ArrayList<UploadData> arrayList = this.uploadDataList;
            if (arrayList == null) {
                return true;
            }
            Iterator<UploadData> it = arrayList.iterator();
            while (it.hasNext()) {
                UploadData data = it.next();
                if (!data.isCompleted) {
                    return false;
                }
            }
            return true;
        }

        public double progress() {
            ArrayList<UploadData> arrayList = this.uploadDataList;
            if (arrayList == null) {
                return 0.0d;
            }
            double progress = 0.0d;
            Iterator<UploadData> it = arrayList.iterator();
            while (it.hasNext()) {
                UploadData data = it.next();
                double d = data.progress;
                double d2 = data.size;
                double d3 = this.size;
                Double.isNaN(d2);
                Double.isNaN(d3);
                progress += d * (d2 / d3);
            }
            return progress;
        }

        private ArrayList<UploadData> createDataList(long dataSize) {
            long offset = 0;
            int dataIndex = 0;
            ArrayList<UploadData> datas = new ArrayList<>();
            while (true) {
                long j = this.size;
                if (offset >= j) {
                    return datas;
                }
                long lastSize = j - offset;
                long dataSizeP = Math.min(lastSize, dataSize);
                UploadData data = new UploadData(offset, dataSizeP, dataIndex, this.index);
                datas.add(data);
                offset += dataSizeP;
                dataIndex++;
            }
        }

        public JSONObject toJsonObject() throws JSONException {
            JSONObject jsonObject = new JSONObject();
            try {
                jsonObject.put(IjkMediaPlayer.OnNativeInvokeListener.ARG_OFFSET, this.offset);
                jsonObject.put("size", this.size);
                jsonObject.put("index", this.index);
                Object obj = this.context;
                if (obj == null) {
                    obj = "";
                }
                jsonObject.put("context", obj);
                ArrayList<UploadData> arrayList = this.uploadDataList;
                if (arrayList != null && arrayList.size() > 0) {
                    JSONArray dataJsonArray = new JSONArray();
                    Iterator<UploadData> it = this.uploadDataList.iterator();
                    while (it.hasNext()) {
                        UploadData data = it.next();
                        JSONObject dataJson = data.toJsonObject();
                        if (dataJson != null) {
                            dataJsonArray.put(dataJson);
                        }
                    }
                    jsonObject.put("uploadDataList", dataJsonArray);
                }
            } catch (JSONException e) {
            }
            return jsonObject;
        }

        protected UploadData nextUploadData() {
            ArrayList<UploadData> arrayList = this.uploadDataList;
            if (arrayList == null || arrayList.size() == 0) {
                return null;
            }
            Iterator<UploadData> it = this.uploadDataList.iterator();
            while (it.hasNext()) {
                UploadData dataP = it.next();
                if (!dataP.isCompleted && !dataP.isUploading) {
                    return dataP;
                }
            }
            return null;
        }

        protected void clearUploadState() {
            ArrayList<UploadData> arrayList = this.uploadDataList;
            if (arrayList == null || arrayList.size() == 0) {
                return;
            }
            Iterator<UploadData> it = this.uploadDataList.iterator();
            while (it.hasNext()) {
                UploadData data = it.next();
                data.clearUploadState();
            }
        }
    }

    public static class UploadData {
        public final int blockIndex;
        public byte[] data;
        public final int index;
        public final long offset;
        public final long size;
        public boolean isCompleted = false;
        public boolean isUploading = false;
        public double progress = 0.0d;

        public UploadData(long offset, long size, int index, int blockIndex) {
            this.offset = offset;
            this.size = size;
            this.index = index;
            this.blockIndex = blockIndex;
        }

        public static UploadData dataFromJson(JSONObject jsonObject) throws JSONException {
            if (jsonObject == null) {
                return null;
            }
            long offset = 0;
            long size = 0;
            int index = 0;
            int blockIndex = 0;
            boolean isCompleted = false;
            double progress = 0.0d;
            try {
                offset = jsonObject.getLong(IjkMediaPlayer.OnNativeInvokeListener.ARG_OFFSET);
                size = jsonObject.getLong("size");
                index = jsonObject.getInt("index");
                blockIndex = jsonObject.getInt("blockIndex");
                isCompleted = jsonObject.getBoolean("isCompleted");
                progress = jsonObject.getDouble(NotificationCompat.CATEGORY_PROGRESS);
            } catch (JSONException e) {
            }
            UploadData uploadData = new UploadData(offset, size, index, blockIndex);
            uploadData.isCompleted = isCompleted;
            uploadData.progress = progress;
            return uploadData;
        }

        public boolean isFirstData() {
            return this.index == 0;
        }

        public void clearUploadState() {
            this.isCompleted = false;
            this.isUploading = false;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public JSONObject toJsonObject() throws JSONException {
            JSONObject jsonObject = new JSONObject();
            try {
                jsonObject.put(IjkMediaPlayer.OnNativeInvokeListener.ARG_OFFSET, this.offset);
                jsonObject.put("size", this.size);
                jsonObject.put("index", this.index);
                jsonObject.put("blockIndex", this.blockIndex);
                jsonObject.put("isCompleted", this.isCompleted);
                jsonObject.put(NotificationCompat.CATEGORY_PROGRESS, this.progress);
            } catch (JSONException e) {
                e.printStackTrace();
            }
            return jsonObject;
        }
    }
}
