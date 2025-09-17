package com.example.chatwifi;

import android.content.SharedPreferences;
import android.net.wifi.p2p.*;
import android.os.Bundle;
import android.os.StrictMode;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.io.*;
import java.net.*;

public class MainActivity extends AppCompatActivity {
    TextView statusText, chatView;
    EditText messageInput;
    Button sendBtn;

    WifiP2pManager manager;
    WifiP2pManager.Channel channel;
    WiFiDirectBroadcastReceiver receiver;
    IntentFilter intentFilter;

    ServerSocket serverSocket;
    Socket socket;
    BufferedReader input;
    PrintWriter output;

    String username;
    static final int PORT = 8888;

    @Override
    protected void onCreate(Bundle s) {
        super.onCreate(s);
        setContentView(R.layout.activity_main);
        statusText = findViewById(R.id.statusText);
        chatView = findViewById(R.id.chatView);
        messageInput = findViewById(R.id.messageInput);
        sendBtn = findViewById(R.id.sendBtn);

        StrictMode.setThreadPolicy(new StrictMode.ThreadPolicy.Builder().permitAll().build());
        SharedPreferences prefs = getSharedPreferences("ChatApp", MODE_PRIVATE);
        username = prefs.getString("username","Me");

        manager = (WifiP2pManager) getSystemService(WIFI_P2P_SERVICE);
        channel = manager.initialize(this, getMainLooper(), null);
        receiver = new WiFiDirectBroadcastReceiver(manager, channel, this);

        intentFilter = new IntentFilter();
        intentFilter.addAction(WifiP2pManager.WIFI_P2P_STATE_CHANGED_ACTION);
        intentFilter.addAction(WifiP2pManager.WIFI_P2P_PEERS_CHANGED_ACTION);
        intentFilter.addAction(WifiP2pManager.WIFI_P2P_CONNECTION_CHANGED_ACTION);

        manager.discoverPeers(channel, new WifiP2pManager.ActionListener(){
            @Override public void onSuccess() { statusText.setText("Discovering peers..."); }
            @Override public void onFailure(int reason) { statusText.setText("Discovery failed"); }
        });

        sendBtn.setOnClickListener(v -> {
            String msg = messageInput.getText().toString().trim();
            if (!msg.isEmpty() && output!=null) {
                output.println(username + ": " + msg);
                appendChat(username + ": " + msg);
                messageInput.setText("");
            }
        });
    }

    public void startServer() {
        new Thread(() -> {
            try {
                serverSocket = new ServerSocket(PORT);
                runOnUiThread(() -> statusText.setText("Waiting for client..."));
                socket = serverSocket.accept();
                setupStreams();
                listenForMessages();
                runOnUiThread(() -> statusText.setText("Client connected"));
            } catch (IOException e) { e.printStackTrace(); }
        }).start();
    }

    public void startClient(String hostIP) {
        new Thread(() -> {
            try {
                socket = new Socket(hostIP, PORT);
                setupStreams();
                listenForMessages();
                runOnUiThread(() -> statusText.setText("Connected to server"));
            } catch (IOException e) { e.printStackTrace();
                runOnUiThread(() -> statusText.setText("Connection failed")); }
        }).start();
    }

    void setupStreams() throws IOException {
        input = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        output = new PrintWriter(socket.getOutputStream(), true);
    }

    void listenForMessages() {
        new Thread(() -> {
            String msg;
            try {
                while ((msg = input.readLine()) != null) {
                    String finalMsg = msg;
                    runOnUiThread(() -> appendChat(finalMsg));
                }
            } catch (IOException e) { e.printStackTrace(); }
        }).start();
    }

    void appendChat(String msg) {
        chatView.append(msg+"\n");
    }

    @Override protected void onResume() {
        super.onResume();
        registerReceiver(receiver, intentFilter);
    }
    @Override protected void onPause() {
        super.onPause();
        unregisterReceiver(receiver);
    }
}
