package en.openvem.standardv2.module.main.activity_set;

import android.app.ProgressDialog;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import butterknife.BindView;
import butterknife.ButterKnife;
import com.facebook.common.util.UriUtil;
import en.openvem.standardv2.model.ReplenishmentModel;
import en.openvem.standardv2.module.adapter.AdRecycleDataAdapter;
import en.openvem.standardv2.module.main.MyApplication;
import en.openvem.standardv2.presenter.ItemAdPresenter;
import en.openvem.standardv2.ui.ItemAdView;
import en.openvem.standardv2.utils.DataUtil;
import en.openvem.standardv2.utils.ToastUtil;
import en.openvem.standardv3.R;
import java.util.List;

/* loaded from: classes3.dex */
public class ItemAdActivity extends AppCompatActivity implements View.OnClickListener, ItemAdView {

    @BindView(R.id.btn_ad_add)
    TextView btn_ad_add;

    @BindView(R.id.btn_ad_delete)
    TextView btn_ad_delete;

    @BindView(R.id.item_ad_update_exit)
    LinearLayout item_ad_update_exit;
    LinearLayoutManager linearLayoutManager;

    @BindView(R.id.lv_ad_data)
    RecyclerView lv_ad_data;
    private String TAG = getClass().getSimpleName();
    private AdRecycleDataAdapter adDataAdapter = null;
    private ItemAdPresenter itemAdPresenter = null;
    private ProgressDialog pDialog = null;

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_ad);
        ButterKnife.bind(this);
        this.itemAdPresenter = new ItemAdPresenter(this);
        MyApplication.getInstance().addActivity(this);
        initView();
        Log.i(this.TAG, "onCreate");
        this.itemAdPresenter.setProgressCallBack(true);
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onPause() {
        super.onPause();
        Log.i(this.TAG, "onPause");
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onResume() {
        super.onResume();
        this.itemAdPresenter.getAdvMove();
        Log.i(this.TAG, "onResume");
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        super.onDestroy();
        Log.i(this.TAG, "onDestroy");
        this.itemAdPresenter.setProgressCallBack(false);
        MyApplication.getInstance().removeActivity(this);
        this.itemAdPresenter.clear(true);
    }

    private void initView() {
        this.linearLayoutManager = new LinearLayoutManager(this);
        this.item_ad_update_exit.setOnClickListener(this);
        this.btn_ad_delete.setOnClickListener(this);
        this.btn_ad_add.setOnClickListener(this);
    }

    @Override // en.openvem.standardv2.ui.ItemAdView
    public void showProgressDialog() {
        if (this.pDialog == null) {
            ProgressDialog progressDialog = new ProgressDialog(this);
            this.pDialog = progressDialog;
            progressDialog.setProgressStyle(1);
            this.pDialog.setTitle("Video adds progress");
            this.pDialog.setMessage("Download in progress, please do not exit this page...");
            this.pDialog.setProgress(100);
            this.pDialog.setIndeterminate(false);
            this.pDialog.setCancelable(false);
        }
        if (!this.pDialog.isShowing()) {
            this.pDialog.show();
        }
    }

    @Override // en.openvem.standardv2.ui.ItemAdView
    public void showProgressDialog(int value, int progress) {
        ProgressDialog progressDialog = this.pDialog;
        if (progressDialog == null) {
            return;
        }
        progressDialog.setProgress(value);
        if (this.pDialog.getProgress() >= 100) {
            this.pDialog.dismiss();
            this.pDialog = null;
            this.itemAdPresenter.getAdvMove();
        }
    }

    @Override // en.openvem.standardv2.ui.ItemAdView
    public void initData(List<ReplenishmentModel> data) {
        this.lv_ad_data.setLayoutManager(this.linearLayoutManager);
        AdRecycleDataAdapter adRecycleDataAdapter = new AdRecycleDataAdapter(this, data);
        this.adDataAdapter = adRecycleDataAdapter;
        this.lv_ad_data.setAdapter(adRecycleDataAdapter);
        this.lv_ad_data.setItemAnimator(new DefaultItemAnimator());
    }

    @Override // en.openvem.standardv2.ui.ItemAdView
    public void noticeAd() {
        AdRecycleDataAdapter adRecycleDataAdapter = this.adDataAdapter;
        if (adRecycleDataAdapter != null) {
            adRecycleDataAdapter.notifyDataSetChanged();
        }
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.btn_ad_add /* 2131296383 */:
                this.itemAdPresenter.open_File(this);
                break;
            case R.id.btn_ad_delete /* 2131296384 */:
                this.itemAdPresenter.removeData();
                break;
            case R.id.item_ad_update_exit /* 2131296765 */:
                finish();
                break;
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    protected void onActivityResult(int requestCode, int resultCode, Intent data) throws IllegalArgumentException {
        String path;
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == -1) {
            Uri uri = data.getData();
            if (UriUtil.LOCAL_FILE_SCHEME.equalsIgnoreCase(uri.getScheme())) {
                String path2 = uri.getPath();
                Log.i(this.TAG, "path:" + path2);
                if (!TextUtils.isEmpty(path2)) {
                    String name = DataUtil.getFileName(path2);
                    this.itemAdPresenter.copyMediaFile(path2, name);
                    return;
                } else {
                    ToastUtil.showToast(this, "Video path error");
                    return;
                }
            }
            if (Build.VERSION.SDK_INT > 19) {
                path = DataUtil.getPath(this, uri);
            } else {
                path = getRealPathFromURI(uri);
            }
            Log.i(this.TAG, "path:" + path + "uri:" + uri.toString());
            if (!TextUtils.isEmpty(path)) {
                String name2 = DataUtil.getFileName(path);
                this.itemAdPresenter.copyMediaFile(path, name2);
            } else {
                ToastUtil.showToast(this, "Video path error");
            }
        }
    }

    public String getRealPathFromURI(Uri contentUri) throws IllegalArgumentException {
        String[] proj = {"_data"};
        Cursor cursor = getContentResolver().query(contentUri, proj, null, null, null);
        if (cursor == null || !cursor.moveToFirst()) {
            return null;
        }
        int column_index = cursor.getColumnIndexOrThrow("_data");
        String res = cursor.getString(column_index);
        cursor.close();
        return res;
    }
}
