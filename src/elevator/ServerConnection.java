package elevator;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.io.*;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class ServerConnection {
	
	private static final Gson GSON = new Gson();
	private  String host;
	private  int port;
	private int id = 1;
	private Socket socket;
	private BufferedReader in;
	private BufferedWriter out;
	
	    public ServerConnection(String host, int port) {
	        this.host = host;
	        this.port = port;
	    }

	    /** Sends one command and returns the server's JSON reply. Blocking: never call on the FX thread. */
	    public synchronized JsonObject send(String command) throws IOException {
	        try {
	            ensureConnected();
	        	//Builds request JsonObject to send
	        	JsonObject request = new JsonObject();
	        	request.addProperty("messageId", String.valueOf(id++));
	        	request.addProperty("type", "REQUEST");
	        	request.addProperty("operation", command);
	        	request.add("payload", new JsonObject());
	        	
	        	
	            
	            //Writes request to output stream of socket
	            out.write(GSON.toJson(request));
	            out.newLine();
	            out.flush();
	            
	            //Reads response from server
	            String line = in.readLine();
	            if (line == null) throw new IOException("Server closed the connection");
	            return GSON.fromJson(line, JsonObject.class);
	        } catch (IOException | RuntimeException e) {
	            close();                       // reconnect on the next call
	            throw e instanceof IOException ? (IOException) e : new IOException(e);
	        }
	}
	    
	    //Creates buffered reader/writer and creates a new socket if one doesn't exist.
	    private void ensureConnected() throws IOException {
	        if (socket != null && !socket.isClosed()) return;
	        socket = new Socket();
	        socket.connect(new InetSocketAddress(host, port), 3000);
	        socket.setSoTimeout(3000);
	        in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
	        out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));
	    }
	    
	    public synchronized void close() {
	        try { if (socket != null) socket.close(); } catch (IOException ignored) { }
	        socket = null;
	    }
}
