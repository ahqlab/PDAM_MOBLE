package com.wooti.tech;

import android.util.SparseArray;
import android.util.SparseIntArray;
import android.view.View;
import androidx.databinding.DataBinderMapper;
import androidx.databinding.DataBindingComponent;
import androidx.databinding.ViewDataBinding;
import com.wooti.tech.databinding.ActivityControllBindingImpl;
import com.wooti.tech.databinding.ActivityMainBindingImpl;
import com.wooti.tech.databinding.AutoMeasureDialogBindingImpl;
import com.wooti.tech.databinding.CameraDialogBindingImpl;
import com.wooti.tech.databinding.PenetrationListviewItemBindingImpl;
import com.wooti.tech.databinding.PieceListviewItemBindingImpl;
import com.wooti.tech.databinding.TonListviewItemBindingImpl;
import java.lang.IllegalArgumentException;
import java.lang.Integer;
import java.lang.Object;
import java.lang.Override;
import java.lang.RuntimeException;
import java.lang.String;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import javax.annotation.Generated;

@Generated("Android Data Binding")
public class DataBinderMapperImpl extends DataBinderMapper {
  private static final int LAYOUT_ACTIVITYCONTROLL = 1;

  private static final int LAYOUT_ACTIVITYMAIN = 2;

  private static final int LAYOUT_AUTOMEASUREDIALOG = 3;

  private static final int LAYOUT_CAMERADIALOG = 4;

  private static final int LAYOUT_PENETRATIONLISTVIEWITEM = 5;

  private static final int LAYOUT_PIECELISTVIEWITEM = 6;

  private static final int LAYOUT_TONLISTVIEWITEM = 7;

  private static final SparseIntArray INTERNAL_LAYOUT_ID_LOOKUP = new SparseIntArray(7);

  static {
    INTERNAL_LAYOUT_ID_LOOKUP.put(com.wooti.tech.R.layout.activity_controll, LAYOUT_ACTIVITYCONTROLL);
    INTERNAL_LAYOUT_ID_LOOKUP.put(com.wooti.tech.R.layout.activity_main, LAYOUT_ACTIVITYMAIN);
    INTERNAL_LAYOUT_ID_LOOKUP.put(com.wooti.tech.R.layout.auto_measure_dialog, LAYOUT_AUTOMEASUREDIALOG);
    INTERNAL_LAYOUT_ID_LOOKUP.put(com.wooti.tech.R.layout.camera_dialog, LAYOUT_CAMERADIALOG);
    INTERNAL_LAYOUT_ID_LOOKUP.put(com.wooti.tech.R.layout.penetration_listview_item, LAYOUT_PENETRATIONLISTVIEWITEM);
    INTERNAL_LAYOUT_ID_LOOKUP.put(com.wooti.tech.R.layout.piece_listview_item, LAYOUT_PIECELISTVIEWITEM);
    INTERNAL_LAYOUT_ID_LOOKUP.put(com.wooti.tech.R.layout.ton_listview_item, LAYOUT_TONLISTVIEWITEM);
  }

  @Override
  public ViewDataBinding getDataBinder(DataBindingComponent component, View view, int layoutId) {
    int localizedLayoutId = INTERNAL_LAYOUT_ID_LOOKUP.get(layoutId);
    if(localizedLayoutId > 0) {
      final Object tag = view.getTag();
      if(tag == null) {
        throw new RuntimeException("view must have a tag");
      }
      switch(localizedLayoutId) {
        case  LAYOUT_ACTIVITYCONTROLL: {
          if ("layout/activity_controll_0".equals(tag)) {
            return new ActivityControllBindingImpl(component, view);
          }
          throw new IllegalArgumentException("The tag for activity_controll is invalid. Received: " + tag);
        }
        case  LAYOUT_ACTIVITYMAIN: {
          if ("layout/activity_main_0".equals(tag)) {
            return new ActivityMainBindingImpl(component, view);
          }
          throw new IllegalArgumentException("The tag for activity_main is invalid. Received: " + tag);
        }
        case  LAYOUT_AUTOMEASUREDIALOG: {
          if ("layout/auto_measure_dialog_0".equals(tag)) {
            return new AutoMeasureDialogBindingImpl(component, view);
          }
          throw new IllegalArgumentException("The tag for auto_measure_dialog is invalid. Received: " + tag);
        }
        case  LAYOUT_CAMERADIALOG: {
          if ("layout/camera_dialog_0".equals(tag)) {
            return new CameraDialogBindingImpl(component, view);
          }
          throw new IllegalArgumentException("The tag for camera_dialog is invalid. Received: " + tag);
        }
        case  LAYOUT_PENETRATIONLISTVIEWITEM: {
          if ("layout/penetration_listview_item_0".equals(tag)) {
            return new PenetrationListviewItemBindingImpl(component, view);
          }
          throw new IllegalArgumentException("The tag for penetration_listview_item is invalid. Received: " + tag);
        }
        case  LAYOUT_PIECELISTVIEWITEM: {
          if ("layout/piece_listview_item_0".equals(tag)) {
            return new PieceListviewItemBindingImpl(component, view);
          }
          throw new IllegalArgumentException("The tag for piece_listview_item is invalid. Received: " + tag);
        }
        case  LAYOUT_TONLISTVIEWITEM: {
          if ("layout/ton_listview_item_0".equals(tag)) {
            return new TonListviewItemBindingImpl(component, view);
          }
          throw new IllegalArgumentException("The tag for ton_listview_item is invalid. Received: " + tag);
        }
      }
    }
    return null;
  }

  @Override
  public ViewDataBinding getDataBinder(DataBindingComponent component, View[] views, int layoutId) {
    if(views == null || views.length == 0) {
      return null;
    }
    int localizedLayoutId = INTERNAL_LAYOUT_ID_LOOKUP.get(layoutId);
    if(localizedLayoutId > 0) {
      final Object tag = views[0].getTag();
      if(tag == null) {
        throw new RuntimeException("view must have a tag");
      }
      switch(localizedLayoutId) {
      }
    }
    return null;
  }

  @Override
  public int getLayoutId(String tag) {
    if (tag == null) {
      return 0;
    }
    Integer tmpVal = InnerLayoutIdLookup.sKeys.get(tag);
    return tmpVal == null ? 0 : tmpVal;
  }

  @Override
  public String convertBrIdToString(int localId) {
    String tmpVal = InnerBrLookup.sKeys.get(localId);
    return tmpVal;
  }

  @Override
  public List<DataBinderMapper> collectDependencies() {
    ArrayList<DataBinderMapper> result = new ArrayList<DataBinderMapper>(1);
    result.add(new androidx.databinding.library.baseAdapters.DataBinderMapperImpl());
    return result;
  }

  private static class InnerBrLookup {
    static final SparseArray<String> sKeys = new SparseArray<String>(3);

    static {
      sKeys.put(0, "_all");
      sKeys.put(1, "activity");
      sKeys.put(2, "domain");
    }
  }

  private static class InnerLayoutIdLookup {
    static final HashMap<String, Integer> sKeys = new HashMap<String, Integer>(7);

    static {
      sKeys.put("layout/activity_controll_0", com.wooti.tech.R.layout.activity_controll);
      sKeys.put("layout/activity_main_0", com.wooti.tech.R.layout.activity_main);
      sKeys.put("layout/auto_measure_dialog_0", com.wooti.tech.R.layout.auto_measure_dialog);
      sKeys.put("layout/camera_dialog_0", com.wooti.tech.R.layout.camera_dialog);
      sKeys.put("layout/penetration_listview_item_0", com.wooti.tech.R.layout.penetration_listview_item);
      sKeys.put("layout/piece_listview_item_0", com.wooti.tech.R.layout.piece_listview_item);
      sKeys.put("layout/ton_listview_item_0", com.wooti.tech.R.layout.ton_listview_item);
    }
  }
}
