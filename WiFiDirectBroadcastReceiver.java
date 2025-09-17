package com.example.chatwifi;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.net.NetworkInfo;
import android.net.wifi.p2p.*;
import java.util.*;

public class WiFiDirectBroadcastReceiver extends BroadcastReceiver {
    private WifiP2pManager manager;
    private WifiP2pManager.Channel channel;
    private MainActivity activity;

    public WiFiDirectBroadcastReceiver(WifiP2pManager m, WifiP2pManager.Channel c, MainActivity a) {
        manager = m; channel = c; activity = a;
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        if (WifiP2pManager.WIFI_P2P_PEERS_CHANGED_ACTION.equals(action)) {
            manager.requestPeers(channel, peers -> {
                for (WifiP2pDevice device : peers.getDeviceList()) {
                    WifiP2pConfig config = new WifiP2pConfig();
                    config.deviceAddress = device.deviceAddress;
                    manager.connect(channel, config, null);
                    break;
                }
            });
        } else if (WifiP2pManager.WIFI_P2P_CONNECTION_CHANGED_ACTION.equals(action)) {
            NetworkInfo ni = intent.getParcelableExtra(WifiP2pManager.EXTRA_NETWORK_INFO);
            if (ni != null && ni.isConnected()) {
                manager.requestConnectionInfo(channel, info -> {
                    if (info.groupFormed) {
                        if (info.isGroupOwner) activity.startServer();
                        else activity.startClient(info.groupOwnerAddress.getHostAddress());
                    }
                });
            }
        }
    }
}
