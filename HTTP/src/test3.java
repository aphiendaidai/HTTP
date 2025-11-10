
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


public class test3 implements Runnable{
	
	static final File WEB_ROOT = new File(".");
	static final String DEFAULT_FILE = "index.html";
	static final String FILE_NOT_FOUND = "404.html";
	static final String METHODS_NOT_SUPPORTED = "not_supported.html";
	static final int PORT= 8080;
	static final boolean verbose = true;
	private Socket connect;
	
	public test3(Socket c) {
		connect = c;
	}

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		try {
			ServerSocket serverConnect = new ServerSocket(PORT);
			System.out.println("Server Started.\nListening for connection on port: "+PORT+" ...\n");
			while(true) {
				test3 myserver = new test3(serverConnect.accept());
				if(verbose) {
					System.out.println("Connection opened ("+ new Date() +")");				
				}	
				Thread thread = new Thread(myserver);
				thread.start();
			}
				
	}catch(IOException e) {
		System.err.println("Server connection error: "+e.getMessage());
		}
	}

	@Override
	public void run() {
		// TODO Auto-generated method stub
		BufferedReader in = null;
		PrintWriter out = null;
		BufferedOutputStream dataOut = null;
		String fileRequested = null;
		try {
			in = new BufferedReader(new InputStreamReader(connect.getInputStream()));
			out = new PrintWriter(connect.getOutputStream());
			dataOut =new BufferedOutputStream(connect.getOutputStream());
			String input = in.readLine();
			StringTokenizer parse = new StringTokenizer(input);
			String method = parse.nextToken().toUpperCase();
			fileRequested = parse.nextToken().toLowerCase();
			if(method.equals("GET") && !method.equals("HEAD")) {
				if(verbose) {
					System.out.println("501 not implemented: "+ method +" method.");
				}
			File file = new File(WEB_ROOT,DEFAULT_FILE);
			int filelength = (int)file.length();
			String contentMimeType = "text/html";
			byte[] fileData = readFileData(file, filelength);
			
			out.println("HTTP/1.1 501 not Implemented");
			out.println("Server: Java HTTP from SSoure1: 1.0");
			out.println("Date: "+ new Date());
			out.println("Connect type:"+contentMimeType);
			out.println("Connect length: "+filelength);
			out.println();
			out.flush();
			dataOut.write(fileData,0,filelength);
			dataOut.flush();
			
			
			}else {
				if(fileRequested.endsWith("/")) {
					fileRequested += DEFAULT_FILE;
					}
				File file= new File(WEB_ROOT,fileRequested); 
				int filelength= (int)file.length();
				String content= getContentType(fileRequested);
				if(method.equals("GET")) {
					byte[] fileData = readFileData(file, filelength);
out.println("HTTP/1.1 200 OK");
					out.println("Server: Java HTTP from SSoure1: 1.0");
					out.println("Date: "+ new Date());
					out.println("Connect type:"+content);
					out.println("Connect length: "+filelength);
					out.println();
					out.flush();
					dataOut.write(fileData,0,filelength);
					dataOut.flush();
					
				}
					if(verbose) {
						System.out.println("File "+ fileRequested+" of type "+ content+" returned");
					} 
			}
				
		}catch(FileNotFoundException fnfe) {
			try {
				fileNotFound(out,dataOut,fileRequested);
			}catch(IOException ioe) {
				System.err.println("Error with file not found exception: "+ioe.getMessage());
			}
		}catch(IOException ioe) {
			System.err.println("Server e=Error: "+ioe);
		}finally {
			try {
				in.close();
				out.close();
				dataOut.close();
				connect.close();
			}catch(Exception e) {
				System.err.println("Error closing stream: "+e.getMessage());
			}
			if(verbose) {
				System.out.println("Connection Closed. \n");
			} 
		}
	} 
	
	private byte[] readFileData(File file,int filelength) throws IOException {
		FileInputStream fileIn = null;
		byte[] fileData = new byte[filelength];
		
		
		
		try {
			fileIn= new FileInputStream(file);
			fileIn.read(fileData);
		}finally {
			if(fileIn !=null)
				fileIn.close();
		}
		return fileData;
	}
	private String getContentType(String fileRequested) {
		if(fileRequested.endsWith(".htm")||fileRequested.endsWith(".html"))
			return ("text/html");
		else
			return ("text/plain");
	}
	private void fileNotFound(PrintWriter out,OutputStream dataOut,String fileRequested)throws IOException {
		File file= new File(WEB_ROOT,FILE_NOT_FOUND); 
		int filelength= (int)file.length();
		String content= "text/html";
		byte[] fileData = readFileData(file,filelength);
		
		/*
		 * File file1 = new File("index.html"); he.sendResponseHeaders(200,
		 * file1.length()); try (OutputStream os = he.getResponseBody()) {
		 * Files.copy(file.toPath(), os); }
		 */
		
		out.println("HTTP/1.1 404 File Not Found");
		out.println("Server: Java HTTP from SSoure1: 1.0");
		out.println("Date: "+ new Date());
		out.println("Connect type:"+content);
		out.println("Connect length: "+filelength);
		out.println();
		out.flush();
		
		dataOut.write(fileData,0,filelength);
		dataOut.flush();
		
		if(verbose) {
			System.out.println("File "+ fileRequested+" Not Found");
		}
		
	}

}
