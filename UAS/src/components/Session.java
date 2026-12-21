package components;

/**
 * Pengganti AppState: menyimpan user yang sedang login (dari DB)
 * beserta state runtime selama aplikasi berjalan.
 */
public class Session {
    public static User currentUser = null;
    public static Lesson activeLesson = null;
    public static int lastScore = 0;
    public static int lastTotal = 0;
    public static int lastXpEarned = 0;
    public static int activeToolTab = 0; // 0 Grammar, 1 Mistake, 2 Word, 3 Listen

    private Session() {
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    public static void logout() {
        currentUser = null;
        activeLesson = null;
        lastScore = 0;
        lastTotal = 0;
        lastXpEarned = 0;
        activeToolTab = 0;
    }
}
