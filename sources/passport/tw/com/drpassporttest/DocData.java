package passport.tw.com.drpassporttest;

/* loaded from: classes3.dex */
public class DocData {
    public int FaceHeight;
    public int FaceWidth;
    public int Height;
    public int Width;
    public boolean bID2;
    public boolean bRFID;
    public int iReserve1;
    public int iReserve2;
    public int iType;
    public IDCardInfo mIDCardInfo;
    public PassportInfo tPasInfo;
    public byte[] BufferIR = new byte[512000];
    public byte[] BufferColor = new byte[512000];
    public byte[] BufferUV = new byte[512000];
    public byte[] BufferFace = new byte[1024];
    public byte[] BufferReserve = new byte[1024];

    public class PassportInfo {
        public boolean bCheckSum;
        public byte[] Name_CH = new byte[32];
        public byte[] Name_EN = new byte[64];
        public byte[] Surname = new byte[32];
        public byte[] GivenName = new byte[32];
        public byte[] MiddleName = new byte[32];
        public byte[] Sex = new byte[6];
        public byte[] Nationality = new byte[6];
        public byte[] BirthPlace = new byte[70];
        public byte[] BirthDate = new byte[18];
        public byte[] PassportNo = new byte[38];
        public byte[] OtherID = new byte[38];
        public byte[] IssuePlace = new byte[32];
        public byte[] IssueDate = new byte[30];
        public byte[] ExpiryDate = new byte[30];
        public byte[] Address = new byte[128];
        public byte[] Remark = new byte[32];
        public byte[] Remark1 = new byte[32];
        public byte[] Remark2 = new byte[32];
        public byte[] chMRZ1 = new byte[64];
        public byte[] chMRZ2 = new byte[64];
        public byte[] chMRZ3 = new byte[64];
        public byte[] PhotoFileName = new byte[255];

        public PassportInfo() {
        }
    }

    public class IDCardInfo {
        public int iFingerLen;
        public int iIssueCount;
        public int iType;
        public int ireserved;
        public byte[] Name = new byte[32];
        public byte[] ENName = new byte[120];
        public byte[] Sex = new byte[6];
        public byte[] Nation = new byte[20];
        public byte[] Born = new byte[18];
        public byte[] Address = new byte[256];
        public byte[] IDCardNo = new byte[38];
        public byte[] GrantDept = new byte[64];
        public byte[] UserLifeBegin = new byte[18];
        public byte[] UserLifeEnd = new byte[18];
        public byte[] reserved = new byte[38];
        public byte[] PhotoFileName = new byte[255];
        public byte[] pFinger = new byte[2048];
        public byte[] PassportID = new byte[32];
        public byte[] remark = new byte[64];

        public IDCardInfo() {
        }
    }
}
