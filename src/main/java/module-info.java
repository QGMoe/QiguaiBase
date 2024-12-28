module QiguaiBase {
    requires com.sun.jna.platform;
    requires top.qiguaideaaaa.log.qiguailogger;
    requires com.sun.jna;
    exports top.qiguaideaaaa.base.win32.tool;
    exports top.qiguaideaaaa.base.win32.library;
    exports top.qiguaideaaaa.base.network;
    exports top.qiguaideaaaa.base.win32.cmd;
    exports top.qiguaideaaaa.base.listener;
}