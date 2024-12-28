package top.qiguaideaaaa.base.listener;

import java.io.File;
import java.util.EventListener;

public interface FileNotDeletedEventListener extends EventListener {
    void onFileNotDeleted(File file);
}
