package com.mika.toko;

import com.pusher.client.Pusher;
import com.pusher.client.PusherOptions;
import com.pusher.client.channel.ChannelEventListener;
import com.pusher.client.channel.PusherEvent;
import com.pusher.client.connection.ConnectionEventListener;
import com.pusher.client.connection.ConnectionState;
import com.pusher.client.connection.ConnectionStateChange;

public class WebSocketManager {
    private final Pusher pusher;
    public interface StatusListener {
        void onStatus(String status);
    }
//    String host = "172.16.55.250";
    public WebSocketManager(String host, String key, Runnable refresh, StatusListener status) {
        PusherOptions options = new PusherOptions()
                .setHost(host)
                .setWsPort(8081)
                .setUseTLS(false);
        pusher = new Pusher(key, options);
        pusher.getConnection().bind(ConnectionState.ALL,
                new ConnectionEventListener() {
                    public void onConnectionStateChange(
                            ConnectionStateChange change) {
                        status.onStatus(change.getCurrentState().name());
                    }
                    public void onError(String msg, String code,
                                        Exception e) {
                        status.onStatus("ERROR");
                    }
                });
        pusher.subscribe("biodata", new ChannelEventListener() {
            public void onSubscriptionSucceeded(String channel) {
                status.onStatus("SUBSCRIBED");
                refresh.run();
            }
            public void onEvent(PusherEvent event) {
                refresh.run();
            }
        }, "data.changed");
    }
    public void connect() { pusher.connect(); }
    public void disconnect() { pusher.disconnect(); }
}
