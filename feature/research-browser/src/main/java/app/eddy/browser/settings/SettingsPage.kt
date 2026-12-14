package app.eddy.browser.settings

import app.eddy.browser.util.str
import app.eddy.browser.R
import androidx.annotation.StringRes

/** Destinations inside Browser Settings; the root list is the empty back stack. */
enum class SettingsPage(@StringRes private val titleRes: Int) {
    GENERAL(R.string.general),
    APPEARANCE(R.string.browser_interface),
    PRIVACY(R.string.privacy),
    TABS(R.string.tabs_2),
    ADVANCED(R.string.advanced),
    START_PAGE(R.string.start_page),
    SITE_PERMISSIONS(R.string.site_permissions),
    FILTER_LISTS(R.string.filter_lists),
    PRIVACY_REPORT(R.string.privacy_report),
    CLEAR_BROWSING_DATA(R.string.clear_browsing_data),
    SEARCH_ENGINES(R.string.search_engines);

    val title: String get() = str(titleRes)
}
