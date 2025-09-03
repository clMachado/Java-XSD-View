package com.xsdvisualizer;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import org.w3c.dom.*;

/**
 * Aplicação principal para visualização gráfica de arquivos XSD
 * Permite selecionar um arquivo XSD e exibe sua estrutura em árvore
 */
public class XSDVisualizerApp extends JFrame {
    
    private JTree xsdTree;
    private JScrollPane treeScrollPane;
    private JTextArea infoArea;
    private JLabel statusLabel;
    
    public XSDVisualizerApp() {
        initializeUI();
    }
    
    private void initializeUI() {
        setTitle("Visualizador de Arquivos XSD");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 700);
        setLocationRelativeTo(null);
        
        // Layout principal
        setLayout(new BorderLayout());
        
        // Menu bar
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("Arquivo");
        JMenuItem openItem = new JMenuItem("Abrir XSD...");
        JMenuItem exitItem = new JMenuItem("Sair");
        
        openItem.addActionListener(new OpenFileListener());
        exitItem.addActionListener(e -> System.exit(0));
        
        fileMenu.add(openItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);
        menuBar.add(fileMenu);
        setJMenuBar(menuBar);
        
        // Painel superior com botão
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton openButton = new JButton("Selecionar Arquivo XSD");
        openButton.addActionListener(new OpenFileListener());
        topPanel.add(openButton);
        add(topPanel, BorderLayout.NORTH);
        
        // Painel central dividido
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        
        // Lado esquerdo - árvore do XSD
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBorder(BorderFactory.createTitledBorder("Estrutura do XSD"));
        
        xsdTree = new JTree(new DefaultMutableTreeNode("Nenhum arquivo carregado"));
        xsdTree.setRootVisible(true);
        xsdTree.setShowsRootHandles(true);
        treeScrollPane = new JScrollPane(xsdTree);
        leftPanel.add(treeScrollPane, BorderLayout.CENTER);
        
        // Lado direito - informações detalhadas
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBorder(BorderFactory.createTitledBorder("Detalhes do Elemento"));
        
        infoArea = new JTextArea();
        infoArea.setEditable(false);
        infoArea.setBackground(Color.WHITE);
        infoArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        infoArea.setText("Selecione um elemento na árvore para ver seus detalhes...");
        
        JScrollPane infoScrollPane = new JScrollPane(infoArea);
        rightPanel.add(infoScrollPane, BorderLayout.CENTER);
        
        splitPane.setLeftComponent(leftPanel);
        splitPane.setRightComponent(rightPanel);
        splitPane.setDividerLocation(450);
        add(splitPane, BorderLayout.CENTER);
        
        // Barra de status
        statusLabel = new JLabel("Pronto para carregar arquivo XSD");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        add(statusLabel, BorderLayout.SOUTH);
        
        // Listener para seleção na árvore
        xsdTree.addTreeSelectionListener(e -> {
            DefaultMutableTreeNode node = (DefaultMutableTreeNode) xsdTree.getLastSelectedPathComponent();
            if (node != null && node.getUserObject() instanceof XSDElement) {
                XSDElement element = (XSDElement) node.getUserObject();
                displayElementInfo(element);
            }
        });
    }
    
    private void displayElementInfo(XSDElement element) {
        StringBuilder info = new StringBuilder();
        info.append("Nome: ").append(element.getName()).append("\n");
        info.append("Tipo: ").append(element.getType()).append("\n");
        info.append("Namespace: ").append(element.getNamespace() != null ? element.getNamespace() : "Nenhum").append("\n");
        
        if (element.getMinOccurs() != null) {
            info.append("Min Occurs: ").append(element.getMinOccurs()).append("\n");
        }
        if (element.getMaxOccurs() != null) {
            info.append("Max Occurs: ").append(element.getMaxOccurs()).append("\n");
        }
        if (element.getDocumentation() != null && !element.getDocumentation().isEmpty()) {
            info.append("Documentação: ").append(element.getDocumentation()).append("\n");
        }
        
        info.append("\nAtributos:\n");
        for (String attr : element.getAttributes().keySet()) {
            info.append("  ").append(attr).append(" = ").append(element.getAttributes().get(attr)).append("\n");
        }
        
        infoArea.setText(info.toString());
    }
    
    private class OpenFileListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setFileFilter(new FileNameExtensionFilter("Arquivos XSD (*.xsd)", "xsd"));
            
            int result = fileChooser.showOpenDialog(XSDVisualizerApp.this);
            if (result == JFileChooser.APPROVE_OPTION) {
                File selectedFile = fileChooser.getSelectedFile();
                loadXSDFile(selectedFile);
            }
        }
    }
    
    private void loadXSDFile(File file) {
        try {
            statusLabel.setText("Carregando arquivo: " + file.getName());
            
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(file);
            
            XSDParser parser = new XSDParser();
            DefaultMutableTreeNode rootNode = parser.parseXSD(document);
            
            DefaultTreeModel treeModel = new DefaultTreeModel(rootNode);
            xsdTree.setModel(treeModel);
            
            // Expandir o primeiro nível
            for (int i = 0; i < xsdTree.getRowCount(); i++) {
                xsdTree.expandRow(i);
            }
            
            statusLabel.setText("Arquivo carregado com sucesso: " + file.getName());
            infoArea.setText("Arquivo XSD carregado!\nSelecione um elemento na árvore para ver detalhes.");
            
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "Erro ao carregar o arquivo XSD:\n" + ex.getMessage(), 
                "Erro", 
                JOptionPane.ERROR_MESSAGE);
            statusLabel.setText("Erro ao carregar arquivo");
            ex.printStackTrace();
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getLookAndFeel());
            } catch (Exception e) {
                e.printStackTrace();
            }
            
            new XSDVisualizerApp().setVisible(true);
        });
    }
}