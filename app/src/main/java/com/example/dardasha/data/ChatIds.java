package com.example.dardasha.data;

/* يحسب اسم المحادثة. كلاس بدون كود أندرويد حتى نختبره بسهولة. */
public final class ChatIds {

    private ChatIds() { }

    // نرتب الرقمين أبجدياً، فيحصل الطرفان على نفس الاسم دائماً
    public static String of(String firstUid, String secondUid) {
        return firstUid.compareTo(secondUid) < 0
                ? firstUid + "_" + secondUid
                : secondUid + "_" + firstUid;
    }
}
