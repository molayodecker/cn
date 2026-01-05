package com.shizhefei.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

/* loaded from: classes2.dex */
public class LazyFragment extends BaseFragment {
    public static final String INTENT_BOOLEAN_LAZYLOAD = "intent_boolean_lazyLoad";
    private static final int VISIBLE_STATE_GONE = 0;
    private static final int VISIBLE_STATE_NOTSET = -1;
    private static final int VISIBLE_STATE_VISIABLE = 1;
    private FrameLayout layout;
    private Bundle savedInstanceState;
    private boolean isInit = false;
    private boolean isLazyLoad = true;
    private int isVisibleToUserState = -1;
    private boolean isStart = false;

    @Override // com.shizhefei.fragment.BaseFragment
    @Deprecated
    protected final void onCreateView(Bundle savedInstanceState) {
        boolean isVisibleToUser;
        super.onCreateView(savedInstanceState);
        this.savedInstanceState = savedInstanceState;
        Bundle bundle = getArguments();
        if (bundle != null) {
            this.isLazyLoad = bundle.getBoolean(INTENT_BOOLEAN_LAZYLOAD, this.isLazyLoad);
        }
        int i = this.isVisibleToUserState;
        if (i == -1) {
            isVisibleToUser = getUserVisibleHint();
        } else {
            isVisibleToUser = i == 1;
        }
        if (this.isLazyLoad) {
            if (isVisibleToUser && !this.isInit) {
                this.isInit = true;
                onCreateViewLazy(savedInstanceState);
                return;
            }
            LayoutInflater layoutInflater = this.inflater;
            if (layoutInflater == null) {
                layoutInflater = LayoutInflater.from(getApplicationContext());
            }
            FrameLayout frameLayout = new FrameLayout(layoutInflater.getContext());
            this.layout = frameLayout;
            View view = getPreviewLayout(layoutInflater, frameLayout);
            if (view != null) {
                this.layout.addView(view);
            }
            this.layout.setLayoutParams(new ViewGroup.LayoutParams(-1, -1));
            super.setContentView(this.layout);
            return;
        }
        this.isInit = true;
        onCreateViewLazy(savedInstanceState);
    }

    @Override // androidx.fragment.app.Fragment
    public void setUserVisibleHint(boolean z) {
        super.setUserVisibleHint(z);
        this.isVisibleToUserState = z ? 1 : 0;
        if (z && !this.isInit && getContentView() != null) {
            this.isInit = true;
            onCreateViewLazy(this.savedInstanceState);
            onResumeLazy();
        }
        if (this.isInit && getContentView() != null) {
            if (z) {
                this.isStart = true;
                onFragmentStartLazy();
            } else {
                this.isStart = false;
                onFragmentStopLazy();
            }
        }
    }

    protected View getPreviewLayout(LayoutInflater inflater, ViewGroup container) {
        return null;
    }

    @Override // androidx.fragment.app.Fragment
    @Deprecated
    public final void onStart() {
        super.onStart();
        if (this.isInit && !this.isStart && getUserVisibleHint()) {
            this.isStart = true;
            onFragmentStartLazy();
        }
    }

    @Override // androidx.fragment.app.Fragment
    @Deprecated
    public final void onStop() {
        super.onStop();
        if (this.isInit && this.isStart && getUserVisibleHint()) {
            this.isStart = false;
            onFragmentStopLazy();
        }
    }

    protected void onFragmentStartLazy() {
    }

    protected void onFragmentStopLazy() {
    }

    protected void onCreateViewLazy(Bundle savedInstanceState) {
    }

    protected void onResumeLazy() {
    }

    protected void onPauseLazy() {
    }

    protected void onDestroyViewLazy() {
    }

    @Override // com.shizhefei.fragment.BaseFragment
    public void setContentView(int layoutResID) {
        if (this.isLazyLoad && getContentView() != null && getContentView().getParent() != null) {
            this.layout.removeAllViews();
            View view = this.inflater.inflate(layoutResID, (ViewGroup) this.layout, false);
            this.layout.addView(view);
            return;
        }
        super.setContentView(layoutResID);
    }

    @Override // com.shizhefei.fragment.BaseFragment
    public void setContentView(View view) {
        if (this.isLazyLoad && getContentView() != null && getContentView().getParent() != null) {
            this.layout.removeAllViews();
            this.layout.addView(view);
        } else {
            super.setContentView(view);
        }
    }

    @Override // androidx.fragment.app.Fragment
    @Deprecated
    public final void onResume() {
        super.onResume();
        if (this.isInit) {
            onResumeLazy();
        }
    }

    @Override // androidx.fragment.app.Fragment
    @Deprecated
    public final void onPause() {
        super.onPause();
        if (this.isInit) {
            onPauseLazy();
        }
    }

    @Override // com.shizhefei.fragment.BaseFragment, androidx.fragment.app.Fragment
    @Deprecated
    public final void onDestroyView() {
        super.onDestroyView();
        if (this.isInit) {
            onDestroyViewLazy();
        }
        this.isInit = false;
    }
}
