package test.wopi.demo.util;

import org.w3c.dom.*;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.InputStream;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class WopiDiscoveryParser {

    /**
     * 从 Discovery XML 中解析出所有 action 列表。
     *
     * @param inputStream Discovery XML 输入流
     * @return 支持的操作列表
     */
    public static List<WopiAction> parseActions(InputStream inputStream) {
        List<WopiAction> actions = new ArrayList<>();

        try {
            Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(inputStream);
            NodeList netZones = doc.getElementsByTagName("net-zone");

            for (int i = 0; i < netZones.getLength(); i++) {
                Node netZone = netZones.item(i);

                NodeList appList = ((Element) netZone).getElementsByTagName("app");
                for (int j = 0; j < appList.getLength(); j++) {
                    Element app = (Element) appList.item(j);
                    String appName = app.getAttribute("name");

                    NodeList actionList = app.getElementsByTagName("action");
                    for (int k = 0; k < actionList.getLength(); k++) {
                        Element action = (Element) actionList.item(k);
                        WopiAction act = new WopiAction();
                        act.setApp(appName);
                        act.setName(action.getAttribute("name"));
                        act.setExt(action.getAttribute("ext"));
                        act.setUrlSrc(action.getAttribute("urlsrc"));
                        act.setDefault("true".equals(action.getAttribute("default")));
                        actions.add(act);
                    }
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("解析 WOPI Discovery XML 失败", e);
        }

        return actions;
    }

    public static void main(String[] args) {
        try {
            URL url = new URL("https://onenote.officeapps.live.com/hosting/discovery");
            try (InputStream inputStream = url.openStream()) {
                List<WopiAction> actions = parseActions(inputStream);
                for (WopiAction action : actions) {
                    System.out.println(action);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    public static void main(String[] args) {
        try {
            java.net.URL url = new java.net.URL("https://onenote.officeapps.live.com/hosting/discovery");
            try (java.io.InputStream inputStream = url.openStream()) {
                List<WopiAction> actions = parseActions(inputStream);
                for (WopiAction action : actions) {
                    System.out.println(action);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
