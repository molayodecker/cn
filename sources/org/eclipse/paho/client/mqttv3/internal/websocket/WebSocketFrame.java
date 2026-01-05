package org.eclipse.paho.client.mqttv3.internal.websocket;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.Random;
import kotlin.UByte;
import kotlin.jvm.internal.ByteCompanionObject;

/* loaded from: classes3.dex */
public class WebSocketFrame {
    public static final int frameLengthOverhead = 6;
    private boolean closeFlag;
    private boolean fin;
    private byte opcode;
    private byte[] payload;

    public byte getOpcode() {
        return this.opcode;
    }

    public boolean isFin() {
        return this.fin;
    }

    public byte[] getPayload() {
        return this.payload;
    }

    public boolean isCloseFlag() {
        return this.closeFlag;
    }

    public WebSocketFrame(byte opcode, boolean fin, byte[] payload) {
        this.closeFlag = false;
        this.opcode = opcode;
        this.fin = fin;
        this.payload = payload;
    }

    public WebSocketFrame(byte[] rawFrame) {
        this.closeFlag = false;
        ByteBuffer buffer = ByteBuffer.wrap(rawFrame);
        setFinAndOpCode(buffer.get());
        byte b = buffer.get();
        boolean masked = (b & ByteCompanionObject.MIN_VALUE) != 0;
        int payloadLength = (byte) (b & ByteCompanionObject.MAX_VALUE);
        int byteCount = 0;
        if (payloadLength == 127) {
            byteCount = 8;
        } else if (payloadLength == 126) {
            byteCount = 2;
        }
        while (true) {
            byteCount--;
            if (byteCount <= 0) {
                break;
            } else {
                payloadLength |= (buffer.get() & UByte.MAX_VALUE) << (byteCount * 8);
            }
        }
        byte[] maskingKey = null;
        if (masked) {
            maskingKey = new byte[4];
            buffer.get(maskingKey, 0, 4);
        }
        byte[] bArr = new byte[payloadLength];
        this.payload = bArr;
        buffer.get(bArr, 0, payloadLength);
        if (masked) {
            int i = 0;
            while (true) {
                byte[] bArr2 = this.payload;
                if (i < bArr2.length) {
                    bArr2[i] = (byte) (bArr2[i] ^ maskingKey[i % 4]);
                    i++;
                } else {
                    return;
                }
            }
        }
    }

    private void setFinAndOpCode(byte incomingByte) {
        this.fin = (incomingByte & ByteCompanionObject.MIN_VALUE) != 0;
        this.opcode = (byte) (incomingByte & 15);
    }

    public WebSocketFrame(InputStream input) throws IOException {
        this.closeFlag = false;
        byte firstByte = (byte) input.read();
        setFinAndOpCode(firstByte);
        byte b = this.opcode;
        if (b == 2) {
            byte maskLengthByte = (byte) input.read();
            boolean masked = (maskLengthByte & ByteCompanionObject.MIN_VALUE) != 0;
            int payloadLength = (byte) (maskLengthByte & ByteCompanionObject.MAX_VALUE);
            int byteCount = 0;
            if (payloadLength == 127) {
                byteCount = 8;
            } else if (payloadLength == 126) {
                byteCount = 2;
            }
            payloadLength = byteCount > 0 ? 0 : payloadLength;
            while (true) {
                byteCount--;
                if (byteCount < 0) {
                    break;
                } else {
                    payloadLength |= (((byte) input.read()) & UByte.MAX_VALUE) << (byteCount * 8);
                }
            }
            byte[] maskingKey = null;
            if (masked) {
                maskingKey = new byte[4];
                input.read(maskingKey, 0, 4);
            }
            this.payload = new byte[payloadLength];
            int offsetIndex = 0;
            int tempLength = payloadLength;
            while (offsetIndex != payloadLength) {
                int bytesRead = input.read(this.payload, offsetIndex, tempLength);
                offsetIndex += bytesRead;
                tempLength -= bytesRead;
            }
            if (masked) {
                int i = 0;
                while (true) {
                    byte[] bArr = this.payload;
                    if (i < bArr.length) {
                        bArr[i] = (byte) (bArr[i] ^ maskingKey[i % 4]);
                        i++;
                    } else {
                        return;
                    }
                }
            }
        } else if (b == 8) {
            this.closeFlag = true;
        } else {
            StringBuffer stringBuffer = new StringBuffer("Invalid Frame: Opcode: ");
            stringBuffer.append((int) this.opcode);
            throw new IOException(stringBuffer.toString());
        }
    }

    public byte[] encodeFrame() {
        byte[] bArr = this.payload;
        int length = bArr.length + 6;
        if (bArr.length > 65535) {
            length += 8;
        } else if (bArr.length >= 126) {
            length += 2;
        }
        ByteBuffer buffer = ByteBuffer.allocate(length);
        appendFinAndOpCode(buffer, this.opcode, this.fin);
        byte[] mask = generateMaskingKey();
        appendLengthAndMask(buffer, this.payload.length, mask);
        int i = 0;
        while (true) {
            byte[] bArr2 = this.payload;
            if (i < bArr2.length) {
                byte b = (byte) (bArr2[i] ^ mask[i % 4]);
                bArr2[i] = b;
                buffer.put(b);
                i++;
            } else {
                buffer.flip();
                return buffer.array();
            }
        }
    }

    public static void appendLengthAndMask(ByteBuffer buffer, int length, byte[] mask) {
        if (mask != null) {
            appendLength(buffer, length, true);
            buffer.put(mask);
        } else {
            appendLength(buffer, length, false);
        }
    }

    private static void appendLength(ByteBuffer buffer, int length, boolean masked) {
        if (length < 0) {
            throw new IllegalArgumentException("Length cannot be negative");
        }
        byte b = masked ? ByteCompanionObject.MIN_VALUE : (byte) 0;
        if (length <= 65535) {
            if (length >= 126) {
                buffer.put((byte) (b | 126));
                buffer.put((byte) (length >> 8));
                buffer.put((byte) (length & 255));
                return;
            }
            buffer.put((byte) (b | length));
            return;
        }
        buffer.put((byte) (b | ByteCompanionObject.MAX_VALUE));
        buffer.put((byte) 0);
        buffer.put((byte) 0);
        buffer.put((byte) 0);
        buffer.put((byte) 0);
        buffer.put((byte) ((length >> 24) & 255));
        buffer.put((byte) ((length >> 16) & 255));
        buffer.put((byte) ((length >> 8) & 255));
        buffer.put((byte) (length & 255));
    }

    public static void appendFinAndOpCode(ByteBuffer buffer, byte opcode, boolean fin) {
        byte b = 0;
        if (fin) {
            b = (byte) (0 | 128);
        }
        buffer.put((byte) ((opcode & 15) | b));
    }

    public static byte[] generateMaskingKey() {
        Random randomGenerator = new Random();
        int a = randomGenerator.nextInt(255);
        int b = randomGenerator.nextInt(255);
        int c = randomGenerator.nextInt(255);
        int d = randomGenerator.nextInt(255);
        return new byte[]{(byte) a, (byte) b, (byte) c, (byte) d};
    }
}
