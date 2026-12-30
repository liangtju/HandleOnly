package cn.handleonly.xperia;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

/** Single, closed set of actions. Caller supplies only the signed application asset. */
final class RootTask {
    enum Action { STATUS, HIDE, SHOW, PREVIEW, APPLY, RESET }
    interface Output { void line(String line); }
    static int run(Action op, boolean auto, int height, String apk, InputStream asset, Output out) throws Exception {
        String key;
        switch (op) {
            case HIDE: key="hide"; break;
            case SHOW: key="show"; break;
            case PREVIEW: key="preview"; break;
            case APPLY: key="apply"; break;
            case RESET: key="reset"; break;
            default: key="status";
        }
        ByteArrayOutputStream script=new ByteArrayOutputStream();
        script.write(("MODE="+key+"\nSTYLE="+(auto?"auto":"manual")+"\n").getBytes(StandardCharsets.UTF_8));
        if (op==Action.PREVIEW || op==Action.APPLY) {
            if(height<0 || height>23 || !apk.matches("/[a-zA-Z0-9_=./+~@-]+/base[.]apk"))
                throw new IllegalArgumentException("Unexpected APK location or height");
            script.write(("DP="+height+"\nAPK='"+apk+"'\n").getBytes(StandardCharsets.UTF_8));
        }
        byte[] buffer=new byte[2048];
        int n;
        while ((n=asset.read(buffer))!=-1) script.write(buffer,0,n);
        Process p = new ProcessBuilder("su","-c","/system/bin/sh -s").redirectErrorStream(true).start();
        Thread pump = new Thread(() -> {
            try (BufferedReader r=new BufferedReader(new InputStreamReader(p.getInputStream(),StandardCharsets.UTF_8))) {
                String row;
                while ((row=r.readLine())!=null) out.line(row);
            } catch (IOException ignored) { }
        },"HandleOnly-read");
        pump.setDaemon(true);
        pump.start();
        Thread send = new Thread(() -> {
            try (OutputStream stream=p.getOutputStream()) { script.writeTo(stream); stream.flush(); }
            catch (IOException ignored) { }
        },"HandleOnly-write");
        send.setDaemon(true);
        send.start();
        if (!p.waitFor(95,TimeUnit.SECONDS)) {
            p.destroy();
            out.line("TIMEOUT • 等待授权或系统响应超时，请检查当前导航模式。");
            return 124;
        }
        pump.join(2000);
        return p.exitValue();
    }
}
