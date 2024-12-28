package top.qiguaideaaaa.base.win32.cmd;

import top.qiguaideaaaa.base.listener.CommandRunningFailedEventListener;
import top.qiguaideaaaa.base.listener.FileNotDeletedEventListener;
import top.qiguaideaaaa.log.LogLevel;
import top.qiguaideaaaa.log.factory.LoggerFactory;
import top.qiguaideaaaa.log.logger.Logger;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 *
 * 运行命令行命令的工具类
 */
public class CommandRunner {
    private static final String LOG_NAME = "CMD";
    private static final Logger logger = LoggerFactory.getLogger(LOG_NAME);
    private final String command;
    private StringBuilder result = new StringBuilder();
    private boolean succeeded = false;
    private int exitCode;
    private int waitTime = 0;
    private LogLevel recordLogLevel = LogLevel.DEBUG;
    private boolean useTempFile = true;
    /*
     * Listener
     */
    private final List<FileNotDeletedEventListener> fileNotDeletedEventListeners = new ArrayList<>();
    private final List<CommandRunningFailedEventListener> commandRunningFailedEventListeners = new ArrayList<>();
    public void addFileNotDeletedEventListener(FileNotDeletedEventListener listener){
        if(listener == null) return;
        fileNotDeletedEventListeners.add(listener);
    }
    public void addCommandRunningFailedEventListener(CommandRunningFailedEventListener listener){
        if(listener == null) return;
        commandRunningFailedEventListeners.add(listener);
    }
    /*
     * 方法
     */
    public CommandRunner(String command){
        this.command = command;
    }
    /*
     * Setter
     */
    /**
     * 设置等待运行结束的时间
     * @param waitTime 大于0的时间，单位毫秒
     */
    public void setWaitTime(int waitTime){
        if(waitTime<1) return;
        this.waitTime = waitTime;
    }

    /**
     * 设置是否使用缓存文件加快命令执行速度
     * @param useTempFile 是否使用
     */
    public void useTempFile(boolean useTempFile) {
        this.useTempFile = useTempFile;
    }

    /**
     * 设置运行程序的日志记录等级,影响Command的记录和结果的记录
     * @param level 日志等级,默认Debug
     */
    public void setRecordLogLevel(LogLevel level){
        if(level == null) return;
        recordLogLevel = level;
    }
    /*
     * 方法
     */
    private File createTempFile() throws IOException {
        int tryTimes = 10;
        File tmpFile;
        while (tryTimes-->0){
            tmpFile = new File("commandTemp"+(int)(Math.random()*100000)+".tmp");
            if(!tmpFile.exists()){
                tmpFile.createNewFile();
                return tmpFile;
            }
        }
        throw new IOException("Couldn't create temp file");
    }
    private void runWithTempFile(File tmpFile) throws IOException, InterruptedException {
        ProcessBuilder pb = new ProcessBuilder().command("cmd.exe", "/c", command).inheritIO();
        pb.redirectErrorStream(true);
        pb.redirectOutput(tmpFile);
        Process process = pb.start();
        if(waitTime<1){
            exitCode = process.waitFor();
        }else{
            if(!process.waitFor(waitTime, TimeUnit.MILLISECONDS)){
                exitCode = -1;
                logger.warn("Running task out of time");
                process.destroyForcibly().waitFor();
                process.waitFor(10000,TimeUnit.MILLISECONDS);
                return;
            }
            exitCode = process.exitValue();
        }
        process.destroy();
    }
    private InputStream runDirectly() throws IOException, InterruptedException {
        Runtime runtime = Runtime.getRuntime();
        Process process = runtime.exec("cmd.exe"+ "/c"+ command);
        InputStream stream = process.getInputStream();
        if(waitTime<1){
            exitCode=process.waitFor();
        }else{
            if(!process.waitFor(waitTime, TimeUnit.MILLISECONDS)){
                exitCode = -1;
                logger.warn("Running task out of time");
                process.destroyForcibly().waitFor();
                process.waitFor(10000,TimeUnit.MILLISECONDS);
                return stream;
            }
            exitCode = process.waitFor();
        }
        process.destroy();
        return stream;
    }
    public boolean run(){
        result = new StringBuilder();
        BufferedReader br = null;
        boolean fileCreated = false;
        try {
            logger.log("Running command %s",recordLogLevel,this.command);
            File tmpFile = null;
            try{
                if(useTempFile){
                    tmpFile = createTempFile();
                    fileCreated = true;
                }
            }catch (Exception e){
                logger.warn("can't create temp file, use default runner",e);
            }finally {
                if(fileCreated){
                    this.runWithTempFile(tmpFile);
                    br= new BufferedReader(new InputStreamReader(new FileInputStream(tmpFile)));
                }else{
                    br = new BufferedReader(new InputStreamReader(this.runDirectly()));
                }
            }
            String line;
            while((line = br.readLine()) != null) {
                result.append(line).append("\n");
            }
            br.close();
            br = null;
            if(fileCreated){
                boolean removed = false;
                try{
                    removed = tmpFile.delete();
                }catch (Exception e){
                    logger.warn("can't delete temp file %s because:",e,tmpFile.getAbsolutePath());
                }finally {
                    if(!removed){
                        for(FileNotDeletedEventListener listener:fileNotDeletedEventListeners){
                            listener.onFileNotDeleted(tmpFile);
                        }
                    }
                }
            }

            this.succeeded = (exitCode == 0);
        } catch (Exception e) {
            logger.warn("Running command failed",e);
            this.succeeded = false;
            this.exitCode = -1;
        } finally {
            if(br != null) {
                try {
                    br.close();
                } catch (IOException e) {
                    logger.warn("Close BufferedReader failed",e);
                }
            }
            if(succeeded){
                logger.log(this.result.toString(),recordLogLevel);
            }else{
                logger.warn("Running command failed. exit_code:%d \nresult:%s",exitCode,this.result.toString());
                for(CommandRunningFailedEventListener listener:commandRunningFailedEventListeners){
                    listener.onAction(result.toString(),exitCode);
                }
            }
        }
        return this.succeeded;
    }

    /*
     * Getter
     */
    public String getResult(){
        return this.result.toString();
    }
    public int getWaitTime() {
        return waitTime;
    }
    public String getCommand() {
        return command;
    }
    public LogLevel getRecordLogLevel() {
        return recordLogLevel;
    }
    public boolean isSucceeded(){
        return this.succeeded;
    }
    public int getExitCode(){
        return this.exitCode;
    }
    public boolean isUseTempFile() {
        return useTempFile;
    }

    @Override
    public String toString() {
        return this.getCommand();
    }


}