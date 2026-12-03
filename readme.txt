INTRODUCTION
============
This is Team 27's (Quentin Soucy's) project for ECE:3540 Communication Networks.
This project contains the code for a multi-user chatroom. There are two versions of the chatroom, one using TCP and one using UDP.
The chatroom is designed to run entirely on one machine, with the server and users being located at different ports on that machine.


HOW TO RUN
==========
All files should be able to be run on Windows, Mac, or Linux.
Running the chatroom requires having Java installed on your machine.
All of the files have already been compiled, and are in the run folder.
In the console, make the working directory "NetworkProject/run".

Running the TCP Chatroom:
    1. Type "java TCPServer". This will open the server that uses TCP.
    2. In another console tab/window in the same working directory, type "java TCPClient". This will connect a user to the server.
    3. Step 2 can be repeated multiple times in different tabs to connect multiple users.
    4. After typing their name, users can send messages, which will be visible to other users.

Running the UDP Chatroom:
    1. Type "java UDPServer". This will open the server that uses UDP.
    2. In another console tab/window in the same working directory, type "java UDPClient". This will connect a user to the server.
    3. Step 2 can be repeated multiple times in different tabs to connect multiple users.
    4. After typing their name, users can send messages, which will be visible to other users.


NOTES
=====
Only one server can be open at a time. This is because both servers use the same port (50000).
The two different versions are not cross-compatible. That is, TCPServer cannot connect to UDPClient, and UDPServer cannot connect to TCPClient.


REFERENCES
==========
These resources were incredibly useful in the creation of this program:
J. F. Kurose and K. W. Ross, "Computer Networking: A Top-Down Approach", 9th ed., Pearson.
H. Deitel and P. Deitel, "Java How to Program Early Objects", 11th ed., Deitel.
https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/net/package-summary.html
