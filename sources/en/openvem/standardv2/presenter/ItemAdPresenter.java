package en.openvem.standardv2.presenter;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.media.ThumbnailUtils;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import com.luoxudong.app.threadpool.ThreadTaskObject;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.model.ReplenishmentModel;
import en.openvem.standardv2.module.CallBack.ProgressCallBack;
import en.openvem.standardv2.module.interfase.ProgressInterfase;
import en.openvem.standardv2.module.mysqlite.goodsdata.ConfigData;
import en.openvem.standardv2.ui.ItemAdView;
import en.openvem.standardv2.utils.FileUtils;
import java.io.File;
import java.io.FileFilter;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* loaded from: classes3.dex */
public class ItemAdPresenter implements ProgressInterfase {
    private String TAG = getClass().getSimpleName();
    private List<ReplenishmentModel> data = new ArrayList();
    private Handler handler = new Handler(Looper.myLooper());
    private ItemAdView itemAdView;

    public ItemAdPresenter(ItemAdView itemAdView) {
        this.itemAdView = itemAdView;
    }

    public void getAdvMove() {
        new ThreadTaskObject() { // from class: en.openvem.standardv2.presenter.ItemAdPresenter.1
            @Override // java.lang.Runnable
            public void run() {
                String move = Environment.getExternalStorageDirectory().getAbsolutePath() + ConfigUtil.MOVE;
                File appDir = new File(move);
                if (appDir.exists()) {
                    Log.e(ItemAdPresenter.this.TAG, appDir + "================ddd:::");
                } else {
                    appDir.mkdirs();
                    Log.e(ItemAdPresenter.this.TAG, appDir + "ddd:::");
                }
                if (ItemAdPresenter.this.data == null) {
                    return;
                }
                ItemAdPresenter.this.clear(false);
                ItemAdPresenter itemAdPresenter = ItemAdPresenter.this;
                itemAdPresenter.data = itemAdPresenter.getGSYVideoFile(itemAdPresenter.data, appDir);
                if (ItemAdPresenter.this.data.size() > 0) {
                    ItemAdPresenter.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.ItemAdPresenter.1.1
                        @Override // java.lang.Runnable
                        public void run() {
                            ItemAdPresenter.this.itemAdView.initData(ItemAdPresenter.this.data);
                        }
                    });
                }
            }
        }.start();
    }

    public void setProgressCallBack(boolean status) {
        if (status) {
            ProgressCallBack.setCallBack(this);
        } else {
            ProgressCallBack.setCallBack(null);
        }
    }

    @Override // en.openvem.standardv2.module.interfase.ProgressInterfase
    public void progress(final int value, final int progress) {
        Log.i(this.TAG, ConfigData.CONFIG_VALUE + value);
        this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.ItemAdPresenter.2
            @Override // java.lang.Runnable
            public void run() {
                ItemAdPresenter.this.itemAdView.showProgressDialog(value, progress);
            }
        });
    }

    public void copyMediaFile(final String old_path, final String name) {
        this.itemAdView.showProgressDialog();
        new ThreadTaskObject() { // from class: en.openvem.standardv2.presenter.ItemAdPresenter.3
            @Override // java.lang.Runnable
            public void run() {
                String move = Environment.getExternalStorageDirectory().getAbsolutePath() + ConfigUtil.MOVE;
                File appDir = new File(move);
                if (appDir.exists()) {
                    Log.e(ItemAdPresenter.this.TAG, appDir + "================ddd:::");
                } else {
                    appDir.mkdirs();
                    Log.e(ItemAdPresenter.this.TAG, appDir + "ddd:::");
                }
                try {
                    FileUtils.fileCopy(old_path, move + name);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }.start();
    }

    public void removeData() {
        List<ReplenishmentModel> list = this.data;
        if (list == null) {
            return;
        }
        Iterator<ReplenishmentModel> it = list.iterator();
        while (it.hasNext()) {
            ReplenishmentModel replenishmentModel = it.next();
            boolean select = replenishmentModel.isClick();
            if (select) {
                Bitmap bitmap = replenishmentModel.getAd_image();
                String path = replenishmentModel.getAd_path();
                Log.i(this.TAG, "select:path:" + path);
                boolean status = delete(path);
                if (status) {
                    it.remove();
                    if (bitmap != null && !bitmap.isRecycled()) {
                        bitmap.isRecycled();
                    }
                }
            }
        }
        this.itemAdView.noticeAd();
    }

    public void clear(boolean status) {
        if (this.data != null) {
            for (int i = 0; i < this.data.size(); i++) {
                Bitmap bitmap = this.data.get(i).getAd_image();
                if (bitmap != null && !bitmap.isRecycled()) {
                    bitmap.isRecycled();
                }
            }
            this.data.clear();
            if (status) {
                this.data = null;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public List<ReplenishmentModel> getGSYVideoFile(final List<ReplenishmentModel> list, File file) {
        file.listFiles(new FileFilter() { // from class: en.openvem.standardv2.presenter.ItemAdPresenter.4
            @Override // java.io.FileFilter
            public boolean accept(File file2) {
                String name = file2.getName();
                int i = name.indexOf(46);
                if (i != -1) {
                    String name2 = name.substring(i);
                    if (name2.equalsIgnoreCase(".mp4") || name2.equalsIgnoreCase(".3gp") || name2.equalsIgnoreCase(".wmv") || name2.equalsIgnoreCase(".ts") || name2.equalsIgnoreCase(".rmvb") || name2.equalsIgnoreCase(".mov") || name2.equalsIgnoreCase(".m4v") || name2.equalsIgnoreCase(".avi") || name2.equalsIgnoreCase(".m3u8") || name2.equalsIgnoreCase(".3gpp") || name2.equalsIgnoreCase(".3gpp2") || name2.equalsIgnoreCase(".mkv") || name2.equalsIgnoreCase(".flv") || name2.equalsIgnoreCase(".divx") || name2.equalsIgnoreCase(".f4v") || name2.equalsIgnoreCase(".rm") || name2.equalsIgnoreCase(".asf") || name2.equalsIgnoreCase(".ram") || name2.equalsIgnoreCase(".mpg") || name2.equalsIgnoreCase(".v8") || name2.equalsIgnoreCase(".swf") || name2.equalsIgnoreCase(".m2v") || name2.equalsIgnoreCase(".asx") || name2.equalsIgnoreCase(".ra") || name2.equalsIgnoreCase(".ndivx") || name2.equalsIgnoreCase(".xvid")) {
                        file2.getUsableSpace();
                        Log.e("CJT", "ScannerAnsyTask---视频名称--name--" + file2.getName());
                        ReplenishmentModel replenishmentModel = new ReplenishmentModel();
                        String path = Environment.getExternalStorageDirectory().getPath() + ConfigUtil.MOVE + file2.getName();
                        replenishmentModel.setAd_path(path);
                        replenishmentModel.setName(file2.getName());
                        replenishmentModel.setAd_unit(name2);
                        Bitmap bitmap = ThumbnailUtils.createVideoThumbnail(path, 1);
                        replenishmentModel.setAd_image(bitmap);
                        list.add(replenishmentModel);
                        return true;
                    }
                    return false;
                }
                if (file2.isDirectory()) {
                    ItemAdPresenter.this.getGSYVideoFile(list, file2);
                    return false;
                }
                return false;
            }
        });
        return list;
    }

    public void open_File(Activity activity) {
        Intent intent = new Intent("android.intent.action.GET_CONTENT");
        intent.setType("*/*");
        intent.addCategory("android.intent.category.OPENABLE");
        activity.startActivityForResult(intent, 1);
    }

    private boolean delete(String delFile) {
        File file = new File(delFile);
        if (!file.exists()) {
            return false;
        }
        if (file.isFile()) {
            return deleteSingleFile(delFile);
        }
        return deleteDirectory(delFile);
    }

    private boolean deleteSingleFile(String filePath$Name) {
        File file = new File(filePath$Name);
        return file.exists() && file.isFile() && file.delete();
    }

    private boolean deleteDirectory(String filePath) {
        if (!filePath.endsWith(File.separator)) {
            filePath = filePath + File.separator;
        }
        File dirFile = new File(filePath);
        if (!dirFile.exists() || !dirFile.isDirectory()) {
            return false;
        }
        boolean flag = true;
        File[] files = dirFile.listFiles();
        for (File file : files) {
            if (file.isFile()) {
                flag = deleteSingleFile(file.getAbsolutePath());
                if (!flag) {
                    break;
                }
            } else {
                if (file.isDirectory() && !(flag = deleteDirectory(file.getAbsolutePath()))) {
                    break;
                }
            }
        }
        return flag && dirFile.delete();
    }
}
