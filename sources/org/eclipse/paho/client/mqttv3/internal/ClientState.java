package org.eclipse.paho.client.mqttv3.internal;

import java.io.EOFException;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.Properties;
import java.util.Vector;
import org.eclipse.paho.android.service.MqttServiceConstants;
import org.eclipse.paho.client.mqttv3.IMqttActionListener;
import org.eclipse.paho.client.mqttv3.MqttClientPersistence;
import org.eclipse.paho.client.mqttv3.MqttDeliveryToken;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.eclipse.paho.client.mqttv3.MqttPersistable;
import org.eclipse.paho.client.mqttv3.MqttPersistenceException;
import org.eclipse.paho.client.mqttv3.MqttPingSender;
import org.eclipse.paho.client.mqttv3.MqttToken;
import org.eclipse.paho.client.mqttv3.internal.wire.MqttAck;
import org.eclipse.paho.client.mqttv3.internal.wire.MqttConnack;
import org.eclipse.paho.client.mqttv3.internal.wire.MqttConnect;
import org.eclipse.paho.client.mqttv3.internal.wire.MqttPingReq;
import org.eclipse.paho.client.mqttv3.internal.wire.MqttPingResp;
import org.eclipse.paho.client.mqttv3.internal.wire.MqttPubAck;
import org.eclipse.paho.client.mqttv3.internal.wire.MqttPubComp;
import org.eclipse.paho.client.mqttv3.internal.wire.MqttPubRec;
import org.eclipse.paho.client.mqttv3.internal.wire.MqttPubRel;
import org.eclipse.paho.client.mqttv3.internal.wire.MqttPublish;
import org.eclipse.paho.client.mqttv3.internal.wire.MqttWireMessage;
import org.eclipse.paho.client.mqttv3.logging.Logger;
import org.eclipse.paho.client.mqttv3.logging.LoggerFactory;

/* loaded from: classes3.dex */
public class ClientState {
    private static final String CLASS_NAME;
    private static final int MAX_MSG_ID = 65535;
    private static final int MIN_MSG_ID = 1;
    private static final String PERSISTENCE_CONFIRMED_PREFIX = "sc-";
    private static final String PERSISTENCE_RECEIVED_PREFIX = "r-";
    private static final String PERSISTENCE_SENT_BUFFERED_PREFIX = "sb-";
    private static final String PERSISTENCE_SENT_PREFIX = "s-";
    static /* synthetic */ Class class$0;
    private static final Logger log;
    private int actualInFlight;
    private CommsCallback callback;
    private boolean cleanSession;
    private ClientComms clientComms;
    private int inFlightPubRels;
    private Hashtable inUseMsgIds;
    private Hashtable inboundQoS2;
    private long keepAlive;
    private Hashtable outboundQoS0;
    private Hashtable outboundQoS1;
    private Hashtable outboundQoS2;
    private volatile Vector pendingFlows;
    private volatile Vector pendingMessages;
    private MqttClientPersistence persistence;
    private MqttWireMessage pingCommand;
    private MqttPingSender pingSender;
    private CommsTokenStore tokenStore;
    private int nextMsgId = 0;
    private int maxInflight = 0;
    private Object queueLock = new Object();
    private Object quiesceLock = new Object();
    private boolean quiescing = false;
    private long lastOutboundActivity = 0;
    private long lastInboundActivity = 0;
    private long lastPing = 0;
    private Object pingOutstandingLock = new Object();
    private int pingOutstanding = 0;
    private boolean connected = false;

    static {
        Class<?> cls = class$0;
        if (cls == null) {
            try {
                cls = Class.forName("org.eclipse.paho.client.mqttv3.internal.ClientState");
                class$0 = cls;
            } catch (ClassNotFoundException e) {
                throw new NoClassDefFoundError(e.getMessage());
            }
        }
        String name = cls.getName();
        CLASS_NAME = name;
        log = LoggerFactory.getLogger(LoggerFactory.MQTT_CLIENT_MSG_CAT, name);
    }

    protected ClientState(MqttClientPersistence persistence, CommsTokenStore tokenStore, CommsCallback callback, ClientComms clientComms, MqttPingSender pingSender) throws MqttException {
        this.clientComms = null;
        this.callback = null;
        this.actualInFlight = 0;
        this.inFlightPubRels = 0;
        this.outboundQoS2 = null;
        this.outboundQoS1 = null;
        this.outboundQoS0 = null;
        this.inboundQoS2 = null;
        this.pingSender = null;
        Logger logger = log;
        logger.setResourceName(clientComms.getClient().getClientId());
        logger.finer(CLASS_NAME, "<Init>", "");
        this.inUseMsgIds = new Hashtable();
        this.pendingFlows = new Vector();
        this.outboundQoS2 = new Hashtable();
        this.outboundQoS1 = new Hashtable();
        this.outboundQoS0 = new Hashtable();
        this.inboundQoS2 = new Hashtable();
        this.pingCommand = new MqttPingReq();
        this.inFlightPubRels = 0;
        this.actualInFlight = 0;
        this.persistence = persistence;
        this.callback = callback;
        this.tokenStore = tokenStore;
        this.clientComms = clientComms;
        this.pingSender = pingSender;
        restoreState();
    }

    protected void setMaxInflight(int maxInflight) {
        this.maxInflight = maxInflight;
        this.pendingMessages = new Vector(this.maxInflight);
    }

    protected void setKeepAliveSecs(long keepAliveSecs) {
        this.keepAlive = 1000 * keepAliveSecs;
    }

    protected long getKeepAlive() {
        return this.keepAlive;
    }

    protected void setCleanSession(boolean cleanSession) {
        this.cleanSession = cleanSession;
    }

    protected boolean getCleanSession() {
        return this.cleanSession;
    }

    private String getSendPersistenceKey(MqttWireMessage message) {
        StringBuffer stringBuffer = new StringBuffer(PERSISTENCE_SENT_PREFIX);
        stringBuffer.append(message.getMessageId());
        return stringBuffer.toString();
    }

    private String getSendConfirmPersistenceKey(MqttWireMessage message) {
        StringBuffer stringBuffer = new StringBuffer(PERSISTENCE_CONFIRMED_PREFIX);
        stringBuffer.append(message.getMessageId());
        return stringBuffer.toString();
    }

    private String getReceivedPersistenceKey(MqttWireMessage message) {
        StringBuffer stringBuffer = new StringBuffer(PERSISTENCE_RECEIVED_PREFIX);
        stringBuffer.append(message.getMessageId());
        return stringBuffer.toString();
    }

    private String getReceivedPersistenceKey(int messageId) {
        StringBuffer stringBuffer = new StringBuffer(PERSISTENCE_RECEIVED_PREFIX);
        stringBuffer.append(messageId);
        return stringBuffer.toString();
    }

    private String getSendBufferedPersistenceKey(MqttWireMessage message) {
        StringBuffer stringBuffer = new StringBuffer(PERSISTENCE_SENT_BUFFERED_PREFIX);
        stringBuffer.append(message.getMessageId());
        return stringBuffer.toString();
    }

    protected void clearState() throws MqttException {
        log.fine(CLASS_NAME, "clearState", ">");
        this.persistence.clear();
        this.inUseMsgIds.clear();
        this.pendingMessages.clear();
        this.pendingFlows.clear();
        this.outboundQoS2.clear();
        this.outboundQoS1.clear();
        this.outboundQoS0.clear();
        this.inboundQoS2.clear();
        this.tokenStore.clear();
    }

    private MqttWireMessage restoreMessage(String key, MqttPersistable persistable) throws MqttException {
        MqttWireMessage message = null;
        try {
            message = MqttWireMessage.createWireMessage(persistable);
        } catch (MqttException ex) {
            log.fine(CLASS_NAME, "restoreMessage", "602", new Object[]{key}, ex);
            if (ex.getCause() instanceof EOFException) {
                if (key != null) {
                    this.persistence.remove(key);
                }
            } else {
                throw ex;
            }
        }
        log.fine(CLASS_NAME, "restoreMessage", "601", new Object[]{key, message});
        return message;
    }

    private void insertInOrder(Vector list, MqttWireMessage newMsg) {
        int newMsgId = newMsg.getMessageId();
        for (int i = 0; i < list.size(); i++) {
            MqttWireMessage otherMsg = (MqttWireMessage) list.elementAt(i);
            int otherMsgId = otherMsg.getMessageId();
            if (otherMsgId > newMsgId) {
                list.insertElementAt(newMsg, i);
                return;
            }
        }
        list.addElement(newMsg);
    }

    private Vector reOrder(Vector list) {
        int largestGapMsgIdPosInList;
        Vector newList = new Vector();
        if (list.size() == 0) {
            return newList;
        }
        int previousMsgId = 0;
        int largestGap = 0;
        int largestGapMsgIdPosInList2 = 0;
        for (int i = 0; i < list.size(); i++) {
            int currentMsgId = ((MqttWireMessage) list.elementAt(i)).getMessageId();
            if (currentMsgId - previousMsgId > largestGap) {
                largestGap = currentMsgId - previousMsgId;
                largestGapMsgIdPosInList2 = i;
            }
            previousMsgId = currentMsgId;
        }
        int lowestMsgId = ((MqttWireMessage) list.elementAt(0)).getMessageId();
        int highestMsgId = previousMsgId;
        if ((65535 - highestMsgId) + lowestMsgId <= largestGap) {
            largestGapMsgIdPosInList = largestGapMsgIdPosInList2;
        } else {
            largestGapMsgIdPosInList = 0;
        }
        for (int i2 = largestGapMsgIdPosInList; i2 < list.size(); i2++) {
            newList.addElement(list.elementAt(i2));
        }
        for (int i3 = 0; i3 < largestGapMsgIdPosInList; i3++) {
            newList.addElement(list.elementAt(i3));
        }
        return newList;
    }

    protected void restoreState() throws MqttException {
        Enumeration messageKeys = this.persistence.keys();
        int highestMsgId = this.nextMsgId;
        Vector orphanedPubRels = new Vector();
        log.fine(CLASS_NAME, "restoreState", "600");
        while (messageKeys.hasMoreElements()) {
            String key = (String) messageKeys.nextElement();
            MqttPersistable persistable = this.persistence.get(key);
            MqttWireMessage message = restoreMessage(key, persistable);
            if (message != null) {
                if (key.startsWith(PERSISTENCE_RECEIVED_PREFIX)) {
                    log.fine(CLASS_NAME, "restoreState", "604", new Object[]{key, message});
                    this.inboundQoS2.put(new Integer(message.getMessageId()), message);
                } else if (key.startsWith(PERSISTENCE_SENT_PREFIX)) {
                    MqttPublish sendMessage = (MqttPublish) message;
                    highestMsgId = Math.max(sendMessage.getMessageId(), highestMsgId);
                    if (this.persistence.containsKey(getSendConfirmPersistenceKey(sendMessage))) {
                        MqttPersistable persistedConfirm = this.persistence.get(getSendConfirmPersistenceKey(sendMessage));
                        MqttPubRel confirmMessage = (MqttPubRel) restoreMessage(key, persistedConfirm);
                        if (confirmMessage != null) {
                            log.fine(CLASS_NAME, "restoreState", "605", new Object[]{key, message});
                            this.outboundQoS2.put(new Integer(confirmMessage.getMessageId()), confirmMessage);
                        } else {
                            log.fine(CLASS_NAME, "restoreState", "606", new Object[]{key, message});
                        }
                    } else {
                        sendMessage.setDuplicate(true);
                        if (sendMessage.getMessage().getQos() == 2) {
                            log.fine(CLASS_NAME, "restoreState", "607", new Object[]{key, message});
                            this.outboundQoS2.put(new Integer(sendMessage.getMessageId()), sendMessage);
                        } else {
                            log.fine(CLASS_NAME, "restoreState", "608", new Object[]{key, message});
                            this.outboundQoS1.put(new Integer(sendMessage.getMessageId()), sendMessage);
                        }
                    }
                    MqttDeliveryToken tok = this.tokenStore.restoreToken(sendMessage);
                    tok.internalTok.setClient(this.clientComms.getClient());
                    this.inUseMsgIds.put(new Integer(sendMessage.getMessageId()), new Integer(sendMessage.getMessageId()));
                } else if (key.startsWith(PERSISTENCE_SENT_BUFFERED_PREFIX)) {
                    MqttPublish sendMessage2 = (MqttPublish) message;
                    highestMsgId = Math.max(sendMessage2.getMessageId(), highestMsgId);
                    if (sendMessage2.getMessage().getQos() == 2) {
                        log.fine(CLASS_NAME, "restoreState", "607", new Object[]{key, message});
                        this.outboundQoS2.put(new Integer(sendMessage2.getMessageId()), sendMessage2);
                    } else if (sendMessage2.getMessage().getQos() == 1) {
                        log.fine(CLASS_NAME, "restoreState", "608", new Object[]{key, message});
                        this.outboundQoS1.put(new Integer(sendMessage2.getMessageId()), sendMessage2);
                    } else {
                        log.fine(CLASS_NAME, "restoreState", "511", new Object[]{key, message});
                        this.outboundQoS0.put(new Integer(sendMessage2.getMessageId()), sendMessage2);
                        this.persistence.remove(key);
                    }
                    MqttDeliveryToken tok2 = this.tokenStore.restoreToken(sendMessage2);
                    tok2.internalTok.setClient(this.clientComms.getClient());
                    this.inUseMsgIds.put(new Integer(sendMessage2.getMessageId()), new Integer(sendMessage2.getMessageId()));
                } else if (key.startsWith(PERSISTENCE_CONFIRMED_PREFIX)) {
                    MqttWireMessage pubRelMessage = (MqttPubRel) message;
                    if (!this.persistence.containsKey(getSendPersistenceKey(pubRelMessage))) {
                        orphanedPubRels.addElement(key);
                    }
                }
            }
        }
        Enumeration messageKeys2 = orphanedPubRels.elements();
        while (messageKeys2.hasMoreElements()) {
            String key2 = (String) messageKeys2.nextElement();
            log.fine(CLASS_NAME, "restoreState", "609", new Object[]{key2});
            this.persistence.remove(key2);
        }
        this.nextMsgId = highestMsgId;
    }

    private void restoreInflightMessages() {
        this.pendingMessages = new Vector(this.maxInflight);
        this.pendingFlows = new Vector();
        Enumeration keys = this.outboundQoS2.keys();
        while (keys.hasMoreElements()) {
            Object key = keys.nextElement();
            MqttWireMessage msg = (MqttWireMessage) this.outboundQoS2.get(key);
            if (msg instanceof MqttPublish) {
                log.fine(CLASS_NAME, "restoreInflightMessages", "610", new Object[]{key});
                msg.setDuplicate(true);
                insertInOrder(this.pendingMessages, (MqttPublish) msg);
            } else if (msg instanceof MqttPubRel) {
                log.fine(CLASS_NAME, "restoreInflightMessages", "611", new Object[]{key});
                insertInOrder(this.pendingFlows, (MqttPubRel) msg);
            }
        }
        Enumeration keys2 = this.outboundQoS1.keys();
        while (keys2.hasMoreElements()) {
            Object key2 = keys2.nextElement();
            MqttPublish msg2 = (MqttPublish) this.outboundQoS1.get(key2);
            msg2.setDuplicate(true);
            log.fine(CLASS_NAME, "restoreInflightMessages", "612", new Object[]{key2});
            insertInOrder(this.pendingMessages, msg2);
        }
        Enumeration keys3 = this.outboundQoS0.keys();
        while (keys3.hasMoreElements()) {
            Object key3 = keys3.nextElement();
            MqttPublish msg3 = (MqttPublish) this.outboundQoS0.get(key3);
            log.fine(CLASS_NAME, "restoreInflightMessages", "512", new Object[]{key3});
            insertInOrder(this.pendingMessages, msg3);
        }
        this.pendingFlows = reOrder(this.pendingFlows);
        this.pendingMessages = reOrder(this.pendingMessages);
    }

    public void send(MqttWireMessage message, MqttToken token) throws MqttException {
        if (message.isMessageIdRequired() && message.getMessageId() == 0) {
            message.setMessageId(getNextMessageId());
        }
        if (token != null) {
            try {
                token.internalTok.setMessageID(message.getMessageId());
            } catch (Exception e) {
            }
        }
        if (message instanceof MqttPublish) {
            synchronized (this.queueLock) {
                if (this.actualInFlight >= this.maxInflight) {
                    log.fine(CLASS_NAME, MqttServiceConstants.SEND_ACTION, "613", new Object[]{new Integer(this.actualInFlight)});
                    throw new MqttException(32202);
                }
                MqttMessage innerMessage = ((MqttPublish) message).getMessage();
                log.fine(CLASS_NAME, MqttServiceConstants.SEND_ACTION, "628", new Object[]{new Integer(message.getMessageId()), new Integer(innerMessage.getQos()), message});
                switch (innerMessage.getQos()) {
                    case 1:
                        this.outboundQoS1.put(new Integer(message.getMessageId()), message);
                        this.persistence.put(getSendPersistenceKey(message), (MqttPublish) message);
                        break;
                    case 2:
                        this.outboundQoS2.put(new Integer(message.getMessageId()), message);
                        this.persistence.put(getSendPersistenceKey(message), (MqttPublish) message);
                        break;
                }
                this.tokenStore.saveToken(token, message);
                this.pendingMessages.addElement(message);
                this.queueLock.notifyAll();
            }
            return;
        }
        log.fine(CLASS_NAME, MqttServiceConstants.SEND_ACTION, "615", new Object[]{new Integer(message.getMessageId()), message});
        if (message instanceof MqttConnect) {
            synchronized (this.queueLock) {
                this.tokenStore.saveToken(token, message);
                this.pendingFlows.insertElementAt(message, 0);
                this.queueLock.notifyAll();
            }
            return;
        }
        if (message instanceof MqttPingReq) {
            this.pingCommand = message;
        } else if (message instanceof MqttPubRel) {
            this.outboundQoS2.put(new Integer(message.getMessageId()), message);
            this.persistence.put(getSendConfirmPersistenceKey(message), (MqttPubRel) message);
        } else if (message instanceof MqttPubComp) {
            this.persistence.remove(getReceivedPersistenceKey(message));
        }
        synchronized (this.queueLock) {
            if (!(message instanceof MqttAck)) {
                this.tokenStore.saveToken(token, message);
            }
            this.pendingFlows.addElement(message);
            this.queueLock.notifyAll();
        }
    }

    public void persistBufferedMessage(MqttWireMessage message) {
        String key = getSendBufferedPersistenceKey(message);
        try {
            message.setMessageId(getNextMessageId());
            try {
                this.persistence.put(key, (MqttPublish) message);
            } catch (MqttPersistenceException e) {
                log.fine(CLASS_NAME, "persistBufferedMessage", "515");
                this.persistence.open(this.clientComms.getClient().getClientId(), this.clientComms.getClient().getClientId());
                this.persistence.put(key, (MqttPublish) message);
            }
            log.fine(CLASS_NAME, "persistBufferedMessage", "513", new Object[]{key});
        } catch (MqttException e2) {
            log.warning(CLASS_NAME, "persistBufferedMessage", "513", new Object[]{key});
        }
    }

    public void unPersistBufferedMessage(MqttWireMessage message) throws MqttPersistenceException {
        log.fine(CLASS_NAME, "unPersistBufferedMessage", "513", new Object[]{message.getKey()});
        this.persistence.remove(getSendBufferedPersistenceKey(message));
    }

    protected void undo(MqttPublish message) throws MqttPersistenceException {
        synchronized (this.queueLock) {
            log.fine(CLASS_NAME, "undo", "618", new Object[]{new Integer(message.getMessageId()), new Integer(message.getMessage().getQos())});
            if (message.getMessage().getQos() == 1) {
                this.outboundQoS1.remove(new Integer(message.getMessageId()));
            } else {
                this.outboundQoS2.remove(new Integer(message.getMessageId()));
            }
            this.pendingMessages.removeElement(message);
            this.persistence.remove(getSendPersistenceKey(message));
            this.tokenStore.removeToken(message);
            checkQuiesceLock();
        }
    }

    public MqttToken checkForActivity(IMqttActionListener pingCallback) throws MqttException {
        Object obj;
        long time;
        long nextPingTime;
        Logger logger = log;
        String str = CLASS_NAME;
        logger.fine(str, "checkForActivity", "616", new Object[0]);
        synchronized (this.quiesceLock) {
            if (this.quiescing) {
                return null;
            }
            MqttToken token = null;
            getKeepAlive();
            if (this.connected && this.keepAlive > 0) {
                long time2 = System.currentTimeMillis();
                Object obj2 = this.pingOutstandingLock;
                synchronized (obj2) {
                    try {
                        try {
                            int i = this.pingOutstanding;
                            if (i > 0) {
                                try {
                                    try {
                                        obj = obj2;
                                        if (time2 - this.lastInboundActivity >= this.keepAlive + 100) {
                                            try {
                                                Object[] objArr = new Object[5];
                                                objArr[0] = new Long(this.keepAlive);
                                                objArr[1] = new Long(this.lastOutboundActivity);
                                                objArr[2] = new Long(this.lastInboundActivity);
                                                time2 = time2;
                                                try {
                                                    objArr[3] = new Long(time2);
                                                    objArr[4] = new Long(this.lastPing);
                                                    logger.severe(str, "checkForActivity", "619", objArr);
                                                    throw ExceptionHelper.createMqttException(32000);
                                                } catch (Throwable th) {
                                                    th = th;
                                                    throw th;
                                                }
                                            } catch (Throwable th2) {
                                                th = th2;
                                                throw th;
                                            }
                                        }
                                        time2 = time2;
                                    } catch (Throwable th3) {
                                        th = th3;
                                        obj = obj2;
                                    }
                                } catch (Throwable th4) {
                                    th = th4;
                                    obj = obj2;
                                }
                            } else {
                                obj = obj2;
                            }
                            if (i == 0) {
                                try {
                                    long time3 = time2;
                                    try {
                                        if (time2 - this.lastOutboundActivity >= this.keepAlive * 2) {
                                            Object[] objArr2 = new Object[5];
                                            objArr2[0] = new Long(this.keepAlive);
                                            objArr2[1] = new Long(this.lastOutboundActivity);
                                            objArr2[2] = new Long(this.lastInboundActivity);
                                            try {
                                                objArr2[3] = new Long(time3);
                                                objArr2[4] = new Long(this.lastPing);
                                                logger.severe(str, "checkForActivity", "642", objArr2);
                                                throw ExceptionHelper.createMqttException(32002);
                                            } catch (Throwable th5) {
                                                th = th5;
                                                throw th;
                                            }
                                        }
                                        time = time3;
                                    } catch (Throwable th6) {
                                        th = th6;
                                    }
                                } catch (Throwable th7) {
                                    th = th7;
                                }
                            } else {
                                time = time2;
                            }
                            if ((i != 0 || time - this.lastInboundActivity < this.keepAlive - 100) && time - this.lastOutboundActivity < this.keepAlive - 100) {
                                logger.fine(str, "checkForActivity", "634", null);
                                nextPingTime = Math.max(1L, getKeepAlive() - (time - this.lastOutboundActivity));
                            } else {
                                logger.fine(str, "checkForActivity", "620", new Object[]{new Long(this.keepAlive), new Long(this.lastOutboundActivity), new Long(this.lastInboundActivity)});
                                token = new MqttToken(this.clientComms.getClient().getClientId());
                                if (pingCallback != null) {
                                    token.setActionCallback(pingCallback);
                                }
                                this.tokenStore.saveToken(token, this.pingCommand);
                                this.pendingFlows.insertElementAt(this.pingCommand, 0);
                                nextPingTime = getKeepAlive();
                                try {
                                    notifyQueueLock();
                                } catch (Throwable th8) {
                                    th = th8;
                                    throw th;
                                }
                            }
                            logger.fine(str, "checkForActivity", "624", new Object[]{new Long(nextPingTime)});
                            this.pingSender.schedule(nextPingTime);
                        } catch (Throwable th9) {
                            th = th9;
                        }
                    } catch (Throwable th10) {
                        th = th10;
                        obj = obj2;
                    }
                }
            }
            return token;
        }
    }

    protected MqttWireMessage get() throws MqttException {
        MqttWireMessage result = null;
        synchronized (this.queueLock) {
            while (result == null) {
                if ((this.pendingMessages.isEmpty() && this.pendingFlows.isEmpty()) || (this.pendingFlows.isEmpty() && this.actualInFlight >= this.maxInflight)) {
                    try {
                        Logger logger = log;
                        String str = CLASS_NAME;
                        logger.fine(str, "get", "644");
                        this.queueLock.wait();
                        logger.fine(str, "get", "647");
                    } catch (InterruptedException e) {
                    }
                }
                if (!this.connected && (this.pendingFlows.isEmpty() || !(((MqttWireMessage) this.pendingFlows.elementAt(0)) instanceof MqttConnect))) {
                    log.fine(CLASS_NAME, "get", "621");
                    return null;
                }
                if (!this.pendingFlows.isEmpty()) {
                    result = (MqttWireMessage) this.pendingFlows.remove(0);
                    if (result instanceof MqttPubRel) {
                        this.inFlightPubRels++;
                        log.fine(CLASS_NAME, "get", "617", new Object[]{new Integer(this.inFlightPubRels)});
                    }
                    checkQuiesceLock();
                } else if (!this.pendingMessages.isEmpty()) {
                    if (this.actualInFlight < this.maxInflight) {
                        result = (MqttWireMessage) this.pendingMessages.elementAt(0);
                        this.pendingMessages.removeElementAt(0);
                        this.actualInFlight++;
                        log.fine(CLASS_NAME, "get", "623", new Object[]{new Integer(this.actualInFlight)});
                    } else {
                        log.fine(CLASS_NAME, "get", "622");
                    }
                }
            }
            return result;
        }
    }

    public void setKeepAliveInterval(long interval) {
        this.keepAlive = interval;
    }

    public void notifySentBytes(int sentBytesCount) {
        if (sentBytesCount > 0) {
            this.lastOutboundActivity = System.currentTimeMillis();
        }
        log.fine(CLASS_NAME, "notifySentBytes", "643", new Object[]{new Integer(sentBytesCount)});
    }

    protected void notifySent(MqttWireMessage message) {
        this.lastOutboundActivity = System.currentTimeMillis();
        Logger logger = log;
        String str = CLASS_NAME;
        logger.fine(str, "notifySent", "625", new Object[]{message.getKey()});
        MqttToken token = this.tokenStore.getToken(message);
        token.internalTok.notifySent();
        if (message instanceof MqttPingReq) {
            synchronized (this.pingOutstandingLock) {
                long time = System.currentTimeMillis();
                synchronized (this.pingOutstandingLock) {
                    this.lastPing = time;
                    this.pingOutstanding++;
                }
                logger.fine(str, "notifySent", "635", new Object[]{new Integer(this.pingOutstanding)});
            }
            return;
        }
        if ((message instanceof MqttPublish) && ((MqttPublish) message).getMessage().getQos() == 0) {
            token.internalTok.markComplete(null, null);
            this.callback.asyncOperationComplete(token);
            decrementInFlight();
            releaseMessageId(message.getMessageId());
            this.tokenStore.removeToken(message);
            checkQuiesceLock();
        }
    }

    private void decrementInFlight() {
        synchronized (this.queueLock) {
            this.actualInFlight--;
            log.fine(CLASS_NAME, "decrementInFlight", "646", new Object[]{new Integer(this.actualInFlight)});
            if (!checkQuiesceLock()) {
                this.queueLock.notifyAll();
            }
        }
    }

    protected boolean checkQuiesceLock() {
        int tokC = this.tokenStore.count();
        if (!this.quiescing || tokC != 0 || this.pendingFlows.size() != 0 || !this.callback.isQuiesced()) {
            return false;
        }
        log.fine(CLASS_NAME, "checkQuiesceLock", "626", new Object[]{new Boolean(this.quiescing), new Integer(this.actualInFlight), new Integer(this.pendingFlows.size()), new Integer(this.inFlightPubRels), Boolean.valueOf(this.callback.isQuiesced()), new Integer(tokC)});
        synchronized (this.quiesceLock) {
            this.quiesceLock.notifyAll();
        }
        return true;
    }

    public void notifyReceivedBytes(int receivedBytesCount) {
        if (receivedBytesCount > 0) {
            this.lastInboundActivity = System.currentTimeMillis();
        }
        log.fine(CLASS_NAME, "notifyReceivedBytes", "630", new Object[]{new Integer(receivedBytesCount)});
    }

    protected void notifyReceivedAck(MqttAck ack) throws MqttException {
        this.lastInboundActivity = System.currentTimeMillis();
        Logger logger = log;
        String str = CLASS_NAME;
        logger.fine(str, "notifyReceivedAck", "627", new Object[]{new Integer(ack.getMessageId()), ack});
        MqttToken token = this.tokenStore.getToken(ack);
        if (token == null) {
            logger.fine(str, "notifyReceivedAck", "662", new Object[]{new Integer(ack.getMessageId())});
        } else if (ack instanceof MqttPubRec) {
            MqttPubRel rel = new MqttPubRel((MqttPubRec) ack);
            send(rel, token);
        } else if ((ack instanceof MqttPubAck) || (ack instanceof MqttPubComp)) {
            notifyResult(ack, token, null);
        } else if (ack instanceof MqttPingResp) {
            synchronized (this.pingOutstandingLock) {
                this.pingOutstanding = Math.max(0, this.pingOutstanding - 1);
                notifyResult(ack, token, null);
                if (this.pingOutstanding == 0) {
                    this.tokenStore.removeToken(ack);
                }
            }
            logger.fine(str, "notifyReceivedAck", "636", new Object[]{new Integer(this.pingOutstanding)});
        } else if (ack instanceof MqttConnack) {
            int rc = ((MqttConnack) ack).getReturnCode();
            if (rc == 0) {
                synchronized (this.queueLock) {
                    if (this.cleanSession) {
                        clearState();
                        this.tokenStore.saveToken(token, ack);
                    }
                    this.inFlightPubRels = 0;
                    this.actualInFlight = 0;
                    restoreInflightMessages();
                    connected();
                }
                this.clientComms.connectComplete((MqttConnack) ack, null);
                notifyResult(ack, token, null);
                this.tokenStore.removeToken(ack);
                synchronized (this.queueLock) {
                    this.queueLock.notifyAll();
                }
            } else {
                MqttException mex = ExceptionHelper.createMqttException(rc);
                throw mex;
            }
        } else {
            notifyResult(ack, token, null);
            releaseMessageId(ack.getMessageId());
            this.tokenStore.removeToken(ack);
        }
        checkQuiesceLock();
    }

    protected void notifyReceivedMsg(MqttWireMessage message) throws MqttException {
        this.lastInboundActivity = System.currentTimeMillis();
        log.fine(CLASS_NAME, "notifyReceivedMsg", "651", new Object[]{new Integer(message.getMessageId()), message});
        if (!this.quiescing) {
            if (message instanceof MqttPublish) {
                MqttPublish send = (MqttPublish) message;
                switch (send.getMessage().getQos()) {
                    case 0:
                    case 1:
                        CommsCallback commsCallback = this.callback;
                        if (commsCallback != null) {
                            commsCallback.messageArrived(send);
                            break;
                        }
                        break;
                    case 2:
                        this.persistence.put(getReceivedPersistenceKey(message), (MqttPublish) message);
                        this.inboundQoS2.put(new Integer(send.getMessageId()), send);
                        send(new MqttPubRec(send), null);
                        break;
                }
            }
            if (message instanceof MqttPubRel) {
                MqttPublish sendMsg = (MqttPublish) this.inboundQoS2.get(new Integer(message.getMessageId()));
                if (sendMsg != null) {
                    CommsCallback commsCallback2 = this.callback;
                    if (commsCallback2 != null) {
                        commsCallback2.messageArrived(sendMsg);
                        return;
                    }
                    return;
                }
                MqttPubComp pubComp = new MqttPubComp(message.getMessageId());
                send(pubComp, null);
            }
        }
    }

    protected void notifyComplete(MqttToken token) throws MqttException {
        MqttWireMessage message = token.internalTok.getWireMessage();
        if (message != null && (message instanceof MqttAck)) {
            Logger logger = log;
            String str = CLASS_NAME;
            logger.fine(str, "notifyComplete", "629", new Object[]{new Integer(message.getMessageId()), token, message});
            MqttAck ack = (MqttAck) message;
            if (ack instanceof MqttPubAck) {
                this.persistence.remove(getSendPersistenceKey(message));
                this.outboundQoS1.remove(new Integer(ack.getMessageId()));
                decrementInFlight();
                releaseMessageId(message.getMessageId());
                this.tokenStore.removeToken(message);
                logger.fine(str, "notifyComplete", "650", new Object[]{new Integer(ack.getMessageId())});
            } else if (ack instanceof MqttPubComp) {
                this.persistence.remove(getSendPersistenceKey(message));
                this.persistence.remove(getSendConfirmPersistenceKey(message));
                this.outboundQoS2.remove(new Integer(ack.getMessageId()));
                this.inFlightPubRels--;
                decrementInFlight();
                releaseMessageId(message.getMessageId());
                this.tokenStore.removeToken(message);
                logger.fine(str, "notifyComplete", "645", new Object[]{new Integer(ack.getMessageId()), new Integer(this.inFlightPubRels)});
            }
            checkQuiesceLock();
        }
    }

    protected void notifyResult(MqttWireMessage ack, MqttToken token, MqttException ex) {
        token.internalTok.markComplete(ack, ex);
        token.internalTok.notifyComplete();
        if (ack != null && (ack instanceof MqttAck) && !(ack instanceof MqttPubRec)) {
            log.fine(CLASS_NAME, "notifyResult", "648", new Object[]{token.internalTok.getKey(), ack, ex});
            this.callback.asyncOperationComplete(token);
        }
        if (ack == null) {
            log.fine(CLASS_NAME, "notifyResult", "649", new Object[]{token.internalTok.getKey(), ex});
            this.callback.asyncOperationComplete(token);
        }
    }

    public void connected() {
        log.fine(CLASS_NAME, "connected", "631");
        this.connected = true;
        this.pingSender.start();
    }

    public Vector resolveOldTokens(MqttException reason) {
        log.fine(CLASS_NAME, "resolveOldTokens", "632", new Object[]{reason});
        MqttException shutReason = reason;
        if (reason == null) {
            shutReason = new MqttException(32102);
        }
        Vector outT = this.tokenStore.getOutstandingTokens();
        Enumeration outTE = outT.elements();
        while (outTE.hasMoreElements()) {
            MqttToken tok = (MqttToken) outTE.nextElement();
            synchronized (tok) {
                if (!tok.isComplete() && !tok.internalTok.isCompletePending() && tok.getException() == null) {
                    tok.internalTok.setException(shutReason);
                }
            }
            if (!(tok instanceof MqttDeliveryToken)) {
                this.tokenStore.removeToken(tok.internalTok.getKey());
            }
        }
        return outT;
    }

    public void disconnected(MqttException reason) {
        log.fine(CLASS_NAME, "disconnected", "633", new Object[]{reason});
        this.connected = false;
        try {
            if (this.cleanSession) {
                clearState();
            }
            this.pendingMessages.clear();
            this.pendingFlows.clear();
            synchronized (this.pingOutstandingLock) {
                this.pingOutstanding = 0;
            }
        } catch (MqttException e) {
        }
    }

    private synchronized void releaseMessageId(int msgId) {
        this.inUseMsgIds.remove(new Integer(msgId));
    }

    private synchronized int getNextMessageId() throws MqttException {
        int startingMessageId = this.nextMsgId;
        int loopCount = 0;
        do {
            int i = this.nextMsgId + 1;
            this.nextMsgId = i;
            if (i > 65535) {
                this.nextMsgId = 1;
            }
            if (this.nextMsgId == startingMessageId && (loopCount = loopCount + 1) == 2) {
                throw ExceptionHelper.createMqttException(32001);
            }
        } while (this.inUseMsgIds.containsKey(new Integer(this.nextMsgId)));
        Integer id = new Integer(this.nextMsgId);
        this.inUseMsgIds.put(id, id);
        return this.nextMsgId;
    }

    public void quiesce(long timeout) {
        if (timeout > 0) {
            Logger logger = log;
            String str = CLASS_NAME;
            logger.fine(str, "quiesce", "637", new Object[]{new Long(timeout)});
            synchronized (this.queueLock) {
                this.quiescing = true;
            }
            this.callback.quiesce();
            notifyQueueLock();
            synchronized (this.quiesceLock) {
                try {
                    int tokc = this.tokenStore.count();
                    if (tokc > 0 || this.pendingFlows.size() > 0 || !this.callback.isQuiesced()) {
                        logger.fine(str, "quiesce", "639", new Object[]{new Integer(this.actualInFlight), new Integer(this.pendingFlows.size()), new Integer(this.inFlightPubRels), new Integer(tokc)});
                        this.quiesceLock.wait(timeout);
                    }
                } catch (InterruptedException e) {
                }
            }
            synchronized (this.queueLock) {
                this.pendingMessages.clear();
                this.pendingFlows.clear();
                this.quiescing = false;
                this.actualInFlight = 0;
            }
            log.fine(CLASS_NAME, "quiesce", "640");
        }
    }

    public void notifyQueueLock() {
        synchronized (this.queueLock) {
            log.fine(CLASS_NAME, "notifyQueueLock", "638");
            this.queueLock.notifyAll();
        }
    }

    protected void deliveryComplete(MqttPublish message) throws MqttPersistenceException {
        log.fine(CLASS_NAME, "deliveryComplete", "641", new Object[]{new Integer(message.getMessageId())});
        this.persistence.remove(getReceivedPersistenceKey(message));
        this.inboundQoS2.remove(new Integer(message.getMessageId()));
    }

    protected void deliveryComplete(int messageId) throws MqttPersistenceException {
        log.fine(CLASS_NAME, "deliveryComplete", "641", new Object[]{new Integer(messageId)});
        this.persistence.remove(getReceivedPersistenceKey(messageId));
        this.inboundQoS2.remove(new Integer(messageId));
    }

    public int getActualInFlight() {
        return this.actualInFlight;
    }

    public int getMaxInFlight() {
        return this.maxInflight;
    }

    protected void close() {
        this.inUseMsgIds.clear();
        this.pendingMessages.clear();
        this.pendingFlows.clear();
        this.outboundQoS2.clear();
        this.outboundQoS1.clear();
        this.outboundQoS0.clear();
        this.inboundQoS2.clear();
        this.tokenStore.clear();
        this.inUseMsgIds = null;
        this.pendingMessages = null;
        this.pendingFlows = null;
        this.outboundQoS2 = null;
        this.outboundQoS1 = null;
        this.outboundQoS0 = null;
        this.inboundQoS2 = null;
        this.tokenStore = null;
        this.callback = null;
        this.clientComms = null;
        this.persistence = null;
        this.pingCommand = null;
    }

    public Properties getDebug() {
        Properties props = new Properties();
        props.put("In use msgids", this.inUseMsgIds);
        props.put("pendingMessages", this.pendingMessages);
        props.put("pendingFlows", this.pendingFlows);
        props.put("maxInflight", new Integer(this.maxInflight));
        props.put("nextMsgID", new Integer(this.nextMsgId));
        props.put("actualInFlight", new Integer(this.actualInFlight));
        props.put("inFlightPubRels", new Integer(this.inFlightPubRels));
        props.put("quiescing", Boolean.valueOf(this.quiescing));
        props.put("pingoutstanding", new Integer(this.pingOutstanding));
        props.put("lastOutboundActivity", new Long(this.lastOutboundActivity));
        props.put("lastInboundActivity", new Long(this.lastInboundActivity));
        props.put("outboundQoS2", this.outboundQoS2);
        props.put("outboundQoS1", this.outboundQoS1);
        props.put("outboundQoS0", this.outboundQoS0);
        props.put("inboundQoS2", this.inboundQoS2);
        props.put("tokens", this.tokenStore);
        return props;
    }
}
