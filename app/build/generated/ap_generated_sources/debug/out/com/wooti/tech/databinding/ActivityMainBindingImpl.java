package com.wooti.tech.databinding;
import com.wooti.tech.R;
import com.wooti.tech.BR;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import android.view.View;
@SuppressWarnings("unchecked")
@javax.annotation.Generated("Android Data Binding")
public class ActivityMainBindingImpl extends ActivityMainBinding  {

    @Nullable
    private static final androidx.databinding.ViewDataBinding.IncludedLayouts sIncludes;
    @Nullable
    private static final android.util.SparseIntArray sViewsWithIds;
    static {
        sIncludes = null;
        sViewsWithIds = new android.util.SparseIntArray();
        sViewsWithIds.put(R.id.saveId, 4);
        sViewsWithIds.put(R.id.appVersion, 5);
    }
    // views
    @NonNull
    private final androidx.constraintlayout.widget.ConstraintLayout mboundView0;
    @NonNull
    private final android.widget.Button mboundView3;
    // variables
    // values
    // listeners
    private OnClickListenerImpl mActivityOnClickSubmitAndroidViewViewOnClickListener;
    // Inverse Binding Event Handlers
    private androidx.databinding.InverseBindingListener passwordandroidTextAttrChanged = new androidx.databinding.InverseBindingListener() {
        @Override
        public void onChange() {
            // Inverse of domain.password
            //         is domain.setPassword((java.lang.String) callbackArg_0)
            java.lang.String callbackArg_0 = androidx.databinding.adapters.TextViewBindingAdapter.getTextString(password);
            // localize variables for thread safety
            // domain != null
            boolean domainJavaLangObjectNull = false;
            // domain.password
            java.lang.String domainPassword = null;
            // domain
            com.wooti.tech.domain.Device domain = mDomain;



            domainJavaLangObjectNull = (domain) != (null);
            if (domainJavaLangObjectNull) {




                domain.setPassword(((java.lang.String) (callbackArg_0)));
            }
        }
    };
    private androidx.databinding.InverseBindingListener userIdandroidTextAttrChanged = new androidx.databinding.InverseBindingListener() {
        @Override
        public void onChange() {
            // Inverse of domain.tabletNo
            //         is domain.setTabletNo((java.lang.String) callbackArg_0)
            java.lang.String callbackArg_0 = androidx.databinding.adapters.TextViewBindingAdapter.getTextString(userId);
            // localize variables for thread safety
            // domain != null
            boolean domainJavaLangObjectNull = false;
            // domain.tabletNo
            java.lang.String domainTabletNo = null;
            // domain
            com.wooti.tech.domain.Device domain = mDomain;



            domainJavaLangObjectNull = (domain) != (null);
            if (domainJavaLangObjectNull) {




                domain.setTabletNo(((java.lang.String) (callbackArg_0)));
            }
        }
    };

    public ActivityMainBindingImpl(@Nullable androidx.databinding.DataBindingComponent bindingComponent, @NonNull View root) {
        this(bindingComponent, root, mapBindings(bindingComponent, root, 6, sIncludes, sViewsWithIds));
    }
    private ActivityMainBindingImpl(androidx.databinding.DataBindingComponent bindingComponent, View root, Object[] bindings) {
        super(bindingComponent, root, 0
            , (android.widget.TextView) bindings[5]
            , (android.widget.EditText) bindings[2]
            , (android.widget.CheckBox) bindings[4]
            , (android.widget.EditText) bindings[1]
            );
        this.mboundView0 = (androidx.constraintlayout.widget.ConstraintLayout) bindings[0];
        this.mboundView0.setTag(null);
        this.mboundView3 = (android.widget.Button) bindings[3];
        this.mboundView3.setTag(null);
        this.password.setTag(null);
        this.userId.setTag(null);
        setRootTag(root);
        // listeners
        invalidateAll();
    }

    @Override
    public void invalidateAll() {
        synchronized(this) {
                mDirtyFlags = 0x4L;
        }
        requestRebind();
    }

    @Override
    public boolean hasPendingBindings() {
        synchronized(this) {
            if (mDirtyFlags != 0) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean setVariable(int variableId, @Nullable Object variable)  {
        boolean variableSet = true;
        if (BR.domain == variableId) {
            setDomain((com.wooti.tech.domain.Device) variable);
        }
        else if (BR.activity == variableId) {
            setActivity((com.wooti.tech.activity.main.MainActivity) variable);
        }
        else {
            variableSet = false;
        }
            return variableSet;
    }

    public void setDomain(@Nullable com.wooti.tech.domain.Device Domain) {
        this.mDomain = Domain;
        synchronized(this) {
            mDirtyFlags |= 0x1L;
        }
        notifyPropertyChanged(BR.domain);
        super.requestRebind();
    }
    public void setActivity(@Nullable com.wooti.tech.activity.main.MainActivity Activity) {
        this.mActivity = Activity;
        synchronized(this) {
            mDirtyFlags |= 0x2L;
        }
        notifyPropertyChanged(BR.activity);
        super.requestRebind();
    }

    @Override
    protected boolean onFieldChange(int localFieldId, Object object, int fieldId) {
        switch (localFieldId) {
        }
        return false;
    }

    @Override
    protected void executeBindings() {
        long dirtyFlags = 0;
        synchronized(this) {
            dirtyFlags = mDirtyFlags;
            mDirtyFlags = 0;
        }
        java.lang.String domainTabletNo = null;
        com.wooti.tech.domain.Device domain = mDomain;
        java.lang.String domainPassword = null;
        com.wooti.tech.activity.main.MainActivity activity = mActivity;
        android.view.View.OnClickListener activityOnClickSubmitAndroidViewViewOnClickListener = null;

        if ((dirtyFlags & 0x5L) != 0) {



                if (domain != null) {
                    // read domain.tabletNo
                    domainTabletNo = domain.getTabletNo();
                    // read domain.password
                    domainPassword = domain.getPassword();
                }
        }
        if ((dirtyFlags & 0x6L) != 0) {



                if (activity != null) {
                    // read activity::onClickSubmit
                    activityOnClickSubmitAndroidViewViewOnClickListener = (((mActivityOnClickSubmitAndroidViewViewOnClickListener == null) ? (mActivityOnClickSubmitAndroidViewViewOnClickListener = new OnClickListenerImpl()) : mActivityOnClickSubmitAndroidViewViewOnClickListener).setValue(activity));
                }
        }
        // batch finished
        if ((dirtyFlags & 0x6L) != 0) {
            // api target 1

            this.mboundView3.setOnClickListener(activityOnClickSubmitAndroidViewViewOnClickListener);
        }
        if ((dirtyFlags & 0x5L) != 0) {
            // api target 1

            androidx.databinding.adapters.TextViewBindingAdapter.setText(this.password, domainPassword);
            androidx.databinding.adapters.TextViewBindingAdapter.setText(this.userId, domainTabletNo);
        }
        if ((dirtyFlags & 0x4L) != 0) {
            // api target 1

            androidx.databinding.adapters.TextViewBindingAdapter.setTextWatcher(this.password, (androidx.databinding.adapters.TextViewBindingAdapter.BeforeTextChanged)null, (androidx.databinding.adapters.TextViewBindingAdapter.OnTextChanged)null, (androidx.databinding.adapters.TextViewBindingAdapter.AfterTextChanged)null, passwordandroidTextAttrChanged);
            androidx.databinding.adapters.TextViewBindingAdapter.setTextWatcher(this.userId, (androidx.databinding.adapters.TextViewBindingAdapter.BeforeTextChanged)null, (androidx.databinding.adapters.TextViewBindingAdapter.OnTextChanged)null, (androidx.databinding.adapters.TextViewBindingAdapter.AfterTextChanged)null, userIdandroidTextAttrChanged);
        }
    }
    // Listener Stub Implementations
    public static class OnClickListenerImpl implements android.view.View.OnClickListener{
        private com.wooti.tech.activity.main.MainActivity value;
        public OnClickListenerImpl setValue(com.wooti.tech.activity.main.MainActivity value) {
            this.value = value;
            return value == null ? null : this;
        }
        @Override
        public void onClick(android.view.View arg0) {
            this.value.onClickSubmit(arg0); 
        }
    }
    // callback impls
    // dirty flag
    private  long mDirtyFlags = 0xffffffffffffffffL;
    /* flag mapping
        flag 0 (0x1L): domain
        flag 1 (0x2L): activity
        flag 2 (0x3L): null
    flag mapping end*/
    //end
}