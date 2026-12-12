package com.outfit7.talkingtom.hebrew;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.speech.tts.TextToSpeech;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.animation.AlphaAnimation;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Locale;
import java.util.Random;

/**
 * Built-in Israeli "Ars" (ערס) persona mode v2 and modern Android UX enhancements
 * for Talking Tom Cat Hebrew Edition.
 */
public final class ArsModeHelper {

    private static final int MODE_HEAVY = 0;
    private static final int MODE_FAST = 1;
    private static final int MODE_OFF = 2;

    private static final String[] ARS_LINES = new String[] {
        "סתום ת'פה יא טמבל, מי ביקש ממך לדבר בכלל?",
        "לך תזדיין מפה יא חתיכת אפס, אל תחפור לי בראש",
        "יא בן זונה, איזה קול של צפצפה מקולקלת יש לך",
        "תעוף לי מהמסך יא מניאק לפני שאני שורט לך ת'פרצוף",
        "מה אתה מזיין ת'שכל יא קוקסינל? תתקדם מפה",
        "כוס אמא של הטלפון הזה אם אני צריך לשמוע אותך עוד שנייה",
        "יא פח אשפה, אפילו הכלב של השכן מדבר יותר חכם ממך",
        "סתום כבר יא דפוק, עשית לי כאב ראש מהדיבור המפגר שלך",
        "יא שרמוטה של מיקרופון, מי הרשה לך לפתוח ת'פה?",
        "לך חפש מי ינענע אותך יא לוזר, עזוב אותי בשקט",
        "איזה פרצוף תחת יש לך, ועוד יש לך אומץ לדבר אליי?",
        "יא חמור גרם, דבר עוד מילה אחת ואני מפוצץ לך ת'רמקול",
        "תגיד לי יא מפגר, נפלת על הראש כשהיית קטן?",
        "וואלק אתה חתיכת קקה מהלך, תוריד הילוך לפני שאני מתהפך עליך",
        "יא בן של אלף זונות, תפסיק להציק לי יא חסר חיים",
        "מי שם עליך בכלל יא סמרטוט? לך תלקק בלטה",
        "איזה זבל של בן אדם, בא לי להקיא מהקול שלך",
        "יא הומו מת, תעשה טובה ותכבה ת'טלפון",
        "שמע יא מטומטם, המוח שלך יותר חלק מהמסך שלי",
        "כוס אמק ערס, עוד משפט כזה ואני שובר לך ת'אייקונים",
        "יא נעל בית, סתום ת'ג'ורה שלך ותביא לי חלב",
        "אחי יא זין, אתה מדבר יותר מדי ועושה אפס רושם",
        "לך תישן על האף יא אידיוט, אל תיגע בי בכלל",
        "יא כלב רחוב, מי שאל לדעתך המסריחה?",
        "בואנה יא פאג, איזה שטויות יוצאות לך מהפה יא חתיכת זבל",
        "תן גז מפה יא חנטריש, אין לי עצבים לחפירות שלך",
        "יא מכוער, תראה איך אתה נראה לפני שאתה פותח עליי פה",
        "שמע יא כלום ושום דבר, אתה בושה לאנושות",
        "לך תאכל חרא יא מסריח, לא חוזר אחריך בחיים",
        "יא קקה, מה אתה חושב שאני עובד אצלך? סתום ת'פה!"
    };

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final Random RANDOM = new Random();

    private static TextToSpeech sTts;
    private static boolean sTtsReady = false;
    private static int sMode = MODE_HEAVY;
    private static int sLastIndex = -1;
    private static long sLastTriggerMs = 0L;

    private static TextView sToggleBtn;
    private static TextView sRoastBtn;
    private static TextView sSpeechBubble;
    private static Runnable sHideBubbleRunnable;

    private ArsModeHelper() {
    }

    public static void attach(final Activity activity) {
        if (activity == null) {
            return;
        }
        applyModernDisplayTweaks(activity);
        initTts(activity);

        MAIN_HANDLER.postDelayed(new Runnable() {
            @Override
            public void run() {
                injectOverlayUi(activity);
            }
        }, 500L);
    }

    private static void applyModernDisplayTweaks(Activity activity) {
        try {
            activity.getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            if (Build.VERSION.SDK_INT >= 19) {
                View decor = activity.getWindow().getDecorView();
                int flags = View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
                decor.setSystemUiVisibility(flags);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void initTts(Activity activity) {
        try {
            if (sTts != null) {
                return;
            }
            sTts = new TextToSpeech(activity.getApplicationContext(), new TextToSpeech.OnInitListener() {
                @Override
                public void onInit(int status) {
                    if (status == TextToSpeech.SUCCESS && sTts != null) {
                        Locale he = new Locale("he", "IL");
                        int res = sTts.setLanguage(he);
                        if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                            res = sTts.setLanguage(new Locale("iw", "IL"));
                        }
                        applyVoiceProfile();
                        sTtsReady = (res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED);
                    }
                }
            });
        } catch (Throwable ignored) {
        }
    }

    private static void applyVoiceProfile() {
        if (sTts == null) {
            return;
        }
        try {
            if (sMode == MODE_FAST) {
                sTts.setPitch(0.90f);
                sTts.setSpeechRate(1.22f);
            } else {
                sTts.setPitch(0.78f);
                sTts.setSpeechRate(1.04f);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void injectOverlayUi(final Activity activity) {
        try {
            ViewGroup content = (ViewGroup) activity.findViewById(android.R.id.content);
            if (content == null || sToggleBtn != null) {
                return;
            }

            FrameLayout overlay = new FrameLayout(activity);
            overlay.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

            LinearLayout topBar = new LinearLayout(activity);
            topBar.setOrientation(LinearLayout.HORIZONTAL);
            topBar.setGravity(Gravity.CENTER_VERTICAL);
            int pad = dp(activity, 8);
            topBar.setPadding(pad, dp(activity, 34), pad, pad);

            sToggleBtn = createPillButton(activity, "😎 ערס: כבד", Color.parseColor("#CC141414"), Color.parseColor("#FFD700"));
            sToggleBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    sMode = (sMode + 1) % 3;
                    applyVoiceProfile();
                    updateToggleUi();
                    if (sMode == MODE_HEAVY) {
                        showBubbleAndSpeak("מצב ערס כבד פעיל, דבר אליי יפה אחי");
                    } else if (sMode == MODE_FAST) {
                        showBubbleAndSpeak("מצב ערס עצבני! יאללה שחרר משפט");
                    } else {
                        hideBubble();
                    }
                }
            });

            sRoastBtn = createPillButton(activity, "🔥 זרוק יציאה", Color.parseColor("#CC8B0000"), Color.WHITE);
            LinearLayout.LayoutParams roastLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            roastLp.setMargins(dp(activity, 8), 0, dp(activity, 8), 0);
            sRoastBtn.setLayoutParams(roastLp);
            sRoastBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    triggerArsResponse(true);
                }
            });

            topBar.addView(sToggleBtn);
            topBar.addView(sRoastBtn);

            FrameLayout.LayoutParams barLp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.TOP | Gravity.CENTER_HORIZONTAL
            );
            overlay.addView(topBar, barLp);

            sSpeechBubble = new TextView(activity);
            sSpeechBubble.setTextColor(Color.parseColor("#111111"));
            sSpeechBubble.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            sSpeechBubble.setTypeface(Typeface.DEFAULT_BOLD);
            sSpeechBubble.setGravity(Gravity.CENTER);
            int bPadH = dp(activity, 16);
            int bPadV = dp(activity, 10);
            sSpeechBubble.setPadding(bPadH, bPadV, bPadH, bPadV);

            GradientDrawable bubbleBg = new GradientDrawable();
            bubbleBg.setColor(Color.parseColor("#F7FFFFFF"));
            bubbleBg.setCornerRadius(dp(activity, 18));
            bubbleBg.setStroke(dp(activity, 2), Color.parseColor("#FFD700"));
            sSpeechBubble.setBackground(bubbleBg);
            sSpeechBubble.setVisibility(View.GONE);
            sSpeechBubble.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    hideBubble();
                }
            });

            FrameLayout.LayoutParams bubbleLp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.TOP | Gravity.CENTER_HORIZONTAL
            );
            bubbleLp.topMargin = dp(activity, 82);
            bubbleLp.leftMargin = dp(activity, 20);
            bubbleLp.rightMargin = dp(activity, 20);
            overlay.addView(sSpeechBubble, bubbleLp);

            content.addView(overlay, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
            ));
        } catch (Throwable ignored) {
        }
    }

    private static TextView createPillButton(Activity activity, String text, int bgColor, int textColor) {
        TextView tv = new TextView(activity);
        tv.setText(text);
        tv.setTextColor(textColor);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setPadding(dp(activity, 12), dp(activity, 6), dp(activity, 12), dp(activity, 6));

        GradientDrawable gd = new GradientDrawable();
        gd.setColor(bgColor);
        gd.setCornerRadius(dp(activity, 20));
        gd.setStroke(dp(activity, 1), Color.parseColor("#88FFD700"));
        tv.setBackground(gd);
        return tv;
    }

    private static void updateToggleUi() {
        if (sToggleBtn == null) {
            return;
        }
        if (sMode == MODE_HEAVY) {
            sToggleBtn.setText("😎 ערס: כבד");
            sToggleBtn.setTextColor(Color.parseColor("#FFD700"));
        } else if (sMode == MODE_FAST) {
            sToggleBtn.setText("⚡ ערס: מהיר");
            sToggleBtn.setTextColor(Color.parseColor("#FF8C00"));
        } else {
            sToggleBtn.setText("😇 ערס: כבוי");
            sToggleBtn.setTextColor(Color.LTGRAY);
        }
    }

    public static boolean isArsActive() {
        return sMode != MODE_OFF;
    }

    public static void onTomFinishedRepeating() {
        if (sMode == MODE_OFF) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now - sLastTriggerMs < 2400L) {
            return;
        }
        sLastTriggerMs = now;
        MAIN_HANDLER.postDelayed(new Runnable() {
            @Override
            public void run() {
                triggerArsResponse(false);
            }
        }, 300L);
    }

    private static void triggerArsResponse(boolean force) {
        if (!force && sMode == MODE_OFF) {
            return;
        }
        int idx;
        do {
            idx = RANDOM.nextInt(ARS_LINES.length);
        } while (idx == sLastIndex && ARS_LINES.length > 1);
        sLastIndex = idx;
        showBubbleAndSpeak(ARS_LINES[idx]);
    }

    private static void showBubbleAndSpeak(final String line) {
        MAIN_HANDLER.post(new Runnable() {
            @Override
            public void run() {
                if (sSpeechBubble != null) {
                    sSpeechBubble.setText("💬 " + line);
                    sSpeechBubble.setVisibility(View.VISIBLE);
                    AlphaAnimation anim = new AlphaAnimation(0.0f, 1.0f);
                    anim.setDuration(200L);
                    sSpeechBubble.startAnimation(anim);

                    if (sHideBubbleRunnable != null) {
                        MAIN_HANDLER.removeCallbacks(sHideBubbleRunnable);
                    }
                    sHideBubbleRunnable = new Runnable() {
                        @Override
                        public void run() {
                            hideBubble();
                        }
                    };
                    MAIN_HANDLER.postDelayed(sHideBubbleRunnable, 5000L);
                }

                try {
                    if (sTts != null && sTtsReady) {
                        applyVoiceProfile();
                        if (Build.VERSION.SDK_INT >= 21) {
                            sTts.speak(line, TextToSpeech.QUEUE_FLUSH, null, "ars_line");
                        } else {
                            sTts.speak(line, TextToSpeech.QUEUE_FLUSH, null);
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
        });
    }

    private static void hideBubble() {
        if (sSpeechBubble != null) {
            sSpeechBubble.setVisibility(View.GONE);
        }
    }

    private static int dp(Activity activity, int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                value,
                activity.getResources().getDisplayMetrics()
        ));
    }
}
