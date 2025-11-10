import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.URL;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.net.ssl.SSLSocketFactory;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;

/**
 * HTTP Client với giao diện Swing
 * Tự tạo TCP Socket thủ công như thầy dạy
 */
public class HttpClientSwing extends JFrame {
    
    // GUI Components
    private JTextField txtURL;
    private JComboBox<String> cboMethod;
    private JTextArea txtPostData;
    private JTextArea txtResponseHeader;
    private JTextArea txtResponseBody;
    private JTextArea txtAnalysis;
    private JButton btnSend;
    private JButton btnClear;
    private JLabel lblStatus;
    
    public HttpClientSwing() {
        setTitle("HTTP Client - Lập trình mạng");
        setSize(900, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        createGUI();
        addEvents();
    }
    
    private void createGUI() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        // ===== PANEL TRÊN: URL và Controls =====
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        
        // URL
        JPanel urlPanel = new JPanel(new BorderLayout(5, 0));
        JLabel lblURL = new JLabel("URL:");
        txtURL = new JTextField("http://localhost:8080/index.html");
        txtURL.setFont(new Font("Consolas", Font.PLAIN, 13));
        urlPanel.add(lblURL, BorderLayout.WEST);
        urlPanel.add(txtURL, BorderLayout.CENTER);
        
        // Controls
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel lblMethod = new JLabel("Method:");
        cboMethod = new JComboBox<>(new String[]{"GET", "POST", "HEAD"});
        cboMethod.setPreferredSize(new Dimension(100, 25));
        
        btnSend = new JButton("Gửi Request");
        btnSend.setBackground(new Color(0, 150, 136));
        btnSend.setForeground(Color.WHITE);
        
        btnClear = new JButton("Xóa");
        btnClear.setBackground(new Color(244, 67, 54));
        btnClear.setForeground(Color.WHITE);
        
        controlPanel.add(lblMethod);
        controlPanel.add(cboMethod);
        controlPanel.add(btnSend);
        controlPanel.add(btnClear);
        
        topPanel.add(urlPanel, BorderLayout.NORTH);
        topPanel.add(controlPanel, BorderLayout.SOUTH);
        
        // ===== PANEL GIỮA: Tabs =====
        JTabbedPane tabbedPane = new JTabbedPane();
        
        // Tab 1: POST Data
        txtPostData = createTextArea(true);
        txtPostData.setText("name=John&email=john@example.com");
        tabbedPane.addTab("POST Data", new JScrollPane(txtPostData));
        
        // Tab 2: Response Headers
        txtResponseHeader = createTextArea(false);
        txtResponseHeader.setBackground(new Color(250, 250, 250));
        tabbedPane.addTab("Response Headers", new JScrollPane(txtResponseHeader));
        
        // Tab 3: Response Body
        txtResponseBody = createTextArea(false);
        txtResponseBody.setLineWrap(true);
        tabbedPane.addTab("Response Body (HTML)", new JScrollPane(txtResponseBody));
        
        // Tab 4: Phân tích
        txtAnalysis = createTextArea(false);
        txtAnalysis.setBackground(new Color(245, 245, 245));
        txtAnalysis.setFont(new Font("Consolas", Font.PLAIN, 12));
        tabbedPane.addTab("Phân tích HTML", new JScrollPane(txtAnalysis));
        
        // ===== PANEL DƯỚI: Status Bar =====
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBorder(BorderFactory.createEtchedBorder());
        lblStatus = new JLabel(" Sẵn sàng...");
        bottomPanel.add(lblStatus, BorderLayout.WEST);
        
        // Add to main panel
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(tabbedPane, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private JTextArea createTextArea(boolean editable) {
        JTextArea textArea = new JTextArea();
        textArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        textArea.setEditable(editable);
        return textArea;
    }
    
    private void addEvents() {
        btnSend.addActionListener(e -> sendRequest());
        btnClear.addActionListener(e -> clearAll());
        txtURL.addActionListener(e -> sendRequest());
    }
    
    private void sendRequest() {
        btnSend.setEnabled(false);
        lblStatus.setText(" Đang kết nối...");
        
        new Thread(() -> {
            Socket socket = null;
            
            try {
                // Parse URL
                String urlStr = txtURL.getText().trim();
                URL url = new URL(urlStr);
                
                String host = url.getHost();
                int port = url.getPort() == -1 ? 80 : url.getPort();
                String path = url.getPath().isEmpty() ? "/" : url.getPath();
                String method = (String) cboMethod.getSelectedItem();
                
                updateStatus(" Đang kết nối đến " + host + ":" + port + "...");
                
                // ===== TẠO TCP SOCKET THỦ CÔNG =====
//                socket = new Socket(host, port);
                
                if (url.getProtocol().equalsIgnoreCase("https")) {
                    SSLSocketFactory factory = (SSLSocketFactory) SSLSocketFactory.getDefault();
                    socket = factory.createSocket(host, 443);
                } else {
                    socket = new Socket(host, port);
                }
                
                
                BufferedReader in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream())
                );
                PrintWriter out = new PrintWriter(socket.getOutputStream());
                
                // ===== GỬI HTTP REQUEST THỦ CÔNG =====
                StringBuilder request = new StringBuilder();
                
                // Request Line
                request.append(method).append(" ").append(path).append(" HTTP/1.1\r\n");
                
                // Headers
                request.append("Host: ").append(host).append("\r\n");
                request.append("User-Agent: HTTPClient/1.0\r\n");
                request.append("Accept: text/html,text/plain\r\n");
                request.append("Connection: close\r\n");
                
                // POST data
                if (method.equals("POST")) {
                    String postData = txtPostData.getText().trim();
                    if (!postData.isEmpty()) {
                        request.append("Content-Type: application/x-www-form-urlencoded\r\n");
                        request.append("Content-Length: ").append(postData.length()).append("\r\n");
                        request.append("\r\n");
                        request.append(postData);
                    } else {
                        request.append("\r\n");
                    }
                } else {
                    request.append("\r\n");
                }
                
                // Gửi request
                out.print(request.toString());
                out.flush();
                
                System.out.println("===== REQUEST GỬI ĐI =====");
                System.out.println(request.toString());
                System.out.println("==========================\n");
                
                updateStatus(" Đã gửi request, đang đợi response...");
                
                // ===== ĐỌC HTTP RESPONSE THỦ CÔNG =====
                
                // Đọc Status Line
                String statusLine = in.readLine();
                StringBuilder headers = new StringBuilder();
                headers.append(statusLine).append("\n");
                
                // Đọc Headers
                String line;
                while ((line = in.readLine()) != null && !line.isEmpty()) {
                    headers.append(line).append("\n");
                }
                
                // Đọc Body
                StringBuilder body = new StringBuilder();
                while ((line = in.readLine()) != null) {
                    body.append(line).append("\n");
                }
                
                socket.close();
                
                String headerText = headers.toString();
                String bodyText = body.toString();
                
                System.out.println("===== RESPONSE NHẬN VỀ =====");
                System.out.println(headerText);
                System.out.println(bodyText.substring(0, Math.min(200, bodyText.length())));
                System.out.println("============================\n");
                
                // ===== CẬP NHẬT GUI =====
                SwingUtilities.invokeLater(() -> {
                    txtResponseHeader.setText(headerText);
                    txtResponseBody.setText(bodyText);
                    txtResponseBody.setCaretPosition(0);
                    
                    if (!method.equals("HEAD")) {
                        analyzeHTML(bodyText, headerText);
                    } else {
                        txtAnalysis.setText("Method HEAD chỉ trả về headers, không có body.");
                    }
                    
                    String status = parseStatusCode(statusLine);
                    updateStatus(" ✓ Hoàn thành! Status: " + status);
                });
                
            } catch (Exception ex) {
                ex.printStackTrace();
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(
                        this,
                        "Lỗi: " + ex.getMessage(),
                        "Lỗi kết nối",
                        JOptionPane.ERROR_MESSAGE
                    );
                    updateStatus(" ✗ Lỗi: " + ex.getMessage());
                });
            } finally {
                try {
                    if (socket != null) socket.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
                SwingUtilities.invokeLater(() -> btnSend.setEnabled(true));
            }
        }).start();
    }
    
    private void analyzeHTML(String html, String headers) {
        StringBuilder sb = new StringBuilder();
        
        sb.append("═════════════════════════════════════\n");
        sb.append("      PHÂN TÍCH HTML RESPONSE\n");
        sb.append("═════════════════════════════════════\n\n");
        
        sb.append("📏 Chiều dài: ").append(html.length()).append(" ký tự\n\n");
        
        sb.append("📌 SỐ LƯỢNG THẺ HTML:\n");
        sb.append("   • <p>     : ").append(countTag(html, "p")).append("\n");
        sb.append("   • <div>   : ").append(countTag(html, "div")).append("\n");
        sb.append("   • <span>  : ").append(countTag(html, "span")).append("\n");
        sb.append("   • <img>   : ").append(countTag(html, "img")).append("\n");
        sb.append("   • <a>     : ").append(countTag(html, "a")).append("\n");
        sb.append("   • <h1>    : ").append(countTag(html, "h1")).append("\n");
        sb.append("   • <h2>    : ").append(countTag(html, "h2")).append("\n");
        sb.append("   • <h3>    : ").append(countTag(html, "h3")).append("\n\n");
        
        sb.append("📋 THÔNG TIN HEADERS:\n");
        String contentType = extractHeader(headers, "Content-Type");
        String contentLength = extractHeader(headers, "Content-Length");
        String server = extractHeader(headers, "Server");
        
        if (contentType != null)
            sb.append("   • Content-Type: ").append(contentType).append("\n");
        if (contentLength != null)
            sb.append("   • Content-Length: ").append(contentLength).append(" bytes\n");
        if (server != null)
            sb.append("   • Server: ").append(server).append("\n");
        
        sb.append("\n═════════════════════════════════════\n");
        
        txtAnalysis.setText(sb.toString());
    }
    
    private int countTag(String html, String tag) {
        Pattern pattern = Pattern.compile("<" + tag + "(?:\\s[^>]*)?>|<" + tag + "\\s*/>", 
                                         Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(html);
        int count = 0;
        while (matcher.find()) count++;
        return count;
    }
    
    private String extractHeader(String headers, String name) {
        String[] lines = headers.split("\n");
        for (String line : lines) {
            if (line.toLowerCase().startsWith(name.toLowerCase() + ":")) {
                return line.substring(name.length() + 1).trim();
            }
        }
        return null;
    }
    
    private String parseStatusCode(String statusLine) {
        if (statusLine != null) {
            String[] parts = statusLine.split(" ", 3);
            if (parts.length >= 2) {
                return parts[1] + (parts.length == 3 ? " " + parts[2] : "");
            }
        }
        return "Unknown";
    }
    
    private void clearAll() {
        txtResponseHeader.setText("");
        txtResponseBody.setText("");
        txtAnalysis.setText("");
        updateStatus(" Đã xóa.");
    }
    
    private void updateStatus(String msg) {
        SwingUtilities.invokeLater(() -> lblStatus.setText(msg));
    }
    
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(() -> {
        	HttpClientSwing client = new HttpClientSwing();
            client.setVisible(true);
        });
    }
}