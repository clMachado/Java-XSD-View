package com.xsdvisualizer;

import org.w3c.dom.*;
import javax.swing.tree.DefaultMutableTreeNode;

/**
 * Parser para arquivos XSD que constrói uma representação em árvore
 */
public class XSDParser {
    
    private static final String XSD_NAMESPACE = "http://www.w3.org/2001/XMLSchema";
    
    public DefaultMutableTreeNode parseXSD(Document document) {
        Element root = document.getDocumentElement();
        
        // Criar nó raiz
        XSDElement rootElement = new XSDElement("Schema", "schema");
        if (root.hasAttribute("targetNamespace")) {
            rootElement.setNamespace(root.getAttribute("targetNamespace"));
        }
        
        DefaultMutableTreeNode rootNode = new DefaultMutableTreeNode(rootElement);
        
        // Processar elementos filhos do schema
        NodeList children = root.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node child = children.item(i);
            if (child.getNodeType() == Node.ELEMENT_NODE) {
                Element element = (Element) child;
                DefaultMutableTreeNode childNode = parseElement(element);
                if (childNode != null) {
                    rootNode.add(childNode);
                }
            }
        }
        
        return rootNode;
    }
    
    private DefaultMutableTreeNode parseElement(Element element) {
        String localName = element.getLocalName();
        String nodeName = element.getNodeName();
        
        // Determinar o tipo do elemento XSD
        String elementType = getElementType(localName);
        String displayName = getDisplayName(element, elementType);
        
        XSDElement xsdElement = new XSDElement(displayName, elementType);
        
        // Extrair atributos comuns
        extractCommonAttributes(element, xsdElement);
        
        // Extrair documentação
        extractDocumentation(element, xsdElement);
        
        DefaultMutableTreeNode node = new DefaultMutableTreeNode(xsdElement);
        
        // Processar elementos filhos
        NodeList children = element.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node child = children.item(i);
            if (child.getNodeType() == Node.ELEMENT_NODE) {
                Element childElement = (Element) child;
                DefaultMutableTreeNode childNode = parseElement(childElement);
                if (childNode != null) {
                    node.add(childNode);
                }
            }
        }
        
        return node;
    }
    
    private String getElementType(String localName) {
        if (localName == null) return "unknown";
        
        switch (localName) {
            case "element": return "element";
            case "complexType": return "complexType";
            case "simpleType": return "simpleType";
            case "sequence": return "sequence";
            case "choice": return "choice";
            case "all": return "all";
            case "attribute": return "attribute";
            case "attributeGroup": return "attributeGroup";
            case "group": return "group";
            case "restriction": return "restriction";
            case "extension": return "extension";
            case "enumeration": return "enumeration";
            case "pattern": return "pattern";
            case "minLength": return "minLength";
            case "maxLength": return "maxLength";
            case "minInclusive": return "minInclusive";
            case "maxInclusive": return "maxInclusive";
            case "annotation": return "annotation";
            case "documentation": return "documentation";
            case "import": return "import";
            case "include": return "include";
            default: return localName;
        }
    }
    
    private String getDisplayName(Element element, String elementType) {
        String name = element.getAttribute("name");
        String ref = element.getAttribute("ref");
        String type = element.getAttribute("type");
        
        if (name != null && !name.isEmpty()) {
            return name;
        } else if (ref != null && !ref.isEmpty()) {
            return "ref: " + ref;
        } else if (type != null && !type.isEmpty() && elementType.equals("element")) {
            return "element : " + type;
        } else {
            return elementType;
        }
    }
    
    private void extractCommonAttributes(Element element, XSDElement xsdElement) {
        // Atributos específicos do XSD
        String[] commonAttrs = {"name", "type", "ref", "minOccurs", "maxOccurs", 
                               "use", "default", "fixed", "form", "nillable"};
        
        for (String attr : commonAttrs) {
            String value = element.getAttribute(attr);
            if (value != null && !value.isEmpty()) {
                xsdElement.addAttribute(attr, value);
                
                // Mapear para propriedades específicas
                switch (attr) {
                    case "type":
                        xsdElement.setType(value);
                        break;
                    case "minOccurs":
                        xsdElement.setMinOccurs(value);
                        break;
                    case "maxOccurs":
                        xsdElement.setMaxOccurs(value);
                        break;
                }
            }
        }
        
        // Namespace do elemento
        String namespaceURI = element.getNamespaceURI();
        if (namespaceURI != null) {
            xsdElement.setNamespace(namespaceURI);
        }
    }
    
    private void extractDocumentation(Element element, XSDElement xsdElement) {
        // Procurar por elementos de documentação
        NodeList annotations = element.getElementsByTagNameNS(XSD_NAMESPACE, "annotation");
        if (annotations.getLength() > 0) {
            Element annotation = (Element) annotations.item(0);
            NodeList docs = annotation.getElementsByTagNameNS(XSD_NAMESPACE, "documentation");
            if (docs.getLength() > 0) {
                Element docElement = (Element) docs.item(0);
                String docText = docElement.getTextContent();
                if (docText != null && !docText.trim().isEmpty()) {
                    xsdElement.setDocumentation(docText.trim());
                }
            }
        }
    }
}