package com.shadowfox.setup;
import java.security.MessageDigest;
import java.util.Locale;

public final class SignerPolicy {
    public static String digest(byte[][] modern,byte[][] legacy)throws Exception {
        byte[][] certificates=modern!=null && modern.length>0?modern:legacy;
        if(certificates==null || certificates.length!=1 || certificates[0]==null || certificates[0].length==0)
            throw new SecurityException("Cannot verify app signer.");
        StringBuilder value=new StringBuilder();
        for(byte b:MessageDigest.getInstance("SHA-256").digest(certificates[0]))value.append(String.format(Locale.ROOT,"%02x",b&255));
        return value.toString();
    }
    private SignerPolicy(){}
}
