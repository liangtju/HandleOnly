package cn.handleonly.xperia;

import android.view.*;
import android.widget.*;
import android.os.Looper;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import org.robolectric.android.controller.ActivityController;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk=34)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class LaunchTest {
    private View find(View root, String text) {
        if (root instanceof TextView && ((TextView)root).getText().toString().equals(text)) return root;
        if (root instanceof ViewGroup) {
            ViewGroup group=(ViewGroup)root;
            for(int i=0;i<group.getChildCount();i++){
                View v=find(group.getChildAt(i), text);
                if(v!=null)return v;
            }
        }
        return null;
    }
    private void runActivity() {
        try (ActivityController<MainActivity> c=Robolectric.buildActivity(MainActivity.class)) {
            MainActivity activity=c.setup().get();
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertEquals("cn.handleonly.xperia",activity.getPackageName());
            assertTrue(activity.getApplicationInfo().theme!=0);
            View view=activity.getWindow().getDecorView();
            assertTrue(find(view,"隐藏小白条").isShown());
            assertTrue(find(view,"恢复显示").isShown());
            assertTrue(find(view,"尚未查询").isShown());
            find(view,"底栏高度").performClick();
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertTrue(find(view,"试用 20 秒").isShown());
            assertFalse(find(view,"应用高度").isEnabled());
            find(view,"小白条").performClick();
            assertTrue(find(view,"隐藏小白条").isShown());
            c.pause().stop().restart().start().resume().visible();
            c.recreate();
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertTrue(find(c.get().getWindow().getDecorView(),"查询状态").isShown());
        }
    }
    @Test @Config(qualifiers="zh-rCN-w411dp-h914dp-port-notnight-420dpi") public void day() {runActivity();}
    @Test @Config(qualifiers="zh-rCN-w411dp-h914dp-port-night-420dpi") public void night() {runActivity();}
    @Test @Config(qualifiers="zh-rCN-w914dp-h411dp-land-notnight-420dpi") public void landscape() {runActivity();}
}
