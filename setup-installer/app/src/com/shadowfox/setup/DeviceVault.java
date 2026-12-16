package com.shadowfox.setup;
import android.content.*;
import android.security.keystore.*;
import android.util.Base64;
import java.security.KeyStore;
import javax.crypto.*;
import javax.crypto.spec.GCMParameterSpec;
final class DeviceVault {
    private static final String ALIAS="autosetup-device";
    private final SharedPreferences prefs;
    DeviceVault(Context context){prefs=context.getSharedPreferences("activation",0);}
    private SecretKey key()throws Exception{
        KeyStore ks=KeyStore.getInstance("AndroidKeyStore");ks.load(null);
        if(ks.containsAlias(ALIAS))return (SecretKey)ks.getKey(ALIAS,null);
        KeyGenerator gen=KeyGenerator.getInstance("AES","AndroidKeyStore");
        gen.init(new KeyGenParameterSpec.Builder(ALIAS,KeyProperties.PURPOSE_ENCRYPT|KeyProperties.PURPOSE_DECRYPT)
          .setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build());
        return gen.generateKey();
    }
    void save(String token)throws Exception{
        Cipher c=Cipher.getInstance("AES/GCM/NoPadding");
        c.init(Cipher.ENCRYPT_MODE,key());
        byte[] encrypted=c.doFinal(token.getBytes("UTF-8"));
        if(!prefs.edit().remove("approved").putString("nonce",Base64.encodeToString(c.getIV(),2)).putString("data",Base64.encodeToString(encrypted,2)).commit())throw new java.io.IOException();
    }
    String read()throws Exception{
        if(!prefs.contains("data"))return null;
        Cipher c=Cipher.getInstance("AES/GCM/NoPadding");
        c.init(Cipher.DECRYPT_MODE,key(),new GCMParameterSpec(128,Base64.decode(prefs.getString("nonce",""),2)));
        return new String(c.doFinal(Base64.decode(prefs.getString("data",""),2)),"UTF-8");
    }
    void approve(AssignedBatch batch){prefs.edit().putStringSet("approved",batch.snapshot()).apply();}
    AssignedBatch approved(){
        java.util.Set<String> saved=prefs.getStringSet("approved",null);
        return saved==null?null:new AssignedBatch(new java.util.ArrayList<>(saved));
    }
    boolean clear(){return prefs.edit().clear().commit();}
}
