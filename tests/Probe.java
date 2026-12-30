package cn.handleonly.xperia;
import java.io.*;
public class Probe {
    public static void main(String[] args) throws Exception {
        try(InputStream s=new FileInputStream("handle.sh")){
            int code=RootTask.run(RootTask.Action.valueOf(args[0]), args[1].equals("auto"), Integer.parseInt(args[2]), System.getProperty("user.dir")+"/base.apk", s, System.out::println);
            System.exit(code);
        }
    }
}
