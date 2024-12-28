package top.qiguaideaaaa.base.network;

import java.util.regex.Pattern;

public final class IPTools {
    private IPTools(){}
    private static final String IPv4_REGEX =
            "^((25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}" +
                    "(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$";
    private static final String IPv6_REGEX =
            "^(?:[\\da-fA-F]{1,4}:){7}[\\da-fA-F]{1,4}$|" +
                    "^([\\da-fA-F]{1,4}:){1,7}:$|" +
                    "^:((:[\\da-fA-F]{1,4}){1,7})$|" +
                    "^([\\da-fA-F]{1,4}:){1,6}:[\\da-fA-F]{1,4}$|" +
                    "^([\\da-fA-F]{1,4}:){1,5}(:[\\da-fA-F]{1,4}){1,2}$|" +
                    "^([\\da-fA-F]{1,4}:){1,4}(:[\\da-fA-F]{1,4}){1,3}$|" +
                    "^([\\da-fA-F]{1,4}:){1,3}(:[\\da-fA-F]{1,4}){1,4}$|" +
                    "^([\\da-fA-F]{1,4}:){1,2}(:[\\da-fA-F]{1,4}){1,5}$|" +
                    "^([\\da-fA-F]{1,4}:){1}(:[\\da-fA-F]{1,4}){1,6}$|" +
                    "^:((:[\\da-fA-F]{1,4}){1,7}|:)$|" +
                    "^([\\da-fA-F]{1,4}:){1,7}:$";
    private static final Pattern IPv4_PATTERN = Pattern.compile(IPv4_REGEX),IPv6_PATTERN = Pattern.compile(IPv6_REGEX);

    /**
     * 检测该字符串是否是一个合法的IPv4地址
     * @param ip 检测的字符串
     * @return 是否合法
     */
    public static boolean isValidIPv4(String ip) {
        if (ip == null) return false;
        return IPv4_PATTERN.matcher(ip).matches();
    }
    /**
     * 检测该字符串是否是一个合法的IPv6地址
     * @param ip 检测的字符串
     * @return 是否合法
     */
    public static boolean isValidIPv6(String ip) {
        if (ip == null) return false;
        return IPv6_PATTERN.matcher(ip).matches();
    }
    /**
     * 检测该字符串是否是一个合法的IP地址
     * @param ip 检测的字符串
     * @return 是否合法
     */
    public static boolean isValidIP(String ip){
        return isValidIPv4(ip) || isValidIPv6(ip);
    }
    /**
     * 获取该字符串对应IP地址的IP类型
     * @param ip 需要检测的字符串
     * @return 若该字符串为一个合法的IP地址,则返回对应的类型.否则返回NULL
     */
    public static IPType getIPType(String ip){
        if(isValidIPv4(ip)) return IPType.IPv4;
        if(isValidIPv6(ip)) return IPType.IPv6;
        return null;
    }
    public enum IPType{
        IPv4(32),IPv6(128);
        public final int prefixLengthMax;
        IPType(int length){
            this.prefixLengthMax = length;
        }
    }
}
