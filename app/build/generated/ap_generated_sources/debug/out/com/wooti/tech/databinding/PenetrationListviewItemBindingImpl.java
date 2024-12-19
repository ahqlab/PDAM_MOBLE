package com.wooti.tech.databinding;
import com.wooti.tech.R;
import com.wooti.tech.BR;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import android.view.View;
@SuppressWarnings("unchecked")
@javax.annotation.Generated("Android Data Binding")
public class PenetrationListviewItemBindingImpl extends PenetrationListviewItemBinding  {

    @Nullable
    private static final androidx.databinding.ViewDataBinding.IncludedLayouts sIncludes;
    @Nullable
    private static final android.util.SparseIntArray sViewsWithIds;
    static {
        sIncludes = null;
        sViewsWithIds = null;
    }
    // views
    @NonNull
    private final androidx.constraintlayout.widget.ConstraintLayout mboundView0;
    // variables
    // values
    // listeners
    // Inverse Binding Event Handlers
    private androidx.databinding.InverseBindingListener nameandroidTextAttrChanged = new androidx.databinding.InverseBindingListener() {
        @Override
        public void onChange() {
            // Inverse of domain.penetrationNumber
            //         is domain.setPenetrationNumber((java.lang.String) callbackArg_0)
            java.lang.String callbackArg_0 = androidx.databinding.adapters.TextViewBindingAdapter.getTextString(name);
            // localize variables for thread safety
            // domain != null
            boolean domainJavaLangObjectNull = false;
            // domain.penetrationNumber
            java.lang.String domainPenetrationNumber = null;
            // domain
            com.wooti.tech.domain.Penetration domain = mDomain;



            domainJavaLangObjectNull = (domain) != (null);
            if (domainJavaLangObjectNull) {




                domain.setPenetrationNumber(((java.lang.String) (callbackArg_0)));
            }
        }
    };
    private androidx.databinding.InverseBindingListener valueandroidTextAttrChanged = new androidx.databinding.InverseBindingListener() {
        @Override
        public void onChange() {
            // Inverse of domain.penetrationValue
            //         is domain.setPenetrationValue((java.lang.String) callbackArg_0)
            java.lang.String callbackArg_0 = androidx.databinding.adapters.TextViewBindingAdapter.getTextString(value);
            // localize variables for thread safety
            // domain != null
            boolean domainJavaLangObjectNull = false;
            // domain.penetrationValue
            java.lang.String domainPenetrationValue = null;
            // domain
            com.wooti.tech.domain.Penetration domain = mDomain;



            domainJavaLangObjectNull = (domain) != (null);
            if (domainJavaLangObjectNull) {




                domain.setPenetrationValue(((java.lang.String) (callbackArg_0)));
            }
        }
    };

    public PenetrationListviewItemBindingImpl(@Nullable androidx.databinding.DataBindingComponent bindingComponent, @NonNull View root) {
        this(bindingComponent, root, mapBindings(bindingComponent, root, 3, sIncludes, sViewsWithIds));
    }
    private PenetrationListviewItemBindingImpl(androidx.databinding.DataBindingComponent bindingComponent, View root, Object[] bindings) {
        super(bindingComponent, root, 0
            , (android.widget.TextView) bindings[1]
            , (android.widget.TextView) bindings[2]
            );
        this.mboundView0 = (androidx.constraintlayout.widget.ConstraintLayout) bindings[0];
        this.mboundView0.setTag(null);
        this.name.setTag(null);
        this.value.setTag(null);
        setRootTag(root);
        // listeners
        invalidateAll();
    }

    @Override
    public void invalidateAll() {
        synchronized(this) {
                mDirtyFlags = 0x2L;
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
            setDomain((com.wooti.tech.domain.Penetration) variable);
        }
        else {
            variableSet = false;
        }
            return variableSet;
    }

    public void setDomain(@Nullable com.wooti.tech.domain.Penetration Domain) {
        this.mDomain = Domain;
        synchronized(this) {
            mDirtyFlags |= 0x1L;
        }
        notifyPropertyChanged(BR.domain);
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
        java.lang.String domainPenetrationNumber = null;
        java.lang.String domainPenetrationValue = null;
        com.wooti.tech.domain.Penetration domain = mDomain;

        if ((dirtyFlags & 0x3L) != 0) {



                if (domain != null) {
                    // read domain.penetrationNumber
                    domainPenetrationNumber = domain.getPenetrationNumber();
                    // read domain.penetrationValue
                    domainPenetrationValue = domain.getPenetrationValue();
                }
        }
        // batch finished
        if ((dirtyFlags & 0x3L) != 0) {
            // api target 1

            androidx.databinding.adapters.TextViewBindingAdapter.setText(this.name, domainPenetrationNumber);
            androidx.databinding.adapters.TextViewBindingAdapter.setText(this.value, domainPenetrationValue);
        }
        if ((dirtyFlags & 0x2L) != 0) {
            // api target 1

            androidx.databinding.adapters.TextViewBindingAdapter.setTextWatcher(this.name, (androidx.databinding.adapters.TextViewBindingAdapter.BeforeTextChanged)null, (androidx.databinding.adapters.TextViewBindingAdapter.OnTextChanged)null, (androidx.databinding.adapters.TextViewBindingAdapter.AfterTextChanged)null, nameandroidTextAttrChanged);
            androidx.databinding.adapters.TextViewBindingAdapter.setTextWatcher(this.value, (androidx.databinding.adapters.TextViewBindingAdapter.BeforeTextChanged)null, (androidx.databinding.adapters.TextViewBindingAdapter.OnTextChanged)null, (androidx.databinding.adapters.TextViewBindingAdapter.AfterTextChanged)null, valueandroidTextAttrChanged);
        }
    }
    // Listener Stub Implementations
    // callback impls
    // dirty flag
    private  long mDirtyFlags = 0xffffffffffffffffL;
    /* flag mapping
        flag 0 (0x1L): domain
        flag 1 (0x2L): null
    flag mapping end*/
    //end
}