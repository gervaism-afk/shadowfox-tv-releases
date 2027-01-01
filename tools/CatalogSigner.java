import java.nio.file.*;
import java.security.*;
import java.util.*;

/** Signs the exact JSON file with the private installer key; never prints secrets. */
public final class CatalogSigner {
    public static void main(String[] args)throws Exception {
        Path directory=Paths.get(args[0]),body=Paths.get(args[1]),out=Paths.get(args[2]),cert=Paths.get(args[3]);
        char[] password=new String(Files.readAllBytes(directory.resolve("password.txt")),"UTF-8").trim().toCharArray();
        KeyStore keys=KeyStore.getInstance("PKCS12");
        try(java.io.InputStream in=Files.newInputStream(directory.resolve("platinum-setup.p12"))){keys.load(in,password);}
        PrivateKey key=(PrivateKey)keys.getKey("platinum-setup",password);Arrays.fill(password,'\0');
        Signature signer=Signature.getInstance("SHA256withRSA");signer.initSign(key);signer.update(Files.readAllBytes(body));
        Files.write(out,(Base64.getEncoder().encodeToString(signer.sign())+"\n").getBytes("UTF-8"));
        Files.write(cert,keys.getCertificate("platinum-setup").getEncoded());
        System.out.println("Catalogue signed; public certificate exported.");
    }
}
