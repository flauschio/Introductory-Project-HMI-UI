package elevator;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class ServerConnection {
	
	private static final Gson GSON = new Gson();
	private  String host;
	private  int port;

	    public void ElevatorConnection(String host, int port) {
	        this.host = host;
	        this.port = port;
	    }

	    /** Sends one command and returns the server's JSON reply. Blocking: never call on the FX thread. */
	    public JsonObject send(String command) throws IOException {
	        try (Socket socket = new Socket(host, port)) {
	            
	        	//Outputs request from HMI
	        	BufferedWriter output = new BufferedWriter(
	                    new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));
	            
	        	//Reads response from server
	            BufferedReader input = new BufferedReader(
	                    new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
	            
	            int id = 1;
	            
	            String request =
	                    "{\"messageId\":\"" + id++ + "\","
	                    + "\"type\":\"REQUEST\","
	                    + "\"operation\":\"" + command + "\","
	                    + "\"payload\":{}}";
	            
	            output.write(request);

	            String line = input.readLine();
	            if (line == null) throw new IOException("Server closed the connection");
	            return GSON.fromJson(line, JsonObject.class);
	        }
	}
}
