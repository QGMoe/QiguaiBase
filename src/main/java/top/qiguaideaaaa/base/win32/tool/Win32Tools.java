package top.qiguaideaaaa.base.win32.tool;

import com.sun.jna.platform.win32.Kernel32;
import com.sun.jna.platform.win32.WinNT;

public final class Win32Tools {
    /**
     * 获取互斥体
     * @param mutexName 互斥体名称
     * @return 如果成功,返回Handle.否则返回null
     */
    public static WinNT.HANDLE getMutex(final String mutexName){
        WinNT.HANDLE mutex = Kernel32.INSTANCE.CreateMutex(null, true, mutexName);
        if (mutex == null) return null;
        int result = Kernel32.INSTANCE.WaitForSingleObject(mutex, 0);
        if(result != Kernel32.WAIT_OBJECT_0) return null;
        return mutex;
    }
}
