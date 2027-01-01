import java.nio.file.*;
import java.security.cert.CertificateFactory;
import java.util.Base64;
import com.shadowfox.setup.CatalogSecurity;
class Verify {
 public static void main(String[] args)throws Exception {
  try(var in=Files.newInputStream(Path.of("app/assets/catalogue-key.der"))){
   var k=CertificateFactory.getInstance("X.509").generateCertificate(in).getPublicKey();
   CatalogSecurity.verify(Files.readAllBytes(Path.of(args[0])),Base64.getMimeDecoder().decode(Files.readAllBytes(Path.of(args[1]))),k);
  }
 }
}
