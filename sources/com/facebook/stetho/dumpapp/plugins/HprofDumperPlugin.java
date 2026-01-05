package com.facebook.stetho.dumpapp.plugins;

import android.content.Context;
import android.os.Debug;
import com.facebook.stetho.common.Util;
import com.facebook.stetho.dumpapp.DumpException;
import com.facebook.stetho.dumpapp.DumpUsageException;
import com.facebook.stetho.dumpapp.DumperContext;
import com.facebook.stetho.dumpapp.DumperPlugin;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.util.Iterator;
import org.apache.commons.cli.HelpFormatter;

/* loaded from: classes2.dex */
public class HprofDumperPlugin implements DumperPlugin {
    private static final String NAME = "hprof";
    private final Context mContext;

    public HprofDumperPlugin(Context context) {
        this.mContext = context;
    }

    @Override // com.facebook.stetho.dumpapp.DumperPlugin
    public String getName() {
        return NAME;
    }

    @Override // com.facebook.stetho.dumpapp.DumperPlugin
    public void dump(DumperContext dumpContext) throws DumpException, IOException {
        PrintStream output = dumpContext.getStdout();
        Iterator<String> argsIter = dumpContext.getArgsAsList().iterator();
        String outputPath = argsIter.hasNext() ? argsIter.next() : null;
        if (outputPath == null) {
            usage(output);
            return;
        }
        if (HelpFormatter.DEFAULT_OPT_PREFIX.equals(outputPath)) {
            handlePipeOutput(output);
            return;
        }
        File outputFile = new File(outputPath);
        if (!outputFile.isAbsolute()) {
            outputFile = this.mContext.getFileStreamPath(outputPath);
        }
        writeHprof(outputFile);
        output.println("Wrote to " + outputFile);
    }

    private void handlePipeOutput(OutputStream output) throws DumpException {
        File hprofFile = this.mContext.getFileStreamPath("hprof-dump.hprof");
        try {
            writeHprof(hprofFile);
            try {
                InputStream input = new FileInputStream(hprofFile);
                try {
                    Util.copy(input, output, new byte[2048]);
                } finally {
                    input.close();
                }
            } catch (IOException e) {
                throw new DumpException("Failure copying " + hprofFile + " to dumper output");
            }
        } finally {
            if (hprofFile.exists()) {
                hprofFile.delete();
            }
        }
    }

    private void writeHprof(File outputPath) throws DumpException, IOException {
        try {
            truncateAndDeleteFile(outputPath);
            Debug.dumpHprofData(outputPath.getAbsolutePath());
        } catch (IOException e) {
            throw new DumpException("Failure writing to " + outputPath + ": " + e.getMessage());
        }
    }

    private static void truncateAndDeleteFile(File file) throws IOException {
        FileOutputStream out = new FileOutputStream(file);
        out.close();
        if (!file.delete()) {
            throw new IOException("Failed to delete " + file);
        }
    }

    private void usage(PrintStream output) throws DumpUsageException {
        output.println("Usage: dumpapp hprof [ path ]");
        output.println("Dump HPROF memory usage data from the running application.");
        output.println();
        output.println("Where path can be any of:");
        output.println("  -           Output directly to stdout");
        output.println("  <path>      Full path to a writable file on the device");
        output.println("  <filename>  Relative filename that will be stored in the app internal storage");
        throw new DumpUsageException("Missing path");
    }
}
