import com.shadowfox.setup.CatalogSecurity;
import java.nio.file.*;
import java.security.*;
import java.security.cert.CertificateFactory;
import java.util.*;
public class CatalogSecurityTest {
    static int count;
    interface Throwing {void run()throws Exception;}
    static void reject(Throwing r)throws Exception{try{r.run();throw new AssertionError("Accepted invalid catalogue");}catch(GeneralSecurityException|SecurityException expected){count++;}}
    public static void main(String[] args)throws Exception {
        Path root=Paths.get(args[0]);
        byte[] body=Files.readAllBytes(root.resolve("catalogue.json"));
        byte[] signature=Base64.getMimeDecoder().decode(Files.readAllBytes(root.resolve("catalogue.sig")));
        PublicKey key;
        try(java.io.InputStream in=Files.newInputStream(root.resolve("app/assets/catalogue-key.der"))){key=CertificateFactory.getInstance("X.509").generateCertificate(in).getPublicKey();}
        CatalogSecurity.verify(body,signature,key);count++;
        byte[] tampered=body.clone();tampered[tampered.length/2]^=1;
        reject(()->CatalogSecurity.verify(tampered,signature,key));
        reject(()->CatalogSecurity.verify(Arrays.copyOf(body,body.length-1),signature,key));
        reject(()->CatalogSecurity.verify(body,new byte[signature.length],key));
        KeyPairGenerator keys=KeyPairGenerator.getInstance("RSA");keys.initialize(2048);PublicKey wrong=keys.generateKeyPair().getPublic();
        reject(()->CatalogSecurity.verify(body,signature,wrong));
        reject(()->CatalogSecurity.verify(new byte[CatalogSecurity.MAX_BYTES+1],signature,key));
        reject(()->CatalogSecurity.verify(new byte[0],signature,key));
        CatalogSecurity.revision(1,1,true);count++;
        CatalogSecurity.revision(2,1,false);count++;
        reject(()->CatalogSecurity.revision(1,2,true));
        reject(()->CatalogSecurity.revision(2,2,false));
        System.out.println(count+" catalogue signature/revision assertions passed");
    }
}
