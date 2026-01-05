package com.fantasy.doubledatepicker;

import android.app.Dialog;
import android.content.Context;
import android.content.res.Resources;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import en.openvem.standardv2.R2;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.XMCommandUtil;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import org.apache.commons.cli.HelpFormatter;

/* loaded from: classes2.dex */
public class DoubleDateSelectDialog extends Dialog implements View.OnClickListener {
    public static final String DAY = "day";
    public static final String MONTH = "month";
    public static final String YEAR = "year";
    private String allowedBiggestTime;
    private String allowedSmallestTime;
    private int curDay;
    private int curMonth;
    private int curYear;
    private int day;
    private OnWheelChangedListener dayWheelListener;
    private int hour;
    private boolean isOnlyThisMonth;
    private boolean isOnlyThisYear;
    private boolean isShowMinute;
    private TextView mBeginTimeTv;
    private Context mContext;
    private WheelView mDayView;
    private TextView mEndTimeTv;
    private WheelView mHourView;
    private List<String> mListBig;
    private List<String> mListLittle;
    private WheelView mMinuteView;
    private WheelView mMonthView;
    private String mSelectEndTime;
    private String mSelectStartTime;
    private LinearLayout mTimeContainerLl;
    private TIME_TYPE mTimeType;
    private WheelView mYearView;
    private int minute;
    private int month;
    private OnWheelChangedListener monthWheelListener;
    private OnDateSelectFinished onDateSelectFinished;
    private int year;
    private OnWheelChangedListener yearWheelListener;
    private static int START_YEAR = R2.drawable.smoke_20;
    private static int END_YEAR = R2.id.action_bar_title;
    private static int START_MONTH = 1;
    private static int END_MONTH = 12;
    private static int START_DAY = 1;
    private static int END_DAY = 31;

    public interface OnDateSelectFinished {
        void onSelectFinished(String startTime, String endTime);
    }

    private enum TIME_TYPE {
        TYPE_START,
        TYPE_END
    }

    public DoubleDateSelectDialog(Context context) throws Resources.NotFoundException {
        super(context, R.style.PopBottomDialogStyle);
        this.isOnlyThisYear = false;
        this.isShowMinute = false;
        this.isOnlyThisMonth = false;
        this.mTimeType = TIME_TYPE.TYPE_START;
        this.allowedSmallestTime = "1900-01-01";
        this.allowedBiggestTime = "2099-12-31";
        this.yearWheelListener = new OnWheelChangedListener() { // from class: com.fantasy.doubledatepicker.DoubleDateSelectDialog.1
            @Override // com.fantasy.doubledatepicker.OnWheelChangedListener
            public void onChanged(WheelView wheel, int oldValue, int newValue) {
                int mEndDay;
                int year_num = DoubleDateSelectDialog.START_YEAR + newValue;
                int month_start_num = 1;
                if (year_num >= DoubleDateSelectDialog.END_YEAR || year_num <= DoubleDateSelectDialog.START_YEAR) {
                    if (year_num == DoubleDateSelectDialog.START_YEAR) {
                        DoubleDateSelectDialog.this.mMonthView.setAdapter(new NumericWheelAdapter(DoubleDateSelectDialog.START_MONTH, 12));
                        month_start_num = DoubleDateSelectDialog.START_MONTH;
                    } else if (year_num == DoubleDateSelectDialog.END_YEAR) {
                        DoubleDateSelectDialog.this.mMonthView.setAdapter(new NumericWheelAdapter(1, DoubleDateSelectDialog.END_MONTH));
                        month_start_num = 1;
                    }
                } else {
                    DoubleDateSelectDialog.this.mMonthView.setAdapter(new NumericWheelAdapter(1, 12));
                    month_start_num = 1;
                }
                DoubleDateSelectDialog.this.mMonthView.setCurrentItem(0);
                if (DoubleDateSelectDialog.this.mListBig.contains(String.valueOf(DoubleDateSelectDialog.this.mMonthView.getCurrentItem() + month_start_num))) {
                    DoubleDateSelectDialog.this.mDayView.setAdapter(new NumericWheelAdapter(1, 31));
                    mEndDay = 31;
                } else if (DoubleDateSelectDialog.this.mListLittle.contains(String.valueOf(DoubleDateSelectDialog.this.mMonthView.getCurrentItem() + month_start_num))) {
                    DoubleDateSelectDialog.this.mDayView.setAdapter(new NumericWheelAdapter(1, 30));
                    mEndDay = 30;
                } else if ((year_num % 4 != 0 || year_num % 100 == 0) && year_num % 400 != 0) {
                    DoubleDateSelectDialog.this.mDayView.setAdapter(new NumericWheelAdapter(1, 28));
                    mEndDay = 28;
                } else {
                    DoubleDateSelectDialog.this.mDayView.setAdapter(new NumericWheelAdapter(1, 29));
                    mEndDay = 29;
                }
                Log.d("darren", "year_num:" + year_num);
                Log.d("darren", "START_YEAR:" + DoubleDateSelectDialog.START_YEAR);
                int temp = DoubleDateSelectDialog.this.mMonthView.getCurrentItem() + 1;
                Log.d("darren", "mMonthView.getCurrentItem() + 1:" + temp);
                Log.d("darren", "START_MONTH:" + DoubleDateSelectDialog.START_MONTH);
                if (year_num != DoubleDateSelectDialog.START_YEAR || DoubleDateSelectDialog.this.mMonthView.getCurrentItem() + month_start_num != DoubleDateSelectDialog.START_MONTH) {
                    if (year_num == DoubleDateSelectDialog.END_YEAR && DoubleDateSelectDialog.this.mMonthView.getCurrentItem() + month_start_num == DoubleDateSelectDialog.END_MONTH) {
                        DoubleDateSelectDialog.this.mDayView.setAdapter(new NumericWheelAdapter(1, DoubleDateSelectDialog.END_DAY));
                    }
                } else {
                    DoubleDateSelectDialog.this.mDayView.setAdapter(new NumericWheelAdapter(DoubleDateSelectDialog.START_DAY, mEndDay));
                }
                DoubleDateSelectDialog.this.onScroll();
                DoubleDateSelectDialog.this.mMonthView.setCurrentItem(DoubleDateSelectDialog.this.mMonthView.getCurrentItem());
                DoubleDateSelectDialog.this.mDayView.setCurrentItem(DoubleDateSelectDialog.this.mDayView.getCurrentItem());
            }
        };
        this.monthWheelListener = new OnWheelChangedListener() { // from class: com.fantasy.doubledatepicker.DoubleDateSelectDialog.2
            @Override // com.fantasy.doubledatepicker.OnWheelChangedListener
            public void onChanged(WheelView wheel, int oldValue, int newValue) {
                int mEndDay;
                int addMonth = 1;
                if (DoubleDateSelectDialog.this.mYearView.getCurrentItem() == 0) {
                    addMonth = DoubleDateSelectDialog.START_MONTH;
                }
                int month_num = newValue + addMonth;
                if (DoubleDateSelectDialog.this.mListBig.contains(String.valueOf(month_num))) {
                    DoubleDateSelectDialog.this.mDayView.setAdapter(new NumericWheelAdapter(1, 31));
                    mEndDay = 31;
                } else if (DoubleDateSelectDialog.this.mListLittle.contains(String.valueOf(month_num))) {
                    DoubleDateSelectDialog.this.mDayView.setAdapter(new NumericWheelAdapter(1, 30));
                    mEndDay = 30;
                } else if (((DoubleDateSelectDialog.this.mYearView.getCurrentItem() + DoubleDateSelectDialog.START_YEAR) % 4 != 0 || (DoubleDateSelectDialog.this.mYearView.getCurrentItem() + DoubleDateSelectDialog.START_YEAR) % 100 == 0) && (DoubleDateSelectDialog.this.mYearView.getCurrentItem() + DoubleDateSelectDialog.START_YEAR) % 400 != 0) {
                    DoubleDateSelectDialog.this.mDayView.setAdapter(new NumericWheelAdapter(1, 28));
                    mEndDay = 28;
                } else {
                    DoubleDateSelectDialog.this.mDayView.setAdapter(new NumericWheelAdapter(1, 29));
                    mEndDay = 29;
                }
                if (month_num != DoubleDateSelectDialog.START_MONTH || DoubleDateSelectDialog.this.mYearView.getCurrentItem() + DoubleDateSelectDialog.START_YEAR != DoubleDateSelectDialog.START_YEAR) {
                    if (month_num == DoubleDateSelectDialog.END_MONTH && DoubleDateSelectDialog.this.mYearView.getCurrentItem() + DoubleDateSelectDialog.START_YEAR == DoubleDateSelectDialog.END_YEAR) {
                        DoubleDateSelectDialog.this.mDayView.setAdapter(new NumericWheelAdapter(1, DoubleDateSelectDialog.END_DAY));
                    }
                } else {
                    DoubleDateSelectDialog.this.mDayView.setAdapter(new NumericWheelAdapter(DoubleDateSelectDialog.START_DAY, mEndDay));
                }
                DoubleDateSelectDialog.this.onScroll();
                DoubleDateSelectDialog.this.mDayView.setCurrentItem(DoubleDateSelectDialog.this.mDayView.getCurrentItem());
            }
        };
        this.dayWheelListener = new OnWheelChangedListener() { // from class: com.fantasy.doubledatepicker.DoubleDateSelectDialog.3
            @Override // com.fantasy.doubledatepicker.OnWheelChangedListener
            public void onChanged(WheelView wheel, int oldValue, int newValue) {
                DoubleDateSelectDialog.this.mDayView.setCurrentItem(newValue);
                DoubleDateSelectDialog.this.onScroll();
            }
        };
        this.mContext = context;
        basicInit();
        initDialogView();
        init("", false);
        String monthS = String.format("%02d", Integer.valueOf(this.curMonth));
        String dayS = String.format("%02d", Integer.valueOf(this.curDay));
        String yearS = String.format("%02d", Integer.valueOf(this.curYear));
        this.mSelectStartTime = yearS + HelpFormatter.DEFAULT_OPT_PREFIX + monthS + HelpFormatter.DEFAULT_OPT_PREFIX + dayS;
        this.mBeginTimeTv.setText(makeFormatContent(this.mContext.getString(R.string.begin_at), yearS + "." + monthS + "." + dayS));
        this.mSelectEndTime = yearS + HelpFormatter.DEFAULT_OPT_PREFIX + monthS + HelpFormatter.DEFAULT_OPT_PREFIX + dayS;
        this.mEndTimeTv.setText(makeFormatContent(this.mContext.getString(R.string.end_at), yearS + "." + monthS + "." + dayS));
    }

    public DoubleDateSelectDialog(Context context, String allowedSmallestDate, String allowedBiggestDate) throws Resources.NotFoundException {
        super(context, R.style.PopBottomDialogStyle);
        this.isOnlyThisYear = false;
        this.isShowMinute = false;
        this.isOnlyThisMonth = false;
        this.mTimeType = TIME_TYPE.TYPE_START;
        this.allowedSmallestTime = "1900-01-01";
        this.allowedBiggestTime = "2099-12-31";
        this.yearWheelListener = new OnWheelChangedListener() { // from class: com.fantasy.doubledatepicker.DoubleDateSelectDialog.1
            @Override // com.fantasy.doubledatepicker.OnWheelChangedListener
            public void onChanged(WheelView wheel, int oldValue, int newValue) {
                int mEndDay;
                int year_num = DoubleDateSelectDialog.START_YEAR + newValue;
                int month_start_num = 1;
                if (year_num >= DoubleDateSelectDialog.END_YEAR || year_num <= DoubleDateSelectDialog.START_YEAR) {
                    if (year_num == DoubleDateSelectDialog.START_YEAR) {
                        DoubleDateSelectDialog.this.mMonthView.setAdapter(new NumericWheelAdapter(DoubleDateSelectDialog.START_MONTH, 12));
                        month_start_num = DoubleDateSelectDialog.START_MONTH;
                    } else if (year_num == DoubleDateSelectDialog.END_YEAR) {
                        DoubleDateSelectDialog.this.mMonthView.setAdapter(new NumericWheelAdapter(1, DoubleDateSelectDialog.END_MONTH));
                        month_start_num = 1;
                    }
                } else {
                    DoubleDateSelectDialog.this.mMonthView.setAdapter(new NumericWheelAdapter(1, 12));
                    month_start_num = 1;
                }
                DoubleDateSelectDialog.this.mMonthView.setCurrentItem(0);
                if (DoubleDateSelectDialog.this.mListBig.contains(String.valueOf(DoubleDateSelectDialog.this.mMonthView.getCurrentItem() + month_start_num))) {
                    DoubleDateSelectDialog.this.mDayView.setAdapter(new NumericWheelAdapter(1, 31));
                    mEndDay = 31;
                } else if (DoubleDateSelectDialog.this.mListLittle.contains(String.valueOf(DoubleDateSelectDialog.this.mMonthView.getCurrentItem() + month_start_num))) {
                    DoubleDateSelectDialog.this.mDayView.setAdapter(new NumericWheelAdapter(1, 30));
                    mEndDay = 30;
                } else if ((year_num % 4 != 0 || year_num % 100 == 0) && year_num % 400 != 0) {
                    DoubleDateSelectDialog.this.mDayView.setAdapter(new NumericWheelAdapter(1, 28));
                    mEndDay = 28;
                } else {
                    DoubleDateSelectDialog.this.mDayView.setAdapter(new NumericWheelAdapter(1, 29));
                    mEndDay = 29;
                }
                Log.d("darren", "year_num:" + year_num);
                Log.d("darren", "START_YEAR:" + DoubleDateSelectDialog.START_YEAR);
                int temp = DoubleDateSelectDialog.this.mMonthView.getCurrentItem() + 1;
                Log.d("darren", "mMonthView.getCurrentItem() + 1:" + temp);
                Log.d("darren", "START_MONTH:" + DoubleDateSelectDialog.START_MONTH);
                if (year_num != DoubleDateSelectDialog.START_YEAR || DoubleDateSelectDialog.this.mMonthView.getCurrentItem() + month_start_num != DoubleDateSelectDialog.START_MONTH) {
                    if (year_num == DoubleDateSelectDialog.END_YEAR && DoubleDateSelectDialog.this.mMonthView.getCurrentItem() + month_start_num == DoubleDateSelectDialog.END_MONTH) {
                        DoubleDateSelectDialog.this.mDayView.setAdapter(new NumericWheelAdapter(1, DoubleDateSelectDialog.END_DAY));
                    }
                } else {
                    DoubleDateSelectDialog.this.mDayView.setAdapter(new NumericWheelAdapter(DoubleDateSelectDialog.START_DAY, mEndDay));
                }
                DoubleDateSelectDialog.this.onScroll();
                DoubleDateSelectDialog.this.mMonthView.setCurrentItem(DoubleDateSelectDialog.this.mMonthView.getCurrentItem());
                DoubleDateSelectDialog.this.mDayView.setCurrentItem(DoubleDateSelectDialog.this.mDayView.getCurrentItem());
            }
        };
        this.monthWheelListener = new OnWheelChangedListener() { // from class: com.fantasy.doubledatepicker.DoubleDateSelectDialog.2
            @Override // com.fantasy.doubledatepicker.OnWheelChangedListener
            public void onChanged(WheelView wheel, int oldValue, int newValue) {
                int mEndDay;
                int addMonth = 1;
                if (DoubleDateSelectDialog.this.mYearView.getCurrentItem() == 0) {
                    addMonth = DoubleDateSelectDialog.START_MONTH;
                }
                int month_num = newValue + addMonth;
                if (DoubleDateSelectDialog.this.mListBig.contains(String.valueOf(month_num))) {
                    DoubleDateSelectDialog.this.mDayView.setAdapter(new NumericWheelAdapter(1, 31));
                    mEndDay = 31;
                } else if (DoubleDateSelectDialog.this.mListLittle.contains(String.valueOf(month_num))) {
                    DoubleDateSelectDialog.this.mDayView.setAdapter(new NumericWheelAdapter(1, 30));
                    mEndDay = 30;
                } else if (((DoubleDateSelectDialog.this.mYearView.getCurrentItem() + DoubleDateSelectDialog.START_YEAR) % 4 != 0 || (DoubleDateSelectDialog.this.mYearView.getCurrentItem() + DoubleDateSelectDialog.START_YEAR) % 100 == 0) && (DoubleDateSelectDialog.this.mYearView.getCurrentItem() + DoubleDateSelectDialog.START_YEAR) % 400 != 0) {
                    DoubleDateSelectDialog.this.mDayView.setAdapter(new NumericWheelAdapter(1, 28));
                    mEndDay = 28;
                } else {
                    DoubleDateSelectDialog.this.mDayView.setAdapter(new NumericWheelAdapter(1, 29));
                    mEndDay = 29;
                }
                if (month_num != DoubleDateSelectDialog.START_MONTH || DoubleDateSelectDialog.this.mYearView.getCurrentItem() + DoubleDateSelectDialog.START_YEAR != DoubleDateSelectDialog.START_YEAR) {
                    if (month_num == DoubleDateSelectDialog.END_MONTH && DoubleDateSelectDialog.this.mYearView.getCurrentItem() + DoubleDateSelectDialog.START_YEAR == DoubleDateSelectDialog.END_YEAR) {
                        DoubleDateSelectDialog.this.mDayView.setAdapter(new NumericWheelAdapter(1, DoubleDateSelectDialog.END_DAY));
                    }
                } else {
                    DoubleDateSelectDialog.this.mDayView.setAdapter(new NumericWheelAdapter(DoubleDateSelectDialog.START_DAY, mEndDay));
                }
                DoubleDateSelectDialog.this.onScroll();
                DoubleDateSelectDialog.this.mDayView.setCurrentItem(DoubleDateSelectDialog.this.mDayView.getCurrentItem());
            }
        };
        this.dayWheelListener = new OnWheelChangedListener() { // from class: com.fantasy.doubledatepicker.DoubleDateSelectDialog.3
            @Override // com.fantasy.doubledatepicker.OnWheelChangedListener
            public void onChanged(WheelView wheel, int oldValue, int newValue) {
                DoubleDateSelectDialog.this.mDayView.setCurrentItem(newValue);
                DoubleDateSelectDialog.this.onScroll();
            }
        };
        this.mContext = context;
        this.allowedSmallestTime = allowedSmallestDate;
        this.allowedBiggestTime = allowedBiggestDate;
        basicInit();
        initDialogView();
        init("", false);
        String monthS = String.format("%02d", Integer.valueOf(this.curMonth));
        String dayS = String.format("%02d", Integer.valueOf(this.curDay));
        String yearS = String.format("%02d", Integer.valueOf(this.curYear));
        this.mSelectStartTime = yearS + HelpFormatter.DEFAULT_OPT_PREFIX + monthS + HelpFormatter.DEFAULT_OPT_PREFIX + dayS;
        this.mBeginTimeTv.setText(makeFormatContent(this.mContext.getString(R.string.begin_at), yearS + "." + monthS + "." + dayS));
        this.mSelectEndTime = yearS + HelpFormatter.DEFAULT_OPT_PREFIX + monthS + HelpFormatter.DEFAULT_OPT_PREFIX + dayS;
        this.mEndTimeTv.setText(makeFormatContent(this.mContext.getString(R.string.end_at), yearS + "." + monthS + "." + dayS));
    }

    public DoubleDateSelectDialog(Context context, String allowedSmallestDate, String allowedBiggestDate, String defaultChooseDate) throws Resources.NotFoundException {
        super(context, R.style.PopBottomDialogStyle);
        this.isOnlyThisYear = false;
        this.isShowMinute = false;
        this.isOnlyThisMonth = false;
        this.mTimeType = TIME_TYPE.TYPE_START;
        this.allowedSmallestTime = "1900-01-01";
        this.allowedBiggestTime = "2099-12-31";
        this.yearWheelListener = new OnWheelChangedListener() { // from class: com.fantasy.doubledatepicker.DoubleDateSelectDialog.1
            @Override // com.fantasy.doubledatepicker.OnWheelChangedListener
            public void onChanged(WheelView wheel, int oldValue, int newValue) {
                int mEndDay;
                int year_num = DoubleDateSelectDialog.START_YEAR + newValue;
                int month_start_num = 1;
                if (year_num >= DoubleDateSelectDialog.END_YEAR || year_num <= DoubleDateSelectDialog.START_YEAR) {
                    if (year_num == DoubleDateSelectDialog.START_YEAR) {
                        DoubleDateSelectDialog.this.mMonthView.setAdapter(new NumericWheelAdapter(DoubleDateSelectDialog.START_MONTH, 12));
                        month_start_num = DoubleDateSelectDialog.START_MONTH;
                    } else if (year_num == DoubleDateSelectDialog.END_YEAR) {
                        DoubleDateSelectDialog.this.mMonthView.setAdapter(new NumericWheelAdapter(1, DoubleDateSelectDialog.END_MONTH));
                        month_start_num = 1;
                    }
                } else {
                    DoubleDateSelectDialog.this.mMonthView.setAdapter(new NumericWheelAdapter(1, 12));
                    month_start_num = 1;
                }
                DoubleDateSelectDialog.this.mMonthView.setCurrentItem(0);
                if (DoubleDateSelectDialog.this.mListBig.contains(String.valueOf(DoubleDateSelectDialog.this.mMonthView.getCurrentItem() + month_start_num))) {
                    DoubleDateSelectDialog.this.mDayView.setAdapter(new NumericWheelAdapter(1, 31));
                    mEndDay = 31;
                } else if (DoubleDateSelectDialog.this.mListLittle.contains(String.valueOf(DoubleDateSelectDialog.this.mMonthView.getCurrentItem() + month_start_num))) {
                    DoubleDateSelectDialog.this.mDayView.setAdapter(new NumericWheelAdapter(1, 30));
                    mEndDay = 30;
                } else if ((year_num % 4 != 0 || year_num % 100 == 0) && year_num % 400 != 0) {
                    DoubleDateSelectDialog.this.mDayView.setAdapter(new NumericWheelAdapter(1, 28));
                    mEndDay = 28;
                } else {
                    DoubleDateSelectDialog.this.mDayView.setAdapter(new NumericWheelAdapter(1, 29));
                    mEndDay = 29;
                }
                Log.d("darren", "year_num:" + year_num);
                Log.d("darren", "START_YEAR:" + DoubleDateSelectDialog.START_YEAR);
                int temp = DoubleDateSelectDialog.this.mMonthView.getCurrentItem() + 1;
                Log.d("darren", "mMonthView.getCurrentItem() + 1:" + temp);
                Log.d("darren", "START_MONTH:" + DoubleDateSelectDialog.START_MONTH);
                if (year_num != DoubleDateSelectDialog.START_YEAR || DoubleDateSelectDialog.this.mMonthView.getCurrentItem() + month_start_num != DoubleDateSelectDialog.START_MONTH) {
                    if (year_num == DoubleDateSelectDialog.END_YEAR && DoubleDateSelectDialog.this.mMonthView.getCurrentItem() + month_start_num == DoubleDateSelectDialog.END_MONTH) {
                        DoubleDateSelectDialog.this.mDayView.setAdapter(new NumericWheelAdapter(1, DoubleDateSelectDialog.END_DAY));
                    }
                } else {
                    DoubleDateSelectDialog.this.mDayView.setAdapter(new NumericWheelAdapter(DoubleDateSelectDialog.START_DAY, mEndDay));
                }
                DoubleDateSelectDialog.this.onScroll();
                DoubleDateSelectDialog.this.mMonthView.setCurrentItem(DoubleDateSelectDialog.this.mMonthView.getCurrentItem());
                DoubleDateSelectDialog.this.mDayView.setCurrentItem(DoubleDateSelectDialog.this.mDayView.getCurrentItem());
            }
        };
        this.monthWheelListener = new OnWheelChangedListener() { // from class: com.fantasy.doubledatepicker.DoubleDateSelectDialog.2
            @Override // com.fantasy.doubledatepicker.OnWheelChangedListener
            public void onChanged(WheelView wheel, int oldValue, int newValue) {
                int mEndDay;
                int addMonth = 1;
                if (DoubleDateSelectDialog.this.mYearView.getCurrentItem() == 0) {
                    addMonth = DoubleDateSelectDialog.START_MONTH;
                }
                int month_num = newValue + addMonth;
                if (DoubleDateSelectDialog.this.mListBig.contains(String.valueOf(month_num))) {
                    DoubleDateSelectDialog.this.mDayView.setAdapter(new NumericWheelAdapter(1, 31));
                    mEndDay = 31;
                } else if (DoubleDateSelectDialog.this.mListLittle.contains(String.valueOf(month_num))) {
                    DoubleDateSelectDialog.this.mDayView.setAdapter(new NumericWheelAdapter(1, 30));
                    mEndDay = 30;
                } else if (((DoubleDateSelectDialog.this.mYearView.getCurrentItem() + DoubleDateSelectDialog.START_YEAR) % 4 != 0 || (DoubleDateSelectDialog.this.mYearView.getCurrentItem() + DoubleDateSelectDialog.START_YEAR) % 100 == 0) && (DoubleDateSelectDialog.this.mYearView.getCurrentItem() + DoubleDateSelectDialog.START_YEAR) % 400 != 0) {
                    DoubleDateSelectDialog.this.mDayView.setAdapter(new NumericWheelAdapter(1, 28));
                    mEndDay = 28;
                } else {
                    DoubleDateSelectDialog.this.mDayView.setAdapter(new NumericWheelAdapter(1, 29));
                    mEndDay = 29;
                }
                if (month_num != DoubleDateSelectDialog.START_MONTH || DoubleDateSelectDialog.this.mYearView.getCurrentItem() + DoubleDateSelectDialog.START_YEAR != DoubleDateSelectDialog.START_YEAR) {
                    if (month_num == DoubleDateSelectDialog.END_MONTH && DoubleDateSelectDialog.this.mYearView.getCurrentItem() + DoubleDateSelectDialog.START_YEAR == DoubleDateSelectDialog.END_YEAR) {
                        DoubleDateSelectDialog.this.mDayView.setAdapter(new NumericWheelAdapter(1, DoubleDateSelectDialog.END_DAY));
                    }
                } else {
                    DoubleDateSelectDialog.this.mDayView.setAdapter(new NumericWheelAdapter(DoubleDateSelectDialog.START_DAY, mEndDay));
                }
                DoubleDateSelectDialog.this.onScroll();
                DoubleDateSelectDialog.this.mDayView.setCurrentItem(DoubleDateSelectDialog.this.mDayView.getCurrentItem());
            }
        };
        this.dayWheelListener = new OnWheelChangedListener() { // from class: com.fantasy.doubledatepicker.DoubleDateSelectDialog.3
            @Override // com.fantasy.doubledatepicker.OnWheelChangedListener
            public void onChanged(WheelView wheel, int oldValue, int newValue) {
                DoubleDateSelectDialog.this.mDayView.setCurrentItem(newValue);
                DoubleDateSelectDialog.this.onScroll();
            }
        };
        this.mContext = context;
        this.allowedSmallestTime = allowedSmallestDate;
        this.allowedBiggestTime = allowedBiggestDate;
        basicInit();
        initDialogView();
        init(defaultChooseDate, false);
        String monthS = String.format("%02d", Integer.valueOf(this.curMonth));
        String dayS = String.format("%02d", Integer.valueOf(this.curDay));
        String yearS = String.format("%02d", Integer.valueOf(this.curYear));
        this.mSelectStartTime = yearS + HelpFormatter.DEFAULT_OPT_PREFIX + monthS + HelpFormatter.DEFAULT_OPT_PREFIX + dayS;
        this.mBeginTimeTv.setText(makeFormatContent(this.mContext.getString(R.string.begin_at), yearS + "." + monthS + "." + dayS));
        this.mSelectEndTime = yearS + HelpFormatter.DEFAULT_OPT_PREFIX + monthS + HelpFormatter.DEFAULT_OPT_PREFIX + dayS;
        this.mEndTimeTv.setText(makeFormatContent(this.mContext.getString(R.string.end_at), yearS + "." + monthS + "." + dayS));
    }

    private void basicInit() {
        setContentView(R.layout.popwindow_bottom_layout);
        setCanceledOnTouchOutside(true);
        Window mDialogWindow = getWindow();
        mDialogWindow.setGravity(17);
        WindowManager.LayoutParams lp = mDialogWindow.getAttributes();
        lp.y = 0;
        lp.width = -1;
        mDialogWindow.setAttributes(lp);
    }

    private void initDialogView() {
        this.mTimeContainerLl = (LinearLayout) findViewById(R.id.ll_tclTimeToTime);
        this.mBeginTimeTv = (TextView) findViewById(R.id.tv_tclBeginTime);
        this.mEndTimeTv = (TextView) findViewById(R.id.tv_tclEndTime);
        findViewById(R.id.tv_tclCancel).setOnClickListener(this);
        findViewById(R.id.tv_tclOk).setOnClickListener(this);
        this.mBeginTimeTv.setOnClickListener(this);
        this.mEndTimeTv.setOnClickListener(this);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View v) throws Resources.NotFoundException {
        int i = v.getId();
        if (i == R.id.tv_tclBeginTime) {
            this.mTimeType = TIME_TYPE.TYPE_START;
            init(this.mSelectStartTime, false);
            this.mTimeContainerLl.setBackgroundResource(R.mipmap.begin_time_bg);
            return;
        }
        if (i == R.id.tv_tclEndTime) {
            this.mTimeType = TIME_TYPE.TYPE_END;
            init(this.mSelectEndTime, false);
            this.mTimeContainerLl.setBackgroundResource(R.mipmap.end_time_bg);
            return;
        }
        if (i == R.id.tv_tclCancel) {
            dismiss();
            return;
        }
        if (i == R.id.tv_tclOk) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.CHINA);
            try {
                if (sdf.parse(this.mSelectStartTime).getTime() > sdf.parse(this.mSelectEndTime).getTime()) {
                    Toast.makeText(this.mContext, R.string.time_start_larger_end_not_allowed, 0).show();
                    return;
                }
                OnDateSelectFinished onDateSelectFinished = this.onDateSelectFinished;
                if (onDateSelectFinished != null) {
                    onDateSelectFinished.onSelectFinished(this.mSelectStartTime, this.mSelectEndTime);
                }
                dismiss();
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }
    }

    private void init(String date, boolean isShowHour) throws Resources.NotFoundException {
        Calendar calendar = Calendar.getInstance();
        this.curYear = calendar.get(1);
        this.curMonth = calendar.get(2) + 1;
        this.curDay = calendar.get(5);
        this.hour = calendar.get(11);
        this.minute = calendar.get(12);
        calendar.clear();
        if (!TextUtils.isEmpty(date)) {
            String[] ymd = date.split(HelpFormatter.DEFAULT_OPT_PREFIX);
            if (ymd.length > 2) {
                this.curYear = Integer.parseInt(ymd[0]);
                this.curMonth = Integer.parseInt(ymd[1]);
                String[] dhm = ymd[2].split(" ");
                this.curDay = Integer.parseInt(dhm[0]);
                if (dhm.length > 1) {
                    String[] hm = dhm[1].split(":");
                    if (hm.length > 1) {
                        this.hour = Integer.parseInt(hm[0]);
                        this.minute = Integer.parseInt(hm[1]);
                    }
                }
            }
        } else {
            String currentDateStr = this.curYear + HelpFormatter.DEFAULT_OPT_PREFIX + this.curMonth + HelpFormatter.DEFAULT_OPT_PREFIX + this.curDay;
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("MMM d, yyyy", Locale.ENGLISH);
                Date bt = sdf.parse(this.allowedSmallestTime);
                Date et = sdf.parse(this.allowedBiggestTime);
                Date currentDate = sdf.parse(currentDateStr);
                if (currentDate.before(bt) || currentDate.after(et)) {
                    String[] ymd2 = this.allowedSmallestTime.split(HelpFormatter.DEFAULT_OPT_PREFIX);
                    if (ymd2.length > 2) {
                        this.curYear = Integer.parseInt(ymd2[0]);
                        this.curMonth = Integer.parseInt(ymd2[1]);
                        String[] dhm2 = ymd2[2].split(" ");
                        this.curDay = Integer.parseInt(dhm2[0]);
                        if (dhm2.length > 1) {
                            String[] hm2 = dhm2[1].split(":");
                            if (hm2.length > 1) {
                                this.hour = Integer.parseInt(hm2[0]);
                                this.minute = Integer.parseInt(hm2[1]);
                            }
                        }
                    }
                }
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }
        this.mYearView = (WheelView) findViewById(R.id.year);
        this.mMonthView = (WheelView) findViewById(R.id.month);
        this.mDayView = (WheelView) findViewById(R.id.day);
        this.mHourView = (WheelView) findViewById(R.id.hour);
        this.mMinuteView = (WheelView) findViewById(R.id.minute);
        if (!isShowHour) {
            this.mHourView.setVisibility(8);
            this.mMinuteView.setVisibility(8);
        }
        if (!this.isShowMinute) {
            this.mMinuteView.setVisibility(8);
        }
        findViewById(R.id.tv_yearUnit).setVisibility(this.mYearView.getVisibility());
        findViewById(R.id.tv_monthUnit).setVisibility(this.mMonthView.getVisibility());
        findViewById(R.id.tv_dayUnit).setVisibility(this.mDayView.getVisibility());
        findViewById(R.id.v_dayAndMinute).setVisibility(isShowHour ? 0 : 8);
        findViewById(R.id.tv_hourUnit).setVisibility(this.mHourView.getVisibility());
        findViewById(R.id.tv_minuteUnit).setVisibility(this.mMinuteView.getVisibility());
        initDatePicker();
        this.mYearView.removeChangingListener(this.yearWheelListener);
        this.mMonthView.removeChangingListener(this.monthWheelListener);
        this.mDayView.removeChangingListener(this.dayWheelListener);
        this.mYearView.addChangingListener(this.yearWheelListener);
        this.mMonthView.addChangingListener(this.monthWheelListener);
        this.mDayView.addChangingListener(this.dayWheelListener);
    }

    private void initDatePicker() throws Resources.NotFoundException {
        int i;
        int i2;
        int mEndDay;
        int i3;
        Calendar calendar = Calendar.getInstance();
        this.year = calendar.get(1);
        this.month = calendar.get(2);
        this.day = calendar.get(5);
        Log.d("darren", "year:" + this.year);
        Log.d("darren", "month:" + this.month);
        Log.d("darren", "day:" + this.day);
        String[] ymdStart = this.allowedSmallestTime.split(HelpFormatter.DEFAULT_OPT_PREFIX);
        if (TextUtils.isEmpty(this.allowedBiggestTime)) {
            this.allowedBiggestTime = TimeUtil.getCurData();
        }
        String[] ymdEnd = this.allowedBiggestTime.split(HelpFormatter.DEFAULT_OPT_PREFIX);
        if (ymdStart.length > 2) {
            START_YEAR = Integer.parseInt(ymdStart[0]);
            START_MONTH = Integer.parseInt(ymdStart[1]);
            START_DAY = Integer.parseInt(ymdStart[2]);
        }
        if (ymdEnd.length > 2) {
            END_YEAR = Integer.parseInt(ymdEnd[0]);
            END_MONTH = Integer.parseInt(ymdEnd[1]);
            END_DAY = Integer.parseInt(ymdEnd[2]);
        }
        String[] monthsBig = {ConfigUtil.WX_FACE_YONG, "3", "5", "7", "8", "10", XMCommandUtil.delive_success_new};
        String[] monthsLittle = {"4", "6", "9", "11"};
        this.mListBig = Arrays.asList(monthsBig);
        this.mListLittle = Arrays.asList(monthsLittle);
        this.mYearView.setAdapter(new NumericWheelAdapter(START_YEAR, END_YEAR));
        this.mYearView.setLabel("");
        if (this.isOnlyThisYear || (i = this.curYear) == 0) {
            i = END_YEAR;
        }
        int yearPos = i - START_YEAR;
        this.mYearView.setCurrentItem(yearPos);
        this.mYearView.setCyclic(false);
        if (this.isOnlyThisMonth) {
            int startMonth = this.curMonth + 1;
        }
        int i4 = START_YEAR;
        int i5 = this.curYear;
        int minMonth = i4 == i5 ? START_MONTH : 1;
        this.mMonthView.setAdapter(new NumericWheelAdapter(minMonth, END_YEAR == i5 ? END_MONTH : 12));
        this.mMonthView.setLabel("");
        WheelView wheelView = this.mMonthView;
        if (this.isOnlyThisMonth) {
            i2 = 0;
        } else {
            int i6 = this.curMonth;
            if (i6 == 0) {
                i6 = this.month;
            }
            i2 = i6 - minMonth;
        }
        wheelView.setCurrentItem(i2);
        this.mMonthView.setCyclic(false);
        if (!this.mListBig.contains(String.valueOf(this.curMonth))) {
            if (this.mListLittle.contains(String.valueOf(this.curMonth))) {
                this.mDayView.setAdapter(new NumericWheelAdapter(1, 30));
                mEndDay = 30;
            } else if (((this.mYearView.getCurrentItem() + START_YEAR) % 4 != 0 || (this.mYearView.getCurrentItem() + START_YEAR) % 100 == 0) && (this.mYearView.getCurrentItem() + START_YEAR) % 400 != 0) {
                this.mDayView.setAdapter(new NumericWheelAdapter(1, 28));
                mEndDay = 28;
            } else {
                this.mDayView.setAdapter(new NumericWheelAdapter(1, 29));
                mEndDay = 29;
            }
        } else {
            this.mDayView.setAdapter(new NumericWheelAdapter(1, 31));
            mEndDay = 31;
        }
        int minDay = 1;
        int i7 = this.curMonth;
        int i8 = END_MONTH;
        if (i7 == i8 && (i3 = this.curYear) == END_YEAR && i7 == START_MONTH && i3 == START_YEAR) {
            this.mDayView.setAdapter(new NumericWheelAdapter(START_DAY, END_DAY));
            minDay = START_DAY;
        } else if (i7 == i8 && this.curYear == END_YEAR) {
            this.mDayView.setAdapter(new NumericWheelAdapter(1, END_DAY));
        } else if (i7 == START_MONTH && this.curYear == START_YEAR) {
            this.mDayView.setAdapter(new NumericWheelAdapter(START_DAY, mEndDay));
            minDay = START_DAY;
        } else {
            this.mDayView.setAdapter(new NumericWheelAdapter(1, mEndDay));
        }
        this.mDayView.setLabel("");
        WheelView wheelView2 = this.mDayView;
        int i9 = this.curDay;
        if (i9 == 0) {
            i9 = this.day;
        }
        wheelView2.setCurrentItem(i9 - minDay);
        this.mDayView.setCyclic(true);
        this.mHourView.setAdapter(new NumericWheelAdapter(0, 23));
        this.mHourView.setLabel("");
        this.mHourView.setCurrentItem(this.hour);
        this.mHourView.setCyclic(true);
        this.mMinuteView.setAdapter(new NumericWheelAdapter(0, 59));
        this.mMinuteView.setLabel("");
        this.mMinuteView.setCurrentItem(this.minute);
        this.mMinuteView.setCyclic(true);
        int textSize = this.mContext.getResources().getDimensionPixelSize(R.dimen.ymd_text_size);
        this.mDayView.TEXT_SIZE = textSize;
        this.mMonthView.TEXT_SIZE = textSize;
        this.mYearView.TEXT_SIZE = textSize;
        this.mHourView.TEXT_SIZE = textSize;
        this.mMinuteView.TEXT_SIZE = textSize;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onScroll() {
        int year = this.isOnlyThisYear ? Integer.parseInt(this.mYearView.getAdapter().getItem(0)) : this.mYearView.getCurrentItem() + START_YEAR;
        int addMonth = 1;
        if (this.mYearView.getCurrentItem() == 0) {
            addMonth = START_MONTH;
        }
        int month = this.isOnlyThisMonth ? Integer.parseInt(this.mMonthView.getAdapter().getItem(0)) : this.mMonthView.getCurrentItem() + addMonth;
        int addDay = 1;
        if (this.mYearView.getCurrentItem() == 0 && this.mMonthView.getCurrentItem() == 0) {
            addDay = START_DAY;
        }
        int day = this.mDayView.getCurrentItem() + addDay;
        String monthS = String.format("%02d", Integer.valueOf(month));
        String dayS = String.format("%02d", Integer.valueOf(day));
        String yearS = String.format("%02d", Integer.valueOf(year));
        if (this.mTimeType == TIME_TYPE.TYPE_START) {
            this.mSelectStartTime = yearS + HelpFormatter.DEFAULT_OPT_PREFIX + monthS + HelpFormatter.DEFAULT_OPT_PREFIX + dayS;
            this.mBeginTimeTv.setText(makeFormatContent(this.mContext.getString(R.string.begin_at), yearS + "." + monthS + "." + dayS));
            return;
        }
        this.mSelectEndTime = yearS + HelpFormatter.DEFAULT_OPT_PREFIX + monthS + HelpFormatter.DEFAULT_OPT_PREFIX + dayS;
        this.mEndTimeTv.setText(makeFormatContent(this.mContext.getString(R.string.end_at), yearS + "." + monthS + "." + dayS));
    }

    private SpannableString makeFormatContent(String priFix, String content) {
        SpannableString spannableString = new SpannableString(priFix + content);
        spannableString.setSpan(new ForegroundColorSpan(this.mContext.getResources().getColor(R.color.black33)), priFix.length(), spannableString.length(), 34);
        spannableString.setSpan(new RelativeSizeSpan(1.33f), priFix.length(), spannableString.length(), 34);
        return spannableString;
    }

    public void setOnDateSelectFinished(OnDateSelectFinished onDateSelectFinished) {
        this.onDateSelectFinished = onDateSelectFinished;
    }
}
