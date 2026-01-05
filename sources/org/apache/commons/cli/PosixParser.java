package org.apache.commons.cli;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

/* loaded from: classes3.dex */
public class PosixParser extends Parser {
    private Option currentOption;
    private boolean eatTheRest;
    private Options options;
    private List tokens = new ArrayList();

    private void init() {
        this.eatTheRest = false;
        this.tokens.clear();
    }

    @Override // org.apache.commons.cli.Parser
    protected String[] flatten(Options options, String[] arguments, boolean stopAtNonOption) {
        init();
        this.options = options;
        Iterator iter = Arrays.asList(arguments).iterator();
        while (iter.hasNext()) {
            String token = (String) iter.next();
            if (token.startsWith(HelpFormatter.DEFAULT_LONG_OPT_PREFIX)) {
                int pos = token.indexOf(61);
                String opt = pos == -1 ? token : token.substring(0, pos);
                if (!options.hasOption(opt)) {
                    processNonOptionToken(token, stopAtNonOption);
                } else {
                    this.currentOption = options.getOption(opt);
                    this.tokens.add(opt);
                    if (pos != -1) {
                        this.tokens.add(token.substring(pos + 1));
                    }
                }
            } else if (HelpFormatter.DEFAULT_OPT_PREFIX.equals(token)) {
                this.tokens.add(token);
            } else if (token.startsWith(HelpFormatter.DEFAULT_OPT_PREFIX)) {
                if (token.length() == 2 || options.hasOption(token)) {
                    processOptionToken(token, stopAtNonOption);
                } else {
                    burstToken(token, stopAtNonOption);
                }
            } else {
                processNonOptionToken(token, stopAtNonOption);
            }
            gobble(iter);
        }
        List list = this.tokens;
        return (String[]) list.toArray(new String[list.size()]);
    }

    private void gobble(Iterator iter) {
        if (this.eatTheRest) {
            while (iter.hasNext()) {
                this.tokens.add(iter.next());
            }
        }
    }

    private void processNonOptionToken(String value, boolean stopAtNonOption) {
        Option option;
        if (stopAtNonOption && ((option = this.currentOption) == null || !option.hasArg())) {
            this.eatTheRest = true;
            this.tokens.add(HelpFormatter.DEFAULT_LONG_OPT_PREFIX);
        }
        this.tokens.add(value);
    }

    private void processOptionToken(String token, boolean stopAtNonOption) {
        if (stopAtNonOption && !this.options.hasOption(token)) {
            this.eatTheRest = true;
        }
        if (this.options.hasOption(token)) {
            this.currentOption = this.options.getOption(token);
        }
        this.tokens.add(token);
    }

    protected void burstToken(String token, boolean stopAtNonOption) {
        for (int i = 1; i < token.length(); i++) {
            String ch = String.valueOf(token.charAt(i));
            if (this.options.hasOption(ch)) {
                List list = this.tokens;
                StringBuffer stringBuffer = new StringBuffer();
                stringBuffer.append(HelpFormatter.DEFAULT_OPT_PREFIX);
                stringBuffer.append(ch);
                list.add(stringBuffer.toString());
                Option option = this.options.getOption(ch);
                this.currentOption = option;
                if (option.hasArg() && token.length() != i + 1) {
                    this.tokens.add(token.substring(i + 1));
                    return;
                }
            } else if (stopAtNonOption) {
                processNonOptionToken(token.substring(i), true);
                return;
            } else {
                this.tokens.add(token);
                return;
            }
        }
    }
}
