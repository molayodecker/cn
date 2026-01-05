package com.google.zxing.pdf417.decoder;

import com.google.zxing.FormatException;
import com.google.zxing.common.CharacterSetECI;
import com.google.zxing.common.DecoderResult;
import com.google.zxing.pdf417.PDF417ResultMetadata;
import java.io.ByteArrayOutputStream;
import java.math.BigInteger;
import java.nio.charset.Charset;
import java.util.Arrays;
import kotlin.text.Typography;
import org.apache.http.message.TokenParser;

/* loaded from: classes2.dex */
final class DecodedBitStreamParser {
    private static final int AL = 28;
    private static final int AS = 27;
    private static final int BEGIN_MACRO_PDF417_CONTROL_BLOCK = 928;
    private static final int BEGIN_MACRO_PDF417_OPTIONAL_FIELD = 923;
    private static final int BYTE_COMPACTION_MODE_LATCH = 901;
    private static final int BYTE_COMPACTION_MODE_LATCH_6 = 924;
    private static final int ECI_CHARSET = 927;
    private static final int ECI_GENERAL_PURPOSE = 926;
    private static final int ECI_USER_DEFINED = 925;
    private static final BigInteger[] EXP900;
    private static final int LL = 27;
    private static final int MACRO_PDF417_TERMINATOR = 922;
    private static final int MAX_NUMERIC_CODEWORDS = 15;
    private static final int ML = 28;
    private static final int MODE_SHIFT_TO_BYTE_COMPACTION_MODE = 913;
    private static final int NUMBER_OF_SEQUENCE_CODEWORDS = 2;
    private static final int NUMERIC_COMPACTION_MODE_LATCH = 902;
    private static final int PAL = 29;
    private static final int PL = 25;
    private static final int PS = 29;
    private static final int TEXT_COMPACTION_MODE_LATCH = 900;
    private static final char[] PUNCT_CHARS = {';', Typography.less, Typography.greater, '@', '[', TokenParser.ESCAPE, ']', '_', '`', '~', '!', TokenParser.CR, '\t', ',', ':', '\n', '-', '.', Typography.dollar, '/', '\"', '|', '*', '(', ')', '?', '{', '}', '\''};
    private static final char[] MIXED_CHARS = {'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', Typography.amp, TokenParser.CR, '\t', ',', ':', '#', '-', '.', Typography.dollar, '/', '+', '%', '*', '=', '^'};
    private static final Charset DEFAULT_ENCODING = Charset.forName("ISO-8859-1");

    private enum Mode {
        ALPHA,
        LOWER,
        MIXED,
        PUNCT,
        ALPHA_SHIFT,
        PUNCT_SHIFT
    }

    static {
        BigInteger[] bigIntegerArr = new BigInteger[16];
        EXP900 = bigIntegerArr;
        bigIntegerArr[0] = BigInteger.ONE;
        BigInteger nineHundred = BigInteger.valueOf(900L);
        bigIntegerArr[1] = nineHundred;
        int i = 2;
        while (true) {
            BigInteger[] bigIntegerArr2 = EXP900;
            if (i < bigIntegerArr2.length) {
                bigIntegerArr2[i] = bigIntegerArr2[i - 1].multiply(nineHundred);
                i++;
            } else {
                return;
            }
        }
    }

    private DecodedBitStreamParser() {
    }

    static DecoderResult decode(int[] codewords, String ecLevel) throws FormatException {
        int codeIndex;
        StringBuilder result = new StringBuilder(codewords.length * 2);
        Charset encoding = DEFAULT_ENCODING;
        int code = codewords[1];
        PDF417ResultMetadata resultMetadata = new PDF417ResultMetadata();
        for (int codeIndex2 = 1 + 1; codeIndex2 < codewords[0]; codeIndex2 = codeIndex + 1) {
            switch (code) {
                case 900:
                    codeIndex = textCompaction(codewords, codeIndex2, result);
                    break;
                case 901:
                case 924:
                    codeIndex = byteCompaction(code, codewords, encoding, codeIndex2, result);
                    break;
                case 902:
                    codeIndex = numericCompaction(codewords, codeIndex2, result);
                    break;
                case 913:
                    result.append((char) codewords[codeIndex2]);
                    codeIndex = codeIndex2 + 1;
                    break;
                case 922:
                case 923:
                    throw FormatException.getFormatInstance();
                case 925:
                    codeIndex = codeIndex2 + 1;
                    break;
                case 926:
                    codeIndex = codeIndex2 + 2;
                    break;
                case 927:
                    int codeIndex3 = codeIndex2 + 1;
                    CharacterSetECI charsetECI = CharacterSetECI.getCharacterSetECIByValue(codewords[codeIndex2]);
                    encoding = Charset.forName(charsetECI.name());
                    codeIndex = codeIndex3;
                    break;
                case 928:
                    codeIndex = decodeMacroBlock(codewords, codeIndex2, resultMetadata);
                    break;
                default:
                    codeIndex = textCompaction(codewords, codeIndex2 - 1, result);
                    break;
            }
            if (codeIndex < codewords.length) {
                code = codewords[codeIndex];
            } else {
                throw FormatException.getFormatInstance();
            }
        }
        if (result.length() == 0) {
            throw FormatException.getFormatInstance();
        }
        DecoderResult decoderResult = new DecoderResult(null, result.toString(), null, ecLevel);
        decoderResult.setOther(resultMetadata);
        return decoderResult;
    }

    private static int decodeMacroBlock(int[] codewords, int codeIndex, PDF417ResultMetadata resultMetadata) throws FormatException {
        if (codeIndex + 2 > codewords[0]) {
            throw FormatException.getFormatInstance();
        }
        int[] segmentIndexArray = new int[2];
        int i = 0;
        while (i < 2) {
            segmentIndexArray[i] = codewords[codeIndex];
            i++;
            codeIndex++;
        }
        resultMetadata.setSegmentIndex(Integer.parseInt(decodeBase900toBase10(segmentIndexArray, 2)));
        StringBuilder fileId = new StringBuilder();
        int codeIndex2 = textCompaction(codewords, codeIndex, fileId);
        resultMetadata.setFileId(fileId.toString());
        if (codewords[codeIndex2] == 923) {
            int code = codeIndex2 + 1;
            int[] additionalOptionCodeWords = new int[codewords[0] - code];
            int additionalOptionCodeWordsIndex = 0;
            boolean end = false;
            while (code < codewords[0] && !end) {
                int codeIndex3 = code + 1;
                int code2 = codewords[code];
                if (code2 < 900) {
                    additionalOptionCodeWords[additionalOptionCodeWordsIndex] = code2;
                    code = codeIndex3;
                    additionalOptionCodeWordsIndex++;
                } else {
                    switch (code2) {
                        case 922:
                            resultMetadata.setLastSegment(true);
                            end = true;
                            code = codeIndex3 + 1;
                            break;
                        default:
                            throw FormatException.getFormatInstance();
                    }
                }
            }
            resultMetadata.setOptionalData(Arrays.copyOf(additionalOptionCodeWords, additionalOptionCodeWordsIndex));
            return code;
        }
        if (codewords[codeIndex2] == 922) {
            resultMetadata.setLastSegment(true);
            return codeIndex2 + 1;
        }
        return codeIndex2;
    }

    private static int textCompaction(int[] codewords, int code, StringBuilder result) {
        int[] textCompactionData = new int[(codewords[0] - code) * 2];
        int[] byteCompactionData = new int[(codewords[0] - code) * 2];
        int index = 0;
        boolean end = false;
        while (code < codewords[0] && !end) {
            int codeIndex = code + 1;
            int code2 = codewords[code];
            if (code2 >= 900) {
                switch (code2) {
                    case 900:
                        textCompactionData[index] = 900;
                        code = codeIndex;
                        index++;
                        break;
                    case 901:
                    case 902:
                    case 922:
                    case 923:
                    case 924:
                    case 928:
                        end = true;
                        code = codeIndex - 1;
                        break;
                    case 913:
                        textCompactionData[index] = 913;
                        byteCompactionData[index] = codewords[codeIndex];
                        index++;
                        code = codeIndex + 1;
                        break;
                    default:
                        code = codeIndex;
                        break;
                }
            } else {
                textCompactionData[index] = code2 / 30;
                textCompactionData[index + 1] = code2 % 30;
                index += 2;
                code = codeIndex;
            }
        }
        decodeTextCompaction(textCompactionData, byteCompactionData, index, result);
        return code;
    }

    private static void decodeTextCompaction(int[] textCompactionData, int[] byteCompactionData, int length, StringBuilder result) {
        Mode subMode = Mode.ALPHA;
        Mode priorToShiftMode = Mode.ALPHA;
        for (int i = 0; i < length; i++) {
            int subModeCh = textCompactionData[i];
            char ch = 0;
            switch (AnonymousClass1.$SwitchMap$com$google$zxing$pdf417$decoder$DecodedBitStreamParser$Mode[subMode.ordinal()]) {
                case 1:
                    if (subModeCh < 26) {
                        ch = (char) (subModeCh + 65);
                        break;
                    } else if (subModeCh == 26) {
                        ch = TokenParser.SP;
                        break;
                    } else if (subModeCh == 27) {
                        subMode = Mode.LOWER;
                        break;
                    } else if (subModeCh == 28) {
                        subMode = Mode.MIXED;
                        break;
                    } else if (subModeCh == 29) {
                        priorToShiftMode = subMode;
                        subMode = Mode.PUNCT_SHIFT;
                        break;
                    } else if (subModeCh == 913) {
                        result.append((char) byteCompactionData[i]);
                        break;
                    } else if (subModeCh == 900) {
                        subMode = Mode.ALPHA;
                        break;
                    }
                    break;
                case 2:
                    if (subModeCh < 26) {
                        ch = (char) (subModeCh + 97);
                        break;
                    } else if (subModeCh == 26) {
                        ch = TokenParser.SP;
                        break;
                    } else if (subModeCh == 27) {
                        priorToShiftMode = subMode;
                        subMode = Mode.ALPHA_SHIFT;
                        break;
                    } else if (subModeCh == 28) {
                        subMode = Mode.MIXED;
                        break;
                    } else if (subModeCh == 29) {
                        priorToShiftMode = subMode;
                        subMode = Mode.PUNCT_SHIFT;
                        break;
                    } else if (subModeCh == 913) {
                        result.append((char) byteCompactionData[i]);
                        break;
                    } else if (subModeCh == 900) {
                        subMode = Mode.ALPHA;
                        break;
                    }
                    break;
                case 3:
                    if (subModeCh < 25) {
                        ch = MIXED_CHARS[subModeCh];
                        break;
                    } else if (subModeCh == 25) {
                        subMode = Mode.PUNCT;
                        break;
                    } else if (subModeCh == 26) {
                        ch = TokenParser.SP;
                        break;
                    } else if (subModeCh == 27) {
                        subMode = Mode.LOWER;
                        break;
                    } else if (subModeCh == 28) {
                        subMode = Mode.ALPHA;
                        break;
                    } else if (subModeCh == 29) {
                        priorToShiftMode = subMode;
                        subMode = Mode.PUNCT_SHIFT;
                        break;
                    } else if (subModeCh == 913) {
                        result.append((char) byteCompactionData[i]);
                        break;
                    } else if (subModeCh == 900) {
                        subMode = Mode.ALPHA;
                        break;
                    }
                    break;
                case 4:
                    if (subModeCh < 29) {
                        ch = PUNCT_CHARS[subModeCh];
                        break;
                    } else if (subModeCh == 29) {
                        subMode = Mode.ALPHA;
                        break;
                    } else if (subModeCh == 913) {
                        result.append((char) byteCompactionData[i]);
                        break;
                    } else if (subModeCh == 900) {
                        subMode = Mode.ALPHA;
                        break;
                    }
                    break;
                case 5:
                    subMode = priorToShiftMode;
                    if (subModeCh < 26) {
                        ch = (char) (subModeCh + 65);
                        break;
                    } else if (subModeCh == 26) {
                        ch = TokenParser.SP;
                        break;
                    } else if (subModeCh == 900) {
                        subMode = Mode.ALPHA;
                        break;
                    }
                    break;
                case 6:
                    subMode = priorToShiftMode;
                    if (subModeCh < 29) {
                        ch = PUNCT_CHARS[subModeCh];
                        break;
                    } else if (subModeCh == 29) {
                        subMode = Mode.ALPHA;
                        break;
                    } else if (subModeCh == 913) {
                        result.append((char) byteCompactionData[i]);
                        break;
                    } else if (subModeCh == 900) {
                        subMode = Mode.ALPHA;
                        break;
                    }
                    break;
            }
            if (ch != 0) {
                result.append(ch);
            }
        }
    }

    /* renamed from: com.google.zxing.pdf417.decoder.DecodedBitStreamParser$1, reason: invalid class name */
    static /* synthetic */ class AnonymousClass1 {
        static final /* synthetic */ int[] $SwitchMap$com$google$zxing$pdf417$decoder$DecodedBitStreamParser$Mode;

        static {
            int[] iArr = new int[Mode.values().length];
            $SwitchMap$com$google$zxing$pdf417$decoder$DecodedBitStreamParser$Mode = iArr;
            try {
                iArr[Mode.ALPHA.ordinal()] = 1;
            } catch (NoSuchFieldError e) {
            }
            try {
                $SwitchMap$com$google$zxing$pdf417$decoder$DecodedBitStreamParser$Mode[Mode.LOWER.ordinal()] = 2;
            } catch (NoSuchFieldError e2) {
            }
            try {
                $SwitchMap$com$google$zxing$pdf417$decoder$DecodedBitStreamParser$Mode[Mode.MIXED.ordinal()] = 3;
            } catch (NoSuchFieldError e3) {
            }
            try {
                $SwitchMap$com$google$zxing$pdf417$decoder$DecodedBitStreamParser$Mode[Mode.PUNCT.ordinal()] = 4;
            } catch (NoSuchFieldError e4) {
            }
            try {
                $SwitchMap$com$google$zxing$pdf417$decoder$DecodedBitStreamParser$Mode[Mode.ALPHA_SHIFT.ordinal()] = 5;
            } catch (NoSuchFieldError e5) {
            }
            try {
                $SwitchMap$com$google$zxing$pdf417$decoder$DecodedBitStreamParser$Mode[Mode.PUNCT_SHIFT.ordinal()] = 6;
            } catch (NoSuchFieldError e6) {
            }
        }
    }

    private static int byteCompaction(int mode, int[] codewords, Charset encoding, int codeIndex, StringBuilder result) {
        int count;
        boolean end;
        ByteArrayOutputStream decodedBytes = new ByteArrayOutputStream();
        int i = 928;
        int i2 = 902;
        long j = 900;
        if (mode != 901) {
            if (mode != 924) {
                count = codeIndex;
            } else {
                long value = 0;
                boolean end2 = false;
                int count2 = 0;
                int count3 = codeIndex;
                for (char c = 0; count3 < codewords[c] && !end2; c = 0) {
                    int codeIndex2 = count3 + 1;
                    int code = codewords[count3];
                    if (code < 900) {
                        count2++;
                        value = (value * 900) + code;
                    } else {
                        if (code != 900 && code != 901 && code != i2 && code != 924 && code != i) {
                            if (code != 923) {
                                if (code == 922) {
                                }
                            }
                            codeIndex2--;
                            end2 = true;
                        }
                        codeIndex2--;
                        end2 = true;
                    }
                    if (count2 % 5 != 0 || count2 <= 0) {
                        end = end2;
                    } else {
                        int j2 = 0;
                        while (j2 < 6) {
                            decodedBytes.write((byte) (value >> ((5 - j2) * 8)));
                            j2++;
                            end2 = end2;
                        }
                        end = end2;
                        count2 = 0;
                        value = 0;
                    }
                    end2 = end;
                    count3 = codeIndex2;
                    i = 928;
                    i2 = 902;
                }
                count = count3;
            }
        } else {
            int[] byteCompactedCodewords = new int[6];
            int nextCode = codewords[codeIndex];
            int count4 = 0;
            boolean end3 = false;
            count = codeIndex + 1;
            long value2 = 0;
            while (count < codewords[0] && !end3) {
                int count5 = count4 + 1;
                byteCompactedCodewords[count4] = nextCode;
                value2 = (value2 * j) + nextCode;
                int codeIndex3 = count + 1;
                nextCode = codewords[count];
                if (nextCode == 900 || nextCode == 901 || nextCode == 902 || nextCode == 924 || nextCode == 928 || nextCode == 923 || nextCode == 922) {
                    count = codeIndex3 - 1;
                    end3 = true;
                    count4 = count5;
                    j = 900;
                } else if (count5 % 5 != 0 || count5 <= 0) {
                    count4 = count5;
                    count = codeIndex3;
                    j = 900;
                } else {
                    for (int j3 = 0; j3 < 6; j3++) {
                        decodedBytes.write((byte) (value2 >> ((5 - j3) * 8)));
                    }
                    value2 = 0;
                    count4 = 0;
                    count = codeIndex3;
                    j = 900;
                }
            }
            int count6 = codewords[0];
            if (count == count6 && nextCode < 900) {
                byteCompactedCodewords[count4] = nextCode;
                count4++;
            }
            for (int i3 = 0; i3 < count4; i3++) {
                decodedBytes.write((byte) byteCompactedCodewords[i3]);
            }
        }
        result.append(new String(decodedBytes.toByteArray(), encoding));
        return count;
    }

    private static int numericCompaction(int[] codewords, int code, StringBuilder result) throws FormatException {
        int count = 0;
        boolean end = false;
        int[] numericCodewords = new int[15];
        while (code < codewords[0] && !end) {
            int codeIndex = code + 1;
            int code2 = codewords[code];
            if (codeIndex == codewords[0]) {
                end = true;
            }
            if (code2 < 900) {
                numericCodewords[count] = code2;
                count++;
            } else if (code2 == 900 || code2 == 901 || code2 == 924 || code2 == 928 || code2 == 923 || code2 == 922) {
                codeIndex--;
                end = true;
            }
            if ((count % 15 == 0 || code2 == 902 || end) && count > 0) {
                String s = decodeBase900toBase10(numericCodewords, count);
                result.append(s);
                count = 0;
            }
            code = codeIndex;
        }
        return code;
    }

    private static String decodeBase900toBase10(int[] codewords, int count) throws FormatException {
        BigInteger result = BigInteger.ZERO;
        for (int i = 0; i < count; i++) {
            result = result.add(EXP900[(count - i) - 1].multiply(BigInteger.valueOf(codewords[i])));
        }
        String resultString = result.toString();
        if (resultString.charAt(0) != '1') {
            throw FormatException.getFormatInstance();
        }
        return resultString.substring(1);
    }
}
