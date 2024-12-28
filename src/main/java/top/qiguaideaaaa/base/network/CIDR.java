package top.qiguaideaaaa.base.network;

import java.net.Inet4Address;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.UnknownHostException;

import static top.qiguaideaaaa.base.network.IPTools.getIPType;

public interface CIDR {
    /**
     * 获取CIDR前缀长度
     * @return 一个数字,表示长度
     */
    int getPrefixLength();

    /**
     * 设置CIDR前缀商都
     * @param newLen 新的长度
     */
    void setPrefixLength(int newLen);

    /**
     * 获取CIDR类型
     * @return 一种IP类型(IPv4或IPv6)
     */
    IPTools.IPType getType();

    /**
     * 获取CIDR的IP地址
     * @return IP地址
     */
    String getHostAddress();

    /**
     * 获取该CIDR网段对应的Mask IP
     * @return 一个Mask IP的字符串
     */
    String getMask();

    /**
     * 检测该前缀长度是否是合法的
     * @param len 前缀长度
     * @param type IP类型
     * @return 是否合法
     */
    static boolean isValidPrefixLength(String len, IPTools.IPType type){
        int l;
        try{
            l = Integer.parseInt(len);
        }catch (NumberFormatException e){
            return false;
        }
        return isValidPrefixLength(l,type);
    }
    /**
     * 检测该前缀长度是否是合法的
     * @param len 前缀长度
     * @param type IP类型
     * @return 是否合法
     */
    static boolean isValidPrefixLength(int len, IPTools.IPType type){
        if(type == null) return false;
        int min = 0;
        int max = type.prefixLengthMax;
        return len>=min && len<=max;

    }

    /**
     * 检测该字符串是否是一个合法的CIDR
     * @param str 字符串
     * @return 是否是一个合法的CIDR,1表示IPv4,2表示IPv6,0表示不合法
     */
    static int isCIDR(String str){
        String[] parts = str.split("/");
        if(parts.length != 2){
            return 0;
        }
        IPTools.IPType type = getIPType(parts[0]);
        if(type == null) return 0;
        if(isValidPrefixLength(parts[1],type)){
            switch (type){
                case IPv4 -> {
                    return 1;
                }
                case IPv6 -> {
                    return 2;
                }
                default -> {
                    return 0;
                }
            }
        }
        return 0;
    }

    /**
     * 转换一个合法的字符串为CIDR对象
     * @param cidr 一个字符串的CIDR
     * @return CIDR对象
     */
    static CIDR getByString(String cidr) throws UnknownHostException {
        int type = isCIDR(cidr);
        String[] parts = cidr.split("/");
        if(type == 0) throw new IllegalArgumentException();
        if(type == 1){
            return new CIDR4((Inet4Address) InetAddress.getByName(parts[0]),Integer.parseInt(parts[1]));
        }else if(type == 2){
            return new CIDR6((Inet6Address) InetAddress.getByName(parts[0]),Integer.parseInt(parts[1]));
        }
        throw new RuntimeException();
    }
}
