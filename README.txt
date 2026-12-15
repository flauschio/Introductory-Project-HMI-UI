#HMI Control Program

#Overview
HMI made with JavaFX to communicate human input to the Elevator Control Server.

We use a TCP connection between the HMI and the server.

#Layout
We have a panel with three command buttons: "Close", "Open" and "Reset". A person can only press the open
and close buttons once the elevator has finished its previous operation
Under the buttons we have a text box displaying the current status of the elevator.
On the side we have a sidebar with lights for the different things that are running, showing green when true
and off when not.



#Usage
1. First follow instructions in README for the elevator control program.
2. The host address is configured in the Controller class in the "server" variable. During testing this has 
   been set as "localhost". The port value, 5000, should remain unchanged as this is the port chosen in the 
   Elevator Server.
3. Once the previous steps are completed, run Main. This starts the JavaFX display.
4. Once you press a command button the HMI sets up its connection to the server.
5. The server executes your command and status gets updated at next poll.
