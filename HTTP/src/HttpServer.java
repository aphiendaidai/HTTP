import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Date;
import java.util.StringTokenizer;


public class HttpServer implements Runnable {
    
    static final File WEB_ROOT = new File(".");
    static final String DEFAULT_FILE = "index.html";
    static final String FILE_NOT_FOUND = "404.html";
    static final int PORT = 8080;
    static final boolean VERBOSE = true;
    
    private Socket connect;
    
    public HttpServer(Socket c) {
        connect = c;
    }
    
    public static void main(String[] args) {
        System.out.println("📂 Thư mục hiện tại: " + new File(".").getAbsolutePath());

        try {
            ServerSocket serverConnect = new ServerSocket(PORT);
            System.out.println("╔════════════════════════════════════════╗");
            System.out.println("║    HTTP SERVER - Lập trình mạng       ║");
            System.out.println("╚════════════════════════════════════════╝");
            System.out.println("\n✓ Server đang chạy tại: http://localhost:" + PORT);
            System.out.println("✓ Đang lắng nghe kết nối...\n");
            System.out.println("Nhấn Ctrl+C để dừng server\n");
            System.out.println("─────────────────────────────────────────\n");
            
            while (true) {
            	HttpServer myServer = new HttpServer(serverConnect.accept());
                
                if (VERBOSE) {
                    System.out.println("⚡ Client kết nối (" + new Date() + ")");
                }
                
                Thread thread = new Thread(myServer);
                thread.start();
            }
            
        } catch (IOException e) {
            System.err.println("❌ Lỗi server: " + e.getMessage());
        }
    }
    
    @Override
    public void run() {
        BufferedReader in = null;
        PrintWriter out = null;
        BufferedOutputStream dataOut = null;
        String fileRequested = null;
        
        try {
            in = new BufferedReader(new InputStreamReader(connect.getInputStream()));
            out = new PrintWriter(connect.getOutputStream());
            dataOut = new BufferedOutputStream(connect.getOutputStream());
            
            // Đọc request line
            String input = in.readLine();
            
            if (input == null || input.isEmpty()) {
                return;
            }
            
            System.out.println("📨 Request: " + input);
            
            StringTokenizer parse = new StringTokenizer(input);
            String method = parse.nextToken().toUpperCase();
            fileRequested = parse.nextToken().toLowerCase();
            
            // Xử lý theo method
//            if (method.equals("GET") || method.equals("POST")) {
//                
//                // Nếu request là thư mục, thêm index.html
//                if (fileRequested.endsWith("/")) {
//                    fileRequested += DEFAULT_FILE;
//                }
//                
//                File file = new File(WEB_ROOT, fileRequested);
//                int fileLength = (int) file.length();
//                String contentType = getContentType(fileRequested);
//                
//                if (method.equals("GET")) {
//                    byte[] fileData = readFileData(file, fileLength);
//                    
//                    // Gửi HTTP response
//                    out.println("HTTP/1.1 200 OK");
//                    out.println("Server: Java HTTP Server 1.0");
//                    out.println("Date: " + new Date());
//                    out.println("Content-Type: " + contentType);
//                    out.println("Content-Length: " + fileLength);
//                    out.println(); // Blank line
//                    out.flush();
//                    
//                    dataOut.write(fileData, 0, fileLength);
//                    dataOut.flush();
//                }
//                
//                if (VERBOSE) {
//                    System.out.println("✓ File " + fileRequested + " được trả về (" + contentType + ")");
//                }
//                
//            }
            if (method.equals("GET") || method.equals("POST")) {

                // Nếu request là thư mục, thêm index.html
                if (fileRequested.endsWith("/")) {
                    fileRequested += DEFAULT_FILE;
                }

                File file = new File(WEB_ROOT, fileRequested);
                String contentType = getContentType(fileRequested);

                // Đọc header để tìm Content-Length (nếu là POST)
                int contentLength = 0;
                String line;
                while ((line = in.readLine()) != null && !line.isEmpty()) {
                    if (line.toLowerCase().startsWith("content-length:")) {
                        contentLength = Integer.parseInt(line.split(":")[1].trim());
                    }
                }

                // Nếu là POST thì đọc thêm body
                String postData = "";
                if (method.equals("POST") && contentLength > 0) {
                    char[] body = new char[contentLength];
                    in.read(body);
                    postData = new String(body);
                    System.out.println("📦 Dữ liệu POST nhận được: " + postData);
                }

                // Đọc file HTML
                byte[] fileData = readFileData(file, (int) file.length());

                // Gửi HTTP response
                out.println("HTTP/1.1 200 OK");
                out.println("Server: Java HTTP Server 1.0");
                out.println("Date: " + new Date());
                out.println("Content-Type: " + contentType);
                out.println("Content-Length: " + file.length());
                out.println();
                out.flush();

                dataOut.write(fileData, 0, (int) file.length());
                dataOut.flush();

                if (VERBOSE) {
                    System.out.println("✓ File " + fileRequested + " được trả về (" + contentType + ")");
                }
            }

            else if (method.equals("HEAD")) {
                
                // HEAD chỉ trả về headers
                if (fileRequested.endsWith("/")) {
                    fileRequested += DEFAULT_FILE;
                }
                
                File file = new File(WEB_ROOT, fileRequested);
                int fileLength = (int) file.length();
                String contentType = getContentType(fileRequested);
                
                out.println("HTTP/1.1 200 OK");
                out.println("Server: Java HTTP Server 1.0");
                out.println("Date: " + new Date());
                out.println("Content-Type: " + contentType);
                out.println("Content-Length: " + fileLength);
                out.println();
                out.flush();
                
                if (VERBOSE) {
                    System.out.println("✓ HEAD request - chỉ trả về headers");
                }
                
            } else {
                // Method không hỗ trợ
                if (VERBOSE) {
                    System.out.println("⚠ 501 Not Implemented: " + method);
                }
                
                out.println("HTTP/1.1 501 Not Implemented");
                out.println("Server: Java HTTP Server 1.0");
                out.println("Date: " + new Date());
                out.println();
                out.flush();
            }
            
        } catch (FileNotFoundException fnfe) {
            try {
                fileNotFound(out, dataOut, fileRequested);
            } catch (IOException ioe) {
                System.err.println("❌ Lỗi xử lý 404: " + ioe.getMessage());
            }
        } catch (IOException ioe) {
            System.err.println("❌ Lỗi server: " + ioe.getMessage());
        } finally {
            try {
                if (in != null) in.close();
                if (out != null) out.close();
                if (dataOut != null) dataOut.close();
                connect.close();
            } catch (Exception e) {
                System.err.println("❌ Lỗi đóng kết nối: " + e.getMessage());
            }
            
            if (VERBOSE) {
                System.out.println("⊗ Đã đóng kết nối\n");
            }
        }
    }
    
    private byte[] readFileData(File file, int fileLength) throws IOException {
        FileInputStream fileIn = null;
        byte[] fileData = new byte[fileLength];
        
        try {
            fileIn = new FileInputStream(file);
            fileIn.read(fileData);
        } finally {
            if (fileIn != null)
                fileIn.close();
        }
        
        return fileData;
    }
    
    private String getContentType(String fileRequested) {
        if (fileRequested.endsWith(".htm") || fileRequested.endsWith(".html"))
            return "text/html";
        else if (fileRequested.endsWith(".css"))
            return "text/css";
        else if (fileRequested.endsWith(".js"))
            return "application/javascript";
        else if (fileRequested.endsWith(".jpg") || fileRequested.endsWith(".jpeg"))
            return "image/jpeg";
        else if (fileRequested.endsWith(".png"))
            return "image/png";
        else
            return "text/plain";
    }
    
    private void fileNotFound(PrintWriter out, OutputStream dataOut, String fileRequested) throws IOException {
        File file = new File(WEB_ROOT, FILE_NOT_FOUND);
        int fileLength = (int) file.length();
        String content = "text/html";
        byte[] fileData = readFileData(file, fileLength);
        
        out.println("HTTP/1.1 404 File Not Found");
        out.println("Server: Java HTTP Server 1.0");
        out.println("Date: " + new Date());
        out.println("Content-Type: " + content);
        out.println("Content-Length: " + fileLength);
        out.println();
        out.flush();
        
        dataOut.write(fileData, 0, fileLength);
        dataOut.flush();
        
        if (VERBOSE) {
            System.out.println("⚠ 404 - File không tìm thấy: " + fileRequested);
        }
    }
}