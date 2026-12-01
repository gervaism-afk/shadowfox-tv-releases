import com.shadowfox.setup.SignerPolicy;
import java.security.MessageDigest;
import java.util.*;
public class SignerPolicyTest {
    static int count;
    interface Test{void run()throws Exception;}
    static void check(boolean ok){if(!ok)throw new AssertionError();count++;}
    static void reject(Test test)throws Exception{try{test.run();throw new AssertionError("Accepted missing/ambiguous signer");}catch(SecurityException expected){count++;}}
    public static void main(String[] args)throws Exception {
        byte[][] a={new byte[]{1,2,3}},b={new byte[]{4,5,6}};
        String expected=SignerPolicy.digest(a,null);
        check(expected.equals("039058c6f2c0cb492c533b0a4d14ef77cc0f78abccced5287d84a1a2011cfb81"));
        check(SignerPolicy.digest(null,a).equals(expected));
        check(SignerPolicy.digest(new byte[0][],a).equals(expected));
        check(SignerPolicy.digest(a,b).equals(expected));
        reject(()->SignerPolicy.digest(null,null));
        reject(()->SignerPolicy.digest(new byte[0][],new byte[0][]));
        reject(()->SignerPolicy.digest(new byte[][]{a[0],b[0]},a));
        reject(()->SignerPolicy.digest(null,new byte[][]{a[0],b[0]}));
        reject(()->SignerPolicy.digest(new byte[][]{null},a));
        reject(()->SignerPolicy.digest(new byte[][]{new byte[0]},a));
        System.out.println(count+" signer fallback and fail-closed assertions passed");
    }
}
