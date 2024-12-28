package top.qiguaideaaaa.base.network;

import top.qiguaideaaaa.base.LoggerManager;
import top.qiguaideaaaa.log.logger.Logger;

import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Date;

public final class PingTool {
    public static final int TIMEOUT = 3000;
    private final InetAddress address;
    private final Logger logger;
    private Exception exceptionGot;
    public PingTool(String host) throws UnknownHostException {
        address =InetAddress.getByName(host);
        logger = LoggerManager.getLogger("Ping:"+host);
    }
    public long run() throws Exception {
        return this.multiRun(1);
    }
    public long multiRun(int times) throws Exception {
        Thread[] threads = new Thread[times];
        RunnablePing[] pings = new RunnablePing[times];
        for(int i =0;i<times;i++){
            pings[i] = new RunnablePing();
            threads[i] = new Thread(pings[i]);
            threads[i].start();
        }
        long minLag = Long.MAX_VALUE;
        exceptionGot = new Exception();
        for (int i=0;i<times;i++){
            try {
                threads[i].join();
                minLag = Math.min(pings[i].getLag(),minLag);
                if(exceptionGot != null && minLag == Long.MAX_VALUE && pings[i].getException() != null){
                    exceptionGot = pings[i].getException();
                }else if(pings[i].getException() == null){
                    exceptionGot = null;
                }
            } catch (InterruptedException e) {
                logger.error(e);
            }
        }
        if(minLag == Long.MAX_VALUE && exceptionGot != null){
            throw exceptionGot;
        }
        return (minLag == Long.MAX_VALUE)?-1:minLag;
    }

    private class RunnablePing implements Runnable{
        private long lag = Long.MAX_VALUE;
        private Exception exceptionGot;

        @Override
        public void run() {
            long start = new Date().getTime();
            try {
                if(address.isReachable(TIMEOUT)){
                    long end = new Date().getTime();
                    lag = end - start;
                    return;
                }
            }catch (IOException e) {
                exceptionGot = e;
                lag = Long.MAX_VALUE;
                return;
            }
            lag = Long.MAX_VALUE;
        }
        public long getLag(){
            return lag;
        }
        public Exception getException(){
            return this.exceptionGot;
        }
    }
}
