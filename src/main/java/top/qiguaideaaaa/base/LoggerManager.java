package top.qiguaideaaaa.base;

import top.qiguaideaaaa.log.LogLevel;
import top.qiguaideaaaa.log.factory.LoggerFactory;
import top.qiguaideaaaa.log.logger.Logger;
import top.qiguaideaaaa.log.logger.redirect.RedirectPrefixLogger;
import top.qiguaideaaaa.log.prefix.LogPrefix;
import top.qiguaideaaaa.log.prefix.SystemLogPrefix;

public final class LoggerManager {
    public static final String SYSTEM_NAME = "Core";
    private static final Logger logger = LoggerFactory.getLogger(SYSTEM_NAME);
    private static final SystemLogPrefix systemLogPrefix;
    static {
        LogPrefix prefix = logger.getLogPrefix();
        if(prefix instanceof SystemLogPrefix)systemLogPrefix = (SystemLogPrefix) prefix;
        else systemLogPrefix = new SystemLogPrefix(SYSTEM_NAME);

    }
    private LoggerManager(){}
    public static Logger getLogger(String subSystem){
        return new RedirectPrefixLogger(logger,systemLogPrefix.getSubSystemPrefix(subSystem));
    }
    public static Logger getLogger(){
        return logger;
    }
}
