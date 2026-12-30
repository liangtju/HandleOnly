package cn.handleonly.xperia;

import android.app.*;
import android.content.*;
import android.content.res.Configuration;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.lang.ref.WeakReference;
import static cn.handleonly.xperia.RootTask.Action;

public final class MainActivity extends Activity {
    // Only the main thread writes these fields. Activity recreation does not start a second task.
    private static final Handler main=new Handler(Looper.getMainLooper());
    private static WeakReference<MainActivity> screen=new WeakReference<>(null);
    private static boolean busy, autoRefresh=true, warning;
    private static String title="尚未查询", hint="点查询可读取手势条颜色和导航模式。", log="";
    private static int state=0; // 0 unknown, 1 transparent, 2 stock
    private TextView heading, caption, details;
    private Button hide,restore,query,copy;
    private Switch auto;
    private Button barTab,heightTab,preview,apply,reset;
    private LinearLayout visualControls,heightControls;
    private SeekBar slider;
    private TextView amount,measure,trialHint;
    private static boolean heightPage=false;
    private static int selected=16, trial=-1;
    private static long deadline=0;
    private final Runnable tick=new Runnable(){
        @Override public void run(){
            if(screen.get()!=MainActivity.this)return;
            reportInsets();
            if(busy&&deadline>0){
                long left=Math.max(0,(deadline-SystemClock.elapsedRealtime()+999)/1000);
                heading.setText(left>0?"试用中 · "+left+" 秒":"正在恢复高度");
            }
            if(busy)main.postDelayed(this,500);
        }
    };
    private void reportInsets(){
        WindowInsets i=getWindow().getDecorView().getRootWindowInsets();
        if(i==null||measure==null)return;
        int px=i.getInsets(WindowInsets.Type.navigationBars()).bottom;
        float d=getResources().getDisplayMetrics().density;
        String msg="本页实际底部留白  "+Math.round(px/d)+" dp  ·  "+px+" px";
        if(!measure.getText().toString().equals(msg))measure.setText(msg);
    }
    private void showAmount(){
        amount.setText("目标高度   "+selected+" dp");
        trialHint.setText(trial==selected?"已试用并恢复。确认画面和手势正常后再应用。":"请先试用当前数值。试用期间请勿关闭应用。");
        apply.setEnabled(!busy&&trial==selected);
        apply.setAlpha(apply.isEnabled()?1f:.42f);
    }
    private void pageStyle(){
        visualControls.setVisibility(heightPage?View.GONE:View.VISIBLE);
        heightControls.setVisibility(heightPage?View.VISIBLE:View.GONE);
        picture.setVisibility(heightPage?View.GONE:View.VISIBLE);
        barTab.setTextColor(heightPage?sub:accent);heightTab.setTextColor(heightPage?accent:sub);
        barTab.setBackground(shape(heightPage?Color.TRANSPARENT:soft,13));
        heightTab.setBackground(shape(heightPage?soft:Color.TRANSPARENT,13));
        reportInsets();
    }
    private BarPicture picture;
    private ProgressBar progress;
    private boolean dark;
    private int page, card, ink, sub, accent, onAccent, soft;
    private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    private LinearLayout.LayoutParams lp(int w,int h){return new LinearLayout.LayoutParams(w,h);}
    private void append(LinearLayout box,View view,int gap){
        LinearLayout.LayoutParams p=lp(-1,-2); p.topMargin=dp(gap); box.addView(view,p);
    }
    private LinearLayout stack(int direction){
        LinearLayout v=new LinearLayout(this);v.setOrientation(direction);v.setGravity(Gravity.CENTER_VERTICAL);return v;
    }
    private TextView text(String s,float size,int color,boolean medium){
        TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);
        t.setIncludeFontPadding(false);t.setLineSpacing(dp(2),1.07f);
        if(medium)t.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL)); return t;
    }
    private GradientDrawable shape(int color,int radius){
        GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;
    }
    private Button button(String s,int fill,int fg){
        Button b=new Button(this);b.setText(s);b.setTextColor(fg);b.setTextSize(16);
        b.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
        b.setBackground(new RippleDrawable(ColorStateList.valueOf(0x25000000),shape(fill,16),null));
        b.setStateListAnimator(null);b.setPadding(dp(10),dp(12),dp(10),dp(12));b.setMinHeight(dp(52));
        b.setMinimumWidth(0);b.setMinWidth(0); b.setFilterTouchesWhenObscured(true);return b;
    }
    @Override protected void onCreate(Bundle saved){
        super.onCreate(saved);
        dark=(getResources().getConfiguration().uiMode&Configuration.UI_MODE_NIGHT_MASK)==Configuration.UI_MODE_NIGHT_YES;
        page=dark?0xff101918:0xfff3f6f8; card=dark?0xff1c2928:0xffffffff;
        ink=dark?0xffe5f2ee:0xff152926;sub=dark?0xffb6cac5:0xff516761;
        accent=dark?0xff83e7c9:0xff086957;onAccent=dark?0xff01382e:0xffffffff;soft=dark?0xff25423e:0xffdcefe9;
        // Day/night themes provide system bar colors. The decor is not guaranteed
        // to exist until setContentView has installed it on Android 14.
        ScrollView scroll=new ScrollView(this);scroll.setBackgroundColor(page);scroll.setFillViewport(true);
        LinearLayout box=stack(LinearLayout.VERTICAL);box.setGravity(Gravity.TOP);box.setPadding(dp(20),dp(24),dp(20),dp(30));
        scroll.addView(box,new ScrollView.LayoutParams(-1,-2));setContentView(scroll);
        LinearLayout top=stack(LinearLayout.HORIZONTAL);
        top.addView(text("手势条开关",25,ink,true),lp(0,-2,1));
        top.addView(text("v0.5.1",13,sub,false));append(box,top,0);
        append(box,text(Build.MODEL+"   /   Android "+Build.VERSION.RELEASE,13,sub,false),5);
        LinearLayout tabs=stack(LinearLayout.HORIZONTAL);
        barTab=button("小白条",soft,accent);heightTab=button("底栏高度",soft,accent);
        barTab.setOnClickListener(v->{heightPage=false;pageStyle();});
        heightTab.setOnClickListener(v->{heightPage=true;pageStyle();});
        tabs.addView(barTab,lp(0,-2,1));tabs.addView(heightTab,lp(0,-2,1));append(box,tabs,14);
        LinearLayout panel=stack(LinearLayout.VERTICAL);panel.setBackground(shape(card,24));
        panel.setPadding(dp(18),dp(16),dp(18),dp(18));
        picture=new BarPicture();panel.addView(picture,lp(-1,dp(96)));
        heading=text("",21,ink,true);heading.setGravity(Gravity.CENTER);append(panel,heading,8);
        caption=text("",14,sub,false);caption.setGravity(Gravity.CENTER);append(panel,caption,7);
        progress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);
        progress.setIndeterminate(true);panel.addView(progress,lp(-1,dp(9)));
        query=button("查询状态",soft,accent);query.setTextSize(14);query.setMinHeight(dp(46));
        query.setOnClickListener(v->go(Action.STATUS));append(panel,query,9);append(box,panel,18);
        visualControls=stack(LinearLayout.VERTICAL);append(box,visualControls,0);
        LinearLayout buttons=stack(LinearLayout.HORIZONTAL);
        hide=button("隐藏小白条",accent,onAccent); restore=button("恢复显示",card,accent);
        hide.setOnClickListener(v->go(Action.HIDE));restore.setOnClickListener(v->go(Action.SHOW));
        buttons.addView(hide,lp(0,-2,1));buttons.addView(new Space(this),lp(dp(10),1));buttons.addView(restore,lp(0,-2,1));
        append(visualControls,buttons,14);
        auto=new Switch(this);auto.setText("自动刷新导航栏");auto.setTextSize(16);auto.setTextColor(ink);
        auto.setChecked(autoRefresh);auto.setMinimumHeight(dp(50));auto.setSaveEnabled(false);
        auto.setOnCheckedChangeListener((v,on)->{autoRefresh=on;render();});append(visualControls,auto,9);
        details=text("",13,sub,false);append(visualControls,details,0);
        heightControls=stack(LinearLayout.VERTICAL);append(box,heightControls,15);
        LinearLayout hcard=stack(LinearLayout.VERTICAL);
        hcard.setBackground(shape(card,20));hcard.setPadding(dp(16),dp(16),dp(16),dp(12));
        amount=text("",19,ink,true);append(hcard,amount,0);
        measure=text("正在读取本页底部留白…",14,accent,false);append(hcard,measure,6);
        slider=new SeekBar(this);slider.setMax(23);slider.setProgress(selected);slider.setSaveEnabled(false);
        slider.setContentDescription("底栏目标高度，单位 dp");hcard.addView(slider,lp(-1,dp(48)));
        LinearLayout legend=stack(LinearLayout.HORIZONTAL);
        legend.addView(text("0 dp",12,sub,false),lp(0,-2,1));
        legend.addView(text("23 dp    /    默认 24 dp",12,sub,false));append(hcard,legend,0);
        append(heightControls,hcard,0);
        trialHint=text("",13,sub,false);append(heightControls,trialHint,12);
        LinearLayout actions=stack(LinearLayout.HORIZONTAL);
        preview=button("试用 20 秒",accent,onAccent);apply=button("应用高度",soft,accent);
        preview.setOnClickListener(v->go(Action.PREVIEW));apply.setOnClickListener(v->go(Action.APPLY));
        actions.addView(preview,lp(0,-2,1));actions.addView(new Space(this),lp(dp(10),1));actions.addView(apply,lp(0,-2,1));append(heightControls,actions,10);
        reset=button("恢复默认高度",card,accent);reset.setOnClickListener(v->go(Action.RESET));append(heightControls,reset,9);
        append(heightControls,text("实验功能 · 同时调整横竖屏留白。过低时可能遮挡按钮或影响键盘。切换导航模式、恢复小白条或卸载前，先恢复默认高度。",13,sub,false),10);
        slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onProgressChanged(SeekBar b,int value,boolean user){if(user&&!busy){selected=value;showAmount();}}
            public void onStartTrackingTouch(SeekBar b){}
            public void onStopTrackingTouch(SeekBar b){}
        });
        scroll.addOnLayoutChangeListener((v,x,y,r,b,ox,oy,or,ob)->reportInsets());
        View line=new View(this);line.setBackgroundColor(dark?0xff354542:0xffdae3e1);
        LinearLayout.LayoutParams gap=lp(-1,dp(1));gap.topMargin=dp(18);box.addView(line,gap);
        append(box,text("仅在操作时申请 Root。重启后可能需要重新隐藏，卸载前请先恢复显示。",13,sub,false),15);
        copy=button("查看运行记录",Color.TRANSPARENT,accent);copy.setTextSize(14);
        copy.setOnClickListener(v->showLog());append(box,copy,4);
        screen=new WeakReference<>(this);render();scroll.post(this::reportInsets);
    }
    private LinearLayout.LayoutParams lp(int w,int h,float weight){return new LinearLayout.LayoutParams(w,h,weight);}
    private void showLog(){
        final String lines=log;
        AlertDialog dlg=new AlertDialog.Builder(this).setTitle("本次运行记录")
          .setMessage(lines).setPositiveButton("关闭",null).setNeutralButton("复制",(d,i)->{
            ClipboardManager c=getSystemService(ClipboardManager.class);c.setPrimaryClip(ClipData.newPlainText("HandleOnly",lines));
          }).create();
        dlg.show();
        TextView t=dlg.findViewById(android.R.id.message);if(t!=null){t.setTextSize(13);t.setTextIsSelectable(true);}
    }
    @Override protected void onDestroy(){main.removeCallbacks(tick);if(screen.get()==this)screen.clear();super.onDestroy();}
    private static void update(){MainActivity a=screen.get();if(a!=null)a.render();}
    private void render(){
        if(busy)getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        else getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        for(View v:new View[]{hide,restore,query,auto,slider,preview,reset,barTab,heightTab}){v.setEnabled(!busy);v.setAlpha(busy?.52f:1f);}
        pageStyle();showAmount();main.removeCallbacks(tick);if(busy)main.post(tick);
        progress.setVisibility(busy?View.VISIBLE:View.INVISIBLE);copy.setVisibility(log.isEmpty()?View.GONE:View.VISIBLE);
        heading.setText(title);caption.setText(hint);picture.invalidate();
        heading.setTextColor(warning?(dark?0xffffca83:0xff98520b):ink);
        details.setText(autoRefresh?"短暂切换到三键，再回到原手势导航。操作期间请保持屏幕解锁。":"仅修改颜色。请在系统导航中手动切至三键，再切回手势导航。");
    }
    private void go(Action act){
        if(busy)return;
        if(!Build.MODEL.equals("XQ-CT72") || Build.VERSION.SDK_INT!=34 || !Build.DISPLAY.matches("64\\.2\\.F\\.2\\.233( .*)?")){
            warning=true;title="设备或固件不匹配";hint="仅适配 XQ-CT72 国行 64.2.F.2.233。未申请 Root。";
            log=Build.MODEL+" • "+Build.DISPLAY;state=0;render();return;
        }
        if(act==Action.APPLY&&trial!=selected)return;
        if(act==Action.PREVIEW||act==Action.RESET||act==Action.APPLY)trial=-1;
        final int target=selected;
        final boolean useAuto=autoRefresh;
        final Context context=getApplicationContext();
        busy=true;warning=false;log="";state=0;title="等待 Root 授权";hint="如弹出授权请求，请核对应用名称。";render();
        new Thread(()->{
            int result;
            try(InputStream script=context.getAssets().open("handle.sh")){
                result=RootTask.run(act,useAuto,target,context.getApplicationInfo().sourceDir,script,row->main.post(()->output(row)));
            }catch(Exception e){
                String why=e.getClass().getSimpleName()+" "+e.getMessage();
                main.post(()->output(why));result=-1;
            }
            final int code=result;main.post(()->finishRun(act,code));
        },"HandleOnly-command").start();
    }
    private static void output(String line){
        if(log.length()<24000)log+=line+"\n";
        if(line.startsWith("HandleOnly ")){title="正在检查系统";hint="读取导航模式和两种颜色。";}
        if(line.startsWith("HEIGHT_PREVIEW ")){
            deadline=SystemClock.elapsedRealtime()+20000;
            hint="请观察本页实际留白，等待自动恢复。";
        }
        if(line.startsWith("正在刷新")){title="正在刷新导航栏";hint="请等待手势导航恢复。";}
        if(line.startsWith("已确认三键")){title="正在返回手势导航";hint="请稍候，应用将自动核对结果。";}
        update();
    }
    private static void finishRun(Action act,int code){
        busy=false;warning=false;deadline=0;
        boolean started=log.contains("HandleOnly 0.5");
        boolean checked=act==Action.STATUS?log.contains("颜色状态 "):log.contains("完成 •");
        int ix=log.lastIndexOf("颜色状态 ");
        String last=ix<0?"":log.substring(ix);
        state=last.startsWith("颜色状态 hidden")?1:last.startsWith("颜色状态 stock")?2:0;
        if(log.contains("HEIGHT_UNVERIFIED")){
            warning=true;title="请恢复默认高度";hint="未能确认回退结果，请点击恢复默认高度并核对记录。";
        }else if(code==0&&act==Action.PREVIEW&&log.contains("HEIGHT_TRIAL_OK")){
            title="试用结束";hint="已核对原高度。若试用时留白没变，请勿应用。";trial=selected;
        }else if(code==0&&act==Action.APPLY&&log.contains("HEIGHT_SET ")){
            title="高度已设为 "+selected+" dp";hint="横竖屏资源已核对。请检查本页实际留白和键盘。";
        }else if(code==0&&act==Action.RESET&&log.contains("HEIGHT_OFF")){
            title="已停用高度调整";hint="原有小白条颜色设置保持不变。";
        }else if(log.contains("NAV_UNVERIFIED")){
            warning=true;title="请检查导航方式";hint="打开系统设置，搜索“系统导航”，手动选回手势导航。";
        }else if(code==124){
            warning=true;title="操作超时";hint="请先确认手机已回到手势导航，再查询状态。";
        }else if(!started){
            warning=true;title="未能启动操作";hint="请确认临时 Root 有效，并在管理器中允许“手势条开关”使用 Root。";
        }else if(log.contains("MANUAL •")){
            warning=true;title="请手动刷新导航栏";hint="颜色已修改。在系统导航中切至三键，再切回手势导航。";
        }else if(code!=0||!checked){
            warning=true;state=0;title="操作未完成";hint="请查看运行记录，再查询当前状态。";
            for(String row:log.split("\n"))if(row.startsWith("STOP • "))hint=row.substring(7);
        }else if(act==Action.STATUS){
            title=state==1?"已设为透明":state==2?"使用原厂颜色":"检测到其他颜色";
            hint=log.contains("navigation_mode=2\n")?"当前为手势导航。此处显示系统资源值。":"当前未检测到手势导航。";
        }else{
            title=state==1?"已设为透明":"已恢复原色";hint="已回到手势导航，请确认屏幕底部的实际效果。";
        }
        if(act==Action.STATUS&&code==0&&heightPage){
            title=log.contains("HEIGHT_ACTIVE")?"已启用高度调整":"未启用高度调整";
            for(String row:log.split("\n"))if(row.startsWith("HEIGHT portrait=")){
                String[] v=row.split(" ");
                if(v.length>=3)hint=("竖屏 "+v[1].substring(9)+"   横屏 "+v[2].substring(10)).replace(".0dip"," dp");
            }
        }
        log+="退出码 "+code+"\n";update();
    }
    private final class BarPicture extends View {
        final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        BarPicture(){super(MainActivity.this);setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
        @Override protected void onDraw(Canvas c){
            float width=getWidth(),height=getHeight();
            float s=Math.min(width/260f,height/96f);
            c.save();c.translate(width*.5f,height*.5f);c.scale(s,s);
            paint.setStyle(Paint.Style.FILL);
            paint.setShader(new LinearGradient(-116,-44,109,42,0xff073e44,0xff12816a,Shader.TileMode.CLAMP));
            c.drawRoundRect(-114,-41,114,41,20,20,paint);paint.setShader(null);
            Path path=new Path();path.moveTo(-114,3);path.cubicTo(-60,-60,5,63,114,-17);
            path.lineTo(114,9);path.cubicTo(30,71,-50,-36,-114,21);path.close();
            paint.setColor(0x325ef7bd);c.drawPath(path,paint);
            paint.setColor(0xffecfff7);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(3.5f);paint.setStrokeCap(Paint.Cap.ROUND);
            c.drawLine(0,5,0,-17,paint);c.drawLine(-9,-8,0,-17,paint);c.drawLine(9,-8,0,-17,paint);
            if(state!=1){
                paint.setColor(state==2?Color.WHITE:0x95ffffff);paint.setStrokeWidth(4.6f);
                if(state==0){for(int x=-32;x<=28;x+=12)c.drawLine(x,29,x+5,29,paint);}
                else c.drawLine(-34,29,34,29,paint);
            }
            c.restore();
        }
    }
}
