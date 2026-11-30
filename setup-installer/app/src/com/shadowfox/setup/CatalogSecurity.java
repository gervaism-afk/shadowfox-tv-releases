package com.shadowfox.setup;

import java.security.*;

/** Authenticates the exact downloaded catalogue bytes before parsing. */
public final class CatalogSecurity {
    public static final int MAX_BYTES=262144;
    public static void verify(byte[] body,byte[] signature,PublicKey key)throws GeneralSecurityException {
        if(body.length==0 || body.length>MAX_BYTES || signature.length>1024)throw new SignatureException("Invalid catalogue size");
        Signature verifier=Signature.getInstance("SHA256withRSA");verifier.initVerify(key);verifier.update(body);
        if(!verifier.verify(signature))throw new SignatureException("Catalogue signature rejected");
    }
    public static void revision(long incoming,long current,boolean identical) {
        if(incoming<current || (incoming==current && !identical))throw new SecurityException("Catalogue revision rejected");
    }
    private CatalogSecurity(){}
}
