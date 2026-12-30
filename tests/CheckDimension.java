package cn.handleonly.xperia;
import android.content.om.FabricatedOverlay;
import android.os.FabricatedOverlayInternal;
import android.os.FabricatedOverlayInternalEntry;
import android.util.TypedValue;
public class CheckDimension {
  public static void main(String[] args)throws Exception{
    java.lang.reflect.Field field=FabricatedOverlay.class.getDeclaredField("mOverlay");
    field.setAccessible(true);
    for(int n=0;n<24;n++){
      FabricatedOverlayInternal overlay=(FabricatedOverlayInternal)field.get(HeightTool.make(n));
      if(!overlay.packageName.equals("com.android.shell")||!overlay.targetPackageName.equals("android")||overlay.entries.size()!=2)throw new AssertionError();
      for(int i=0;i<2;i++){
        FabricatedOverlayInternalEntry e=overlay.entries.get(i);
        if(!e.resourceName.equals("android:dimen/navigation_bar_height"+(i==0?"":"_landscape"))||
           e.dataType!=5 || e.data!=TypedValue.createComplexDimension(n,1) || (e.data & 15)!=1 || TypedValue.complexToFloat(e.data)!=n) throw new AssertionError();
      }
    }
    System.out.println("Android 14: 24 heights, two resources each, dimension type, value and unit OK");
  }
}
