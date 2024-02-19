package Server;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.Transformer;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.dom.DOMSource;
import org.w3c.dom.*;
import java.io.File;

public class ProjectMgmtServer {

    public static String getMemberEmail(String pMSEmail) {
        try {
            File pMSFile = new File("users.xml");
            DocumentBuilderFactory pMSFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder pMSBuilder = pMSFactory.newDocumentBuilder();
            Document pMSDoc = pMSBuilder.parse(pMSFile);
            pMSDoc.getDocumentElement().normalize();

            NodeList pMSEmailList = pMSDoc.getElementsByTagName("email");
            for (int temp = 0; temp < pMSEmailList.getLength(); temp++) {
                Node pMSNode = pMSEmailList.item(temp);
                if (pMSNode.getNodeType() == Node.ELEMENT_NODE) {
                    Element pMSElement = (Element) pMSNode;
                    String pMSEmails = pMSElement.getTextContent();
                    System.out.println("Email: " + pMSEmails);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return pMSEmail;
    }

}

class TaskMgmtServer{

}
