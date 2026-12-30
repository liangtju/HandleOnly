package cn.handleonly.xperia;

import android.content.om.FabricatedOverlay;
import android.content.om.OverlayManagerTransaction;
import android.os.IBinder;
import android.util.TypedValue;
import java.lang.reflect.*;
import java.util.List;

/** Standalone entry point for the user's authorized Root shell, never an Android component.
 * Android 14 has no public dimension setter. Use the platform's typed overlay entry.
 * If the service, API or policy is unavailable, the caller leaves the stock height in place.
 */
public final class HeightTool {
    static final String NAME="XQCT72Inset05";
    @SuppressWarnings("unchecked")
    static FabricatedOverlay make(int dp) throws Exception {
        if(dp<0 || dp>23)throw new IllegalArgumentException("height");
        Class<?> builder=Class.forName("android.content.om.FabricatedOverlay$Builder");
        Object b=builder.getConstructor(String.class,String.class,String.class)
            .newInstance("com.android.shell",NAME,"android");
        int dimension=(dp << 8) | TypedValue.COMPLEX_UNIT_DIP; // Integer mantissa, 23p0 radix.
        Field field=builder.getDeclaredField("mEntries");
        field.setAccessible(true);
        List<Object> entries=(List<Object>)field.get(b);
        Class<?> entry=Class.forName("android.os.FabricatedOverlayInternalEntry");
        for(String resource:new String[]{"navigation_bar_height","navigation_bar_height_landscape"}){
            Object e=entry.getConstructor().newInstance();
            entry.getField("resourceName").set(e,"android:dimen/"+resource);
            entry.getField("dataType").setInt(e,TypedValue.TYPE_DIMENSION);
            entry.getField("data").setInt(e,dimension);
            entries.add(e);
        }
        return (FabricatedOverlay)builder.getMethod("build").invoke(b);
    }
    public static void main(String[] args){
        try{
            if(android.os.Process.myUid()!=0 || android.os.Build.VERSION.SDK_INT!=34 ||
               !"XQ-CT72".equals(android.os.Build.MODEL)||args.length!=1)
                throw new IllegalStateException("Requires XQ-CT72, API 34, root");
            FabricatedOverlay overlay=make(Integer.parseInt(args[0]));
            Class<?> tx=Class.forName("android.content.om.OverlayManagerTransaction$Builder");
            Object b=tx.getConstructor().newInstance();
            tx.getMethod("registerFabricatedOverlay",FabricatedOverlay.class).invoke(b,overlay);
            Object request=tx.getMethod("build").invoke(b);
            IBinder binder=(IBinder)Class.forName("android.os.ServiceManager").getMethod("getService",String.class).invoke(null,"overlay");
            Object manager=Class.forName("android.content.om.IOverlayManager$Stub").getMethod("asInterface",IBinder.class).invoke(null,binder);
            Class.forName("android.content.om.IOverlayManager").getMethod("commit",OverlayManagerTransaction.class).invoke(manager,request);
            System.out.println("HEIGHT_REGISTERED "+args[0]+"dp");
        }catch(Throwable t){
            if(t instanceof InvocationTargetException && t.getCause()!=null)t=t.getCause();
            System.err.println("HEIGHT_UNAVAILABLE "+t);
            System.exit(2);
        }
    }
}
