package org.eclipse.paho.client.mqttv3.internal.websocket;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.URI;
import java.net.URISyntaxException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/* loaded from: classes3.dex */
public class WebSocketHandshake {
    private static final String ACCEPT_SALT = "258EAFA5-E914-47DA-95CA-C5AB0DC85B11";
    private static final String EMPTY = "";
    private static final String HTTP_HEADER_CONNECTION = "connection";
    private static final String HTTP_HEADER_CONNECTION_VALUE = "upgrade";
    private static final String HTTP_HEADER_SEC_WEBSOCKET_ACCEPT = "sec-websocket-accept";
    private static final String HTTP_HEADER_SEC_WEBSOCKET_PROTOCOL = "sec-websocket-protocol";
    private static final String HTTP_HEADER_UPGRADE = "upgrade";
    private static final String HTTP_HEADER_UPGRADE_WEBSOCKET = "websocket";
    private static final String LINE_SEPARATOR = "\r\n";
    private static final String SHA1_PROTOCOL = "SHA1";
    String host;
    InputStream input;
    OutputStream output;
    int port;
    String uri;

    public WebSocketHandshake(InputStream input, OutputStream output, String uri, String host, int port) {
        this.input = input;
        this.output = output;
        this.uri = uri;
        this.host = host;
        this.port = port;
    }

    public void execute() throws IOException {
        StringBuffer stringBuffer = new StringBuffer("mqtt-");
        stringBuffer.append(System.currentTimeMillis() / 1000);
        String key = stringBuffer.toString();
        String b64Key = Base64.encode(key);
        sendHandshakeRequest(b64Key);
        receiveHandshakeResponse(b64Key);
    }

    private void sendHandshakeRequest(String key) throws IOException {
        try {
            String path = "/mqtt";
            URI srvUri = new URI(this.uri);
            if (srvUri.getRawPath() != null && !srvUri.getRawPath().isEmpty()) {
                path = srvUri.getRawPath();
                if (srvUri.getRawQuery() != null && !srvUri.getRawQuery().isEmpty()) {
                    StringBuffer stringBuffer = new StringBuffer(String.valueOf(path));
                    stringBuffer.append("?");
                    stringBuffer.append(srvUri.getRawQuery());
                    path = stringBuffer.toString();
                }
            }
            PrintWriter pw = new PrintWriter(this.output);
            StringBuffer stringBuffer2 = new StringBuffer("GET ");
            stringBuffer2.append(path);
            stringBuffer2.append(" HTTP/1.1");
            stringBuffer2.append(LINE_SEPARATOR);
            pw.print(stringBuffer2.toString());
            StringBuffer stringBuffer3 = new StringBuffer("Host: ");
            stringBuffer3.append(this.host);
            stringBuffer3.append(":");
            stringBuffer3.append(this.port);
            stringBuffer3.append(LINE_SEPARATOR);
            pw.print(stringBuffer3.toString());
            pw.print("Upgrade: websocket\r\n");
            pw.print("Connection: Upgrade\r\n");
            StringBuffer stringBuffer4 = new StringBuffer("Sec-WebSocket-Key: ");
            stringBuffer4.append(key);
            stringBuffer4.append(LINE_SEPARATOR);
            pw.print(stringBuffer4.toString());
            pw.print("Sec-WebSocket-Protocol: mqttv3.1\r\n");
            pw.print("Sec-WebSocket-Version: 13\r\n");
            pw.print(LINE_SEPARATOR);
            pw.flush();
        } catch (URISyntaxException e) {
            throw new IllegalStateException(e);
        }
    }

    private void receiveHandshakeResponse(String key) throws IOException {
        BufferedReader in = new BufferedReader(new InputStreamReader(this.input));
        ArrayList responseLines = new ArrayList();
        String line = in.readLine();
        if (line == null) {
            throw new IOException("WebSocket Response header: Invalid response from Server, It may not support WebSockets.");
        }
        while (!line.equals("")) {
            responseLines.add(line);
            line = in.readLine();
        }
        Map headerMap = getHeaders(responseLines);
        String connectionHeader = (String) headerMap.get(HTTP_HEADER_CONNECTION);
        if (connectionHeader == null || connectionHeader.equalsIgnoreCase("upgrade")) {
            throw new IOException("WebSocket Response header: Incorrect connection header");
        }
        String upgradeHeader = (String) headerMap.get("upgrade");
        if (!upgradeHeader.toLowerCase().contains(HTTP_HEADER_UPGRADE_WEBSOCKET)) {
            throw new IOException("WebSocket Response header: Incorrect upgrade.");
        }
        String secWebsocketProtocolHeader = (String) headerMap.get(HTTP_HEADER_SEC_WEBSOCKET_PROTOCOL);
        if (secWebsocketProtocolHeader == null) {
            throw new IOException("WebSocket Response header: empty sec-websocket-protocol");
        }
        if (!headerMap.containsKey(HTTP_HEADER_SEC_WEBSOCKET_ACCEPT)) {
            throw new IOException("WebSocket Response header: Missing Sec-WebSocket-Accept");
        }
        try {
            verifyWebSocketKey(key, (String) headerMap.get(HTTP_HEADER_SEC_WEBSOCKET_ACCEPT));
        } catch (NoSuchAlgorithmException e) {
            throw new IOException(e.getMessage());
        } catch (HandshakeFailedException e2) {
            throw new IOException("WebSocket Response header: Incorrect Sec-WebSocket-Key");
        }
    }

    private Map getHeaders(ArrayList headers) {
        Map headerMap = new HashMap();
        for (int i = 1; i < headers.size(); i++) {
            String headerPre = (String) headers.get(i);
            String[] header = headerPre.split(":");
            headerMap.put(header[0].toLowerCase(), header[1]);
        }
        return headerMap;
    }

    private void verifyWebSocketKey(String key, String accept) throws HandshakeFailedException, NoSuchAlgorithmException {
        StringBuffer stringBuffer = new StringBuffer(String.valueOf(key));
        stringBuffer.append("258EAFA5-E914-47DA-95CA-C5AB0DC85B11");
        byte[] sha1Bytes = sha1(stringBuffer.toString());
        String strTrim = Base64.encodeBytes(sha1Bytes).trim();
        if (!strTrim.equals(strTrim)) {
            throw new HandshakeFailedException();
        }
    }

    private byte[] sha1(String input) throws NoSuchAlgorithmException {
        MessageDigest mDigest = MessageDigest.getInstance(SHA1_PROTOCOL);
        byte[] result = mDigest.digest(input.getBytes());
        return result;
    }
}
