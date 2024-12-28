package top.qiguaideaaaa.base.network;

import java.math.BigInteger;
import java.net.Inet6Address;

import static top.qiguaideaaaa.base.network.IPTools.IPType.IPv6;
public class CIDR6 implements CIDR{
    protected int prefixLength = IPv6.prefixLengthMax;
    protected final Inet6Address address;
    public CIDR6(Inet6Address address, int prefixLength) {
        this.address = address;
        this.setPrefixLength(prefixLength);
    }
    @Override
    public int getPrefixLength(){
        return this.prefixLength;
    }
    @Override
    public void setPrefixLength(int newLen){
        if(!CIDR.isValidPrefixLength(newLen, IPv6)) throw new IllegalArgumentException();
        this.prefixLength = newLen;
    }

    @Override
    public IPTools.IPType getType() {
        return IPv6;
    }

    @Override
    public String getMask() {
        BigInteger mask = BigInteger.ONE.shiftLeft(IPv6.prefixLengthMax).subtract(BigInteger.ONE).shiftLeft(IPv6.prefixLengthMax - prefixLength);

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 8; i++) {
            sb.append(String.format("%x", (mask.shiftRight((7 - i) * 16).and(BigInteger.valueOf(0xffff)).intValue())));
            if (i < 7) {
                sb.append(":");
            }
        }
        return sb.toString();
    }

    @Override
    public String getHostAddress() {
        return address.getHostAddress();
    }
}
