package top.qiguaideaaaa.base.win32.library;

import com.sun.jna.Library;
import com.sun.jna.Native;

public interface Shell32 extends Library {
    Shell32 INSTANCE = Native.load("shell32", Shell32.class);

    /**
     * 当前用户是否具有管理员权限
     * @return 如果非零,则为是
     */
    int IsUserAnAdmin();
}
