package com.moonlight.freeform.utils

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.LauncherApps
import android.graphics.drawable.Drawable
import android.os.Process
import android.os.UserHandle
import android.os.UserManager

/**
 * App icons the way the home screen shows them.
 *
 * Launchers draw the icon of the launcher *activity*, which can differ from the <application> icon
 * (for example alternate icons switched through activity-alias).
 */
object IconUtils {

    fun homeScreenIcon(context: Context, appInfo: ApplicationInfo, userHandle: UserHandle): Drawable {
        val onlyEntry = runCatching {
            val launcherApps = context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as LauncherApps
            // With several home-screen entries there is no single "right" one, so keep the application icon then.
            launcherApps.getActivityList(appInfo.packageName, userHandle).singleOrNull()
        }.getOrNull()
        // getBadgedIcon also adds the system's badge for work and cloned apps.
        return onlyEntry?.getBadgedIcon(0) ?: appInfo.loadIcon(context.packageManager)
    }

    fun userHandle(context: Context, userId: Int): UserHandle {
        val userManager = context.getSystemService(Context.USER_SERVICE) as UserManager
        return userManager.userProfiles.firstOrNull {
            com.moonlight.freeform.systemapi.UserHandle.getUserId(it) == userId
        } ?: Process.myUserHandle()
    }
}
