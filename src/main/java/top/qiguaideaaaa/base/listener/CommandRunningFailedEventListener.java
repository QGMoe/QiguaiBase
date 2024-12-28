package top.qiguaideaaaa.base.listener;

import java.util.EventListener;

public interface CommandRunningFailedEventListener extends EventListener {
    void onAction(String exitMsg,int exitCode);
}