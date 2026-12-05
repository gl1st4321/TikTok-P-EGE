import com.reandroid.arsc.chunk.xml.*;
import java.io.File;
public class Manifest {
    public static void main(String[] args) throws Exception {
        AndroidManifestBlock doc = AndroidManifestBlock.load(new File(args[0]));
        ResXmlElement app = doc.getApplicationElement();
        ResXmlElement provider = component(app, "provider", "app.pege.Integrated");
        provider.getOrCreateAndroidAttribute("authorities", 0x01010018).setValueAsString("com.zhiliaoapp.musically.pege.init");
        component(app, "activity", "app.pege.Home");
        doc.refresh();
        doc.writeBytes(new File(args[1]));
    }
    static ResXmlElement component(ResXmlElement app, String tag, String name) {
        ResXmlElement e = app.newElement(tag);
        e.getOrCreateAndroidAttribute("name", 0x01010003).setValueAsString(name);
        e.getOrCreateAndroidAttribute("exported", 0x01010010).setValueAsBoolean(false);
        return e;
    }
}
