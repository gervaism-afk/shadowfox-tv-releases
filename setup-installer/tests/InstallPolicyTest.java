import com.shadowfox.setup.InstallPolicy;
public class InstallPolicyTest {
    static int count;
    static void check(boolean value){if(!value)throw new AssertionError();count++;}
    static void reject(Runnable r){try{r.run();throw new AssertionError("Accepted invalid APK");}catch(SecurityException expected){count++;}}
    public static void main(String[] args){
        check(InstallPolicy.fireTv("Amazon","Stick",false));
        check(InstallPolicy.fireTv("unknown","AFTMM",false));
        check(InstallPolicy.fireTv("unknown","TV",true));
        check(!InstallPolicy.fireTv("Google","Streamer",false));
        check(!InstallPolicy.fireTv("Samsung","Phone",false));
        check(InstallPolicy.satisfied(212,211,true));
        check(InstallPolicy.satisfied(211,211,true));
        check(!InstallPolicy.satisfied(210,211,true));
        check(!InstallPolicy.satisfied(212,211,false));
        InstallPolicy.verify("app","app",1,1,"aBc","AbC");count++;
        reject(()->InstallPolicy.verify("app","other",1,1,"abc","abc"));
        reject(()->InstallPolicy.verify("app","app",1,2,"abc","abc"));
        reject(()->InstallPolicy.verify("app","app",1,1,"abc","wrong"));
        check(InstallPolicy.supported(24,24));
        check(!InstallPolicy.supported(24,25));
        check(InstallPolicy.supported(36,25));
        check(!InstallPolicy.supported(36,0));
        System.out.println(count+" policy assertions passed");
    }
}
