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
        "אחי, מה אתה מדבר אליי בטון הזה? תוריד הילוך כפרה",
        "וואלק אתה חופר לי בראש יא גבר, תן לי לנשום רגע",
        "נשמה שלי, מי הרשה לך לפתוח פה ככה ליד טום?",
        "יא אח, איזה קול של מיקרוגל מקולקל הבאת פה",
        "שמע אחי, עוד מילה אחת ואני שורט לך את המסך",
        "כפרה עליך, דבר חלש, יש פה שכונה מכובדת",
        "בחייאת דינק, מאיפה הבאת את המשפט הזה? מעלי אקספרס?",
        "יא מלך, אהבתי ת'ביטחון, אבל תירגע קצת עם הדאווין",
        "תגיד לי, אתה מדבר ככה גם בבית או רק לחתולים?",
        "וואלה יופי, עוד פילוסוף הגיע לשכונה שלנו",
        "אח יקר, תעשה טובה, תמזוג איזה כוס חלב ותתקדם",
        "שמע, אם היה לי שקל על כל שטות שאמרת, הייתי קונה טימקס",
        "חיים שלי, אתה רציני או שאתה עושה עליי פוזות?",
        "יא גיבור, בוא נראה אותך מדבר ככה בלי המסך",
        "אחי היקר, תן גז, יש לי עוד חתולות לרוץ אחריהן",
        "מה זה הדיבור הזה? תכבד קצת את הפרווה",
        "כפרה, הקול שלך נשמע כאילו בלעת צפצפה של אוטו",
        "לא הבנתי מילה יא אח, אבל אהבתי את האנרגיה",
        "שמע, אתה מהסוג שמדבר הרבה ולא מזמין שווארמה",
        "יא נסיך, תנשום עמוק, הכל בסדר, טום איתך",
        "בחייאת, תפסיק להציק לי לפני שאני מוציא מצילתיים",
        "אחי, אתה מדבר כאילו סגרת עסקה בבורסה, תירגע",
        "וואלה אחי, אפילו לארי הציפור מדבר יותר לעניין ממך",
        "תגיד, יש לך אישור מהעירייה לחפור ככה?",
        "יא תותח, סוף סוף מישהו שמדבר בשפה שלי",
        "שמע, אני יושב פה על הספה כמו מלך, אל תהרוס לי ת'ווייב",
        "איזה דיבור של מישהו שלא שם חריף בפיתה, בחייאת",
        "אחי, אתה מדבר אליי או שאתה מקליט פודקאסט?",
        "וואלק אם היית גר בשכונה שלי, היית מקבל כבוד של ראש עיר",
        "תביא רגע כיף, אבל אל תיגע לי בזנב יא מניאק",
        "כפרה, תן איזה משפט חזק יותר, זה היה חלש מדי",
        "מי לימד אותך לדבר ככה? בטח חתול רחוב בלי תעודות",
        "יא זלמה, שמעתי שטויות בחיים, אבל זה שבר שיא",
        "אח שלי גיבור, תן לי דקה לעכל מה שאמרת הרגע",
        "שמע, יש לך קול של בוקר לפני הקפה השחור",
        "עזוב שטויות, בוא נזמין לאפה ונשכח שדיברת ככה",
        "יא צדיק, תמשיך לדבר, אני כבר מחייג לרב",
        "אחי, אתה חם היום, תיזהר לא לשרוף לי את הפרווה",
        "וואלה קלעת בול, כמעט נתתי לך את הכתר שלי",
        "דבר איתי תכלס, בלי סיבובים, אני חתול עסוק",
        "נשמה, תלחץ על העוגה ותן לי לזרוק משהו על המסך",
        "יא אח יקר, אתה והטלפון שלך זה צמד שלא מהעולם הזה"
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
