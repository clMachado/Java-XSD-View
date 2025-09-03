package com.xsdvisualizer;

import java.util.HashMap;
import java.util.Map;

/**
 * Representa um elemento XSD com suas propriedades e atributos
 */
public class XSDElement {
    private String name;
    private String type;
    private String namespace;
    private String minOccurs;
    private String maxOccurs;
    private String documentation;
    private Map<String, String> attributes;
    private String elementType; // element, complexType, simpleType, attribute, etc.
    
    public XSDElement(String name, String elementType) {
        this.name = name;
        this.elementType = elementType;
        this.attributes = new HashMap<>();
    }
    
    // Getters e Setters
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
    }
    
    public String getNamespace() {
        return namespace;
    }
    
    public void setNamespace(String namespace) {
        this.namespace = namespace;
    }
    
    public String getMinOccurs() {
        return minOccurs;
    }
    
    public void setMinOccurs(String minOccurs) {
        this.minOccurs = minOccurs;
    }
    
    public String getMaxOccurs() {
        return maxOccurs;
    }
    
    public void setMaxOccurs(String maxOccurs) {
        this.maxOccurs = maxOccurs;
    }
    
    public String getDocumentation() {
        return documentation;
    }
    
    public void setDocumentation(String documentation) {
        this.documentation = documentation;
    }
    
    public Map<String, String> getAttributes() {
        return attributes;
    }
    
    public void setAttributes(Map<String, String> attributes) {
        this.attributes = attributes;
    }
    
    public void addAttribute(String name, String value) {
        this.attributes.put(name, value);
    }
    
    public String getElementType() {
        return elementType;
    }
    
    public void setElementType(String elementType) {
        this.elementType = elementType;
    }
    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(name);
        
        if (type != null && !type.isEmpty()) {
            sb.append(" : ").append(type);
        }
        
        if (minOccurs != null || maxOccurs != null) {
            sb.append(" [");
            if (minOccurs != null) {
                sb.append(minOccurs);
            } else {
                sb.append("1");
            }
            sb.append("..");
            if (maxOccurs != null) {
                if ("unbounded".equals(maxOccurs)) {
                    sb.append("∞");
                } else {
                    sb.append(maxOccurs);
                }
            } else {
                sb.append("1");
            }
            sb.append("]");
        }
        
        return sb.toString();
    }
}