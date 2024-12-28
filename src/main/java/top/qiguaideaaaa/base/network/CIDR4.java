package top.qiguaideaaaa.base.network;

import java.net.Inet4Address;

import static top.qiguaideaaaa.base.network.IPTools.IPType.IPv4;
public class CIDR4 implements CIDR{
    protected int prefixLength = IPv4.prefixLengthMax;
    protected final Inet4Address address;
    public CIDR4(Inet4Address address, int prefixLength) {
        this.address = address;
        this.setPrefixLength(prefixLength);
    }
    @Override
    public int getPrefixLength(){
        return this.prefixLength;
    }
    @Override
    public void setPrefixLength(int newLen){
        if(!CIDR.isValidPrefixLength(newLen, IPv4)) throw new IllegalArgumentException();
        this.prefixLength = newLen;
    }

    @Override
    public IPTools.IPType getType() {
        return IPv4;
    }

    @Override
    public String getMask() {
        int mask = 0xffffffff << (32 - prefixLength);

        int octet1 = (mask >>> 24) & 0xff;
        int octet2 = (mask >>> 16) & 0xff;
        int octet3 = (mask >>> 8) & 0xff;
        int octet4 = mask & 0xff;

        return octet1 + "." + octet2 + "." + octet3 + "." + octet4;
    }

    @Override
    public String getHostAddress() {
        return address.getHostAddress();
    }
}
