package si.moneo.feature.review

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import com.google.android.play.core.review.ReviewManagerFactory
import si.moneo.R

/** Deljenje, ocena v Trgovini Play in povratne informacije po e-pošti. */
object AppStore {
    // Fiksen ID (ne packageName), da debug pripona ".debug" ne pokvari povezave
    private const val PLAY_ID = "si.moneo"
    private const val PLAY_URL = "https://play.google.com/store/apps/details?id=$PLAY_ID"
    private const val FEEDBACK_EMAIL = "moneo.finance@protonmail.com"

    /** Najmanj ročnih vnosov in dni od namestitve, preden enkrat samodejno prosimo za oceno. */
    const val REVIEW_MIN_ENTRIES = 20
    private const val REVIEW_MIN_INSTALL_DAYS = 7

    fun share(context: Context) {
        val send = Intent(Intent.ACTION_SEND)
            .setType("text/plain")
            .putExtra(Intent.EXTRA_TEXT, context.getString(R.string.share_message) + "\n" + PLAY_URL)
        context.startActivity(Intent.createChooser(send, context.getString(R.string.share_app)))
    }

    fun openListing(context: Context) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$PLAY_ID")))
        } catch (_: ActivityNotFoundException) {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(PLAY_URL)))
        }
    }

    /** Odpre e-poštni program z različico aplikacije in naprave; false, če ga ni. */
    fun sendFeedback(context: Context): Boolean {
        val version = runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull()
        val body = "\n\n---\nMoneo $version\nAndroid ${Build.VERSION.RELEASE} (${Build.MANUFACTURER} ${Build.MODEL})"
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:"))
            .putExtra(Intent.EXTRA_EMAIL, arrayOf(FEEDBACK_EMAIL))
            .putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.feedback_subject))
            .putExtra(Intent.EXTRA_TEXT, body)
        return try {
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
    }

    /** Aplikacija je nameščena dovolj dolgo, da je samodejna prošnja za oceno smiselna. */
    fun installedLongEnough(context: Context): Boolean {
        val installed = runCatching { context.packageManager.getPackageInfo(context.packageName, 0).firstInstallTime }.getOrDefault(0L)
        return System.currentTimeMillis() - installed >= REVIEW_MIN_INSTALL_DAYS * 24L * 60 * 60 * 1000
    }

    /**
     * Sistemsko okno za oceno (Play In-App Review). Google sam odloči, ali se pokaže (kvota,
     * namestitev mimo Trgovine), zato ga uporabljamo le za samodejno prošnjo, ne za gumb.
     */
    fun requestReview(activity: Activity) {
        val manager = ReviewManagerFactory.create(activity)
        manager.requestReviewFlow().addOnCompleteListener { task ->
            if (task.isSuccessful && !activity.isFinishing) manager.launchReviewFlow(activity, task.result)
        }
    }
}
