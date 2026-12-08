package elevator;

import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.util.Duration;
import com.google.gson.JsonObject;
import javafx.application.Platform;

import java.io.IOException;
import java.util.concurrent.*;

public class Controller {

	private final ServerConnection server = new ServerConnection("localhost", 5000);
    @FXML
    private Button openDoorButton;

    @FXML
    private Button closeDoorButton;

    @FXML
    private Label doorStateText;

    @FXML
    private Label activityText;

    @FXML
    private Label doorOpenIndicator;

    @FXML
    private Label doorClosedIndicator;

    @FXML
    private Label doorOpenValue;

    @FXML
    private Label doorClosedValue;

    @FXML
    private Label motorReadyIndicator;

    @FXML
    private Label motorReadyValue;

    @FXML
    private Label motorOnIndicator;

    @FXML
    private Label motorOnValue;

    @FXML
    private Label motorErrorIndicator;

    @FXML
    private Label motorErrorValue;
    
    

    private DoorState doorState = DoorState.CLOSED;
    private PauseTransition doorMovement;

    public void initialize() {
        updateDisplay();
    }

    @FXML
    private void openDoor() throws IOException {
    	pollStatus();
    	sendCommand("OPEN_DOOR");
    }

    @FXML
    private void closeDoor() throws IOException {
    	pollStatus();
    	sendCommand("CLOSE_DOOR");
    }

    @FXML
    private void resetElevator() throws IOException {
        if (doorMovement != null) {
            doorMovement.stop();
            doorMovement = null;
        }
        pollStatus();
        sendCommand("RESET");

        activityText.setText("Mock reset complete.");
    }

    private void pollStatus() throws IOException {
    	//Sends GET_STATUS, extracts doorState string from payload, turns it to DoorState Enum
    	JsonObject status = server.send("GET_STATUS");
    	String statusDoorStrn = status.getAsJsonObject("payload").get("doorState").getAsString();
    	DoorState statusDoor = DoorState.valueOf(statusDoorStrn.toUpperCase());
    	
    	if(statusDoor != null) {
    		doorState = statusDoor;
    		updateDisplay();
    	}
    }
    
    private void sendCommand(String command) throws IOException {
//        if (doorState == DoorState.OPENING || doorState == DoorState.CLOSING) {
//            return;
//        }
//
//        if ((requestedState == DoorState.OPENING && doorState == DoorState.OPEN)
//                || (requestedState == DoorState.CLOSING && doorState == DoorState.CLOSED)) {
//            return;
//        }
    	JsonObject reply = server.send(command);
    	if (!"SUCCESS".equals(reply.get("status").getAsString())) {
    		//Send 
    	}
    	if("GET_STATUS".equals(reply.get("operation").getAsString())) {
    		
    	}
        
        }
    

    private void updateDisplay() {
        boolean doorOpen = doorState == DoorState.OPEN;
        boolean doorClosed = doorState == DoorState.CLOSED;
        boolean motorRunning = doorState == DoorState.OPENING || doorState == DoorState.CLOSING;

        openDoorButton.setDisable(doorOpen || motorRunning);
        closeDoorButton.setDisable(doorClosed || motorRunning);

        if (doorState == DoorState.OPENING) {
            setDoorState("OPENING", "#b7791f", "Door is opening...");
        } else if (doorState == DoorState.CLOSING) {
            setDoorState("CLOSING", "#b7791f", "Door is closing...");
        } else if (doorOpen) {
            setDoorState("OPEN", "#147d64", "Door is open.");
        } else {
            setDoorState("CLOSED", "#147d64", "Door is closed.");
        }

        setIndicator(doorOpenIndicator, doorOpenValue, doorOpen, "ACTIVE", "INACTIVE", false);
        setIndicator(doorClosedIndicator, doorClosedValue, doorClosed, "ACTIVE", "INACTIVE", false);
        setIndicator(motorReadyIndicator, motorReadyValue, true, "READY", "NOT READY", false);
        setIndicator(motorOnIndicator, motorOnValue, motorRunning, "ON", "OFF", false);
        setIndicator(motorErrorIndicator, motorErrorValue, false, "ERROR", "NO ERROR", true);
    }

    private void setDoorState(String state, String color, String activity) {
        doorStateText.setText(state);
        doorStateText.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 28px; -fx-font-weight: bold;");
        activityText.setText(activity);
    }

    private void setIndicator(Label indicator, Label value, boolean active,
                              String activeText, String inactiveText, boolean errorIndicator) {
        String color;
        String textColor;

        if (errorIndicator) {
            color = active ? "#dc3545" : "#20a070";
            textColor = active ? "#c53030" : "#147d64";
        } else {
            color = active ? "#20a070" : "#c5cdd4";
            textColor = active ? "#147d64" : "#87939d";
        }

        indicator.setStyle("-fx-background-color: " + color
                + "; -fx-background-radius: 999; -fx-min-width: 16px; -fx-min-height: 16px;"
                + " -fx-max-width: 16px; -fx-max-height: 16px;");
        value.setText(active ? activeText : inactiveText);
        value.setStyle("-fx-text-fill: " + textColor + "; -fx-font-size: 11px; -fx-font-weight: bold;");
    }

    private enum DoorState {
        OPEN,
        CLOSED,
        OPENING,
        CLOSING
    }
}
