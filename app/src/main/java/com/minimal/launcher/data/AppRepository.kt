package com.minimal.launcher.data

import android.app.AppOpsManager
import android.app.role.RoleManager
import android.app.usage.UsageStatsManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.LauncherApps
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Process
import android.os.UserHandle
import android.os.UserManager
import android.provider.Settings

/**
 * Queries installed launchable applications, handles launching, Work Profile isolation
 * & quiet-mode checks, app info, uninstalling, and default Home switching.
 */
class AppRepository(private val context: Context) {

    private val pm: PackageManager = context.packageManager

    fun loadInstalledApps(): List<InstalledApp> {
        val launcherIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentActivities(
                    launcherIntent,
                    PackageManager.ResolveInfoFlags.of(0L)
                )
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(launcherIntent, 0)
            }
        } catch (_: Exception) {
            emptyList()
        }

        val personalApps = resolveInfos
            .asSequence()
            .distinctBy { it.activityInfo.packageName }
            .map { info ->
                val appInfo = info.activityInfo.applicationInfo
                val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                val androidCategory = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    appInfo.category
                } else {
                    ApplicationInfo.CATEGORY_UNDEFINED
                }
                val label = info.loadLabel(pm)?.toString()?.trim().orEmpty()
                    .ifEmpty { info.activityInfo.packageName }
                val icon = try {
                    info.loadIcon(pm)
                } catch (_: Exception) {
                    null
                }
                InstalledApp(
                    packageName = info.activityInfo.packageName,
                    activityName = info.activityInfo.name,
                    label = label,
                    androidCategory = androidCategory,
                    isSystemApp = isSystem,
                    icon = icon,
                    isWorkProfile = false
                )
            }
            .toList()

        val workApps = loadWorkProfileApps()
        return (personalApps + workApps).sortedBy { it.label.lowercase() }
    }

    fun isWorkProfileQuiet(): Boolean {
        val userManager = context.getSystemService(Context.USER_SERVICE) as? UserManager ?: return false
        val myHandle = Process.myUserHandle()
        val profiles = try {
            userManager.userProfiles
        } catch (_: Exception) {
            return false
        }
        for (profile in profiles) {
            if (profile == myHandle) continue
            val quiet = try {
                userManager.isQuietModeEnabled(profile)
            } catch (_: Exception) {
                false
            }
            if (quiet) return true
        }
        return false
    }

    private fun loadWorkProfileApps(): List<InstalledApp> {
        val userManager = context.getSystemService(Context.USER_SERVICE) as? UserManager ?: return emptyList()
        val launcherApps = context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as? LauncherApps ?: return emptyList()
        val myHandle = Process.myUserHandle()
        val profiles = try {
            userManager.userProfiles
        } catch (_: Exception) {
            emptyList()
        }
        val result = mutableListOf<InstalledApp>()
        for (profile in profiles) {
            if (profile == myHandle) continue
            val isQuiet = try {
                userManager.isQuietModeEnabled(profile)
            } catch (_: Exception) {
                false
            }
            if (isQuiet) continue
            val isUnlocked = try {
                userManager.isUserUnlocked(profile)
            } catch (_: Exception) {
                true
            }
            if (!isUnlocked) continue
            val serial = try {
                userManager.getSerialNumberForUser(profile)
            } catch (_: Exception) {
                continue
            }
            val activities = try {
                launcherApps.getActivityList(null, profile)
            } catch (_: Exception) {
                emptyList()
            }
            for (activityInfo in activities) {
                val appInfo = activityInfo.applicationInfo
                val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                val androidCategory = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    appInfo.category
                } else {
                    ApplicationInfo.CATEGORY_UNDEFINED
                }
                val label = activityInfo.label?.toString()?.trim().orEmpty()
                    .ifEmpty { activityInfo.componentName.packageName }
                val icon = try {
                    activityInfo.getBadgedIcon(0)
                } catch (_: Exception) {
                    null
                }
                result.add(
                    InstalledApp(
                        packageName = "${activityInfo.componentName.packageName}#work_$serial",
                        activityName = activityInfo.componentName.className,
                        label = label,
                        androidCategory = androidCategory,
                        isSystemApp = isSystem,
                        icon = icon,
                        userHandleSerial = serial,
                        isWorkProfile = true
                    )
                )
            }
        }
        return result
    }

    fun launchApp(app: InstalledApp): Boolean {
        val rawPackage = app.packageName.substringBefore("#")
        if (app.isWorkProfile && app.userHandleSerial != null) {
            val userManager = context.getSystemService(Context.USER_SERVICE) as? UserManager
            val launcherApps = context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as? LauncherApps
            val targetHandle: UserHandle? = userManager?.getUserForSerialNumber(app.userHandleSerial)
            if (launcherApps != null && targetHandle != null) {
                val quiet = try {
                    userManager.isQuietModeEnabled(targetHandle)
                } catch (_: Exception) {
                    false
                }
                if (quiet) return false
                return try {
                    launcherApps.startMainActivity(
                        ComponentName(rawPackage, app.activityName),
                        targetHandle,
                        null,
                        null
                    )
                    true
                } catch (_: Exception) {
                    false
                }
            }
        }
        return try {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
                component = ComponentName(rawPackage, app.activityName)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            val fallback = pm.getLaunchIntentForPackage(rawPackage)
            if (fallback != null) {
                fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                try {
                    context.startActivity(fallback)
                    true
                } catch (_: Exception) {
                    false
                }
            } else {
                false
            }
        }
    }

    /**
     * Queries recently used personal packages if Usage Access is already granted to the launcher.
     * Never prompts for Usage Access and never returns Work Profile packages from cross-profile stats.
     */
    fun loadRecentUsagePackages(maxCount: Int = 8): List<String> {
        if (!hasUsageStatsPermission()) return emptyList()
        return try {
            val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
                ?: return emptyList()
            val end = System.currentTimeMillis()
            val start = end - 3L * 24L * 60L * 60L * 1000L
            val stats = usm.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, start, end)
                ?: return emptyList()
            stats.asSequence()
                .filter { it.lastTimeUsed > 0L && it.packageName != context.packageName }
                .sortedByDescending { it.lastTimeUsed }
                .map { it.packageName }
                .filter { LauncherInputValidator.isSafePackageIdentifier(it) }
                .distinct()
                .take(maxCount.coerceIn(1, 16))
                .toList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun hasUsageStatsPermission(): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager ?: return false
        val mode = try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                appOps.unsafeCheckOpNoThrow(
                    AppOpsManager.OPSTR_GET_USAGE_STATS,
                    Process.myUid(),
                    context.packageName
                )
            } else {
                @Suppress("DEPRECATION")
                appOps.checkOpNoThrow(
                    AppOpsManager.OPSTR_GET_USAGE_STATS,
                    Process.myUid(),
                    context.packageName
                )
            }
        } catch (_: Exception) {
            return false
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }

    fun openAppInfo(packageName: String) {
        val rawPackage = packageName.substringBefore("#")
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", rawPackage, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
        }
    }

    fun requestUninstall(packageName: String) {
        val intent = createUninstallIntent(packageName).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
        }
    }

    fun createUninstallIntent(packageName: String): Intent {
        val rawPackage = packageName.substringBefore("#")
        return Intent(Intent.ACTION_DELETE).apply {
            data = Uri.fromParts("package", rawPackage, null)
        }
    }

    fun isDefaultLauncher(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(RoleManager::class.java)
            if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_HOME)) {
                return try {
                    roleManager.isRoleHeld(RoleManager.ROLE_HOME)
                } catch (_: Exception) {
                    false
                }
            }
        }
        val homeIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val resolved = try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.resolveActivity(homeIntent, PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong()))
            } else {
                @Suppress("DEPRECATION")
                pm.resolveActivity(homeIntent, PackageManager.MATCH_DEFAULT_ONLY)
            }
        } catch (_: Exception) {
            null
        }
        return resolved?.activityInfo?.packageName == context.packageName
    }

    fun getDefaultLauncherLabel(): String {
        val homeIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val resolved = try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.resolveActivity(homeIntent, PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong()))
            } else {
                @Suppress("DEPRECATION")
                pm.resolveActivity(homeIntent, PackageManager.MATCH_DEFAULT_ONLY)
            }
        } catch (_: Exception) {
            null
        } ?: return "System Default"
        val resolvedPkg = resolved.activityInfo?.packageName.orEmpty()
        if (resolvedPkg == "android" || resolvedPkg == "com.android.internal.app") {
            return "Not Set (Choose Launcher)"
        }
        val label = try {
            resolved.loadLabel(pm)?.toString()?.trim().orEmpty()
        } catch (_: Exception) {
            ""
        }
        return label.ifEmpty { resolvedPkg.ifEmpty { "System Default" } }
    }

    fun createSetDefaultLauncherIntent(): Intent {
        if (!isDefaultLauncher() && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(RoleManager::class.java)
            if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_HOME)) {
                val roleIntent = try {
                    roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME)
                } catch (_: Exception) {
                    null
                }
                if (roleIntent != null && canResolveActivity(roleIntent)) {
                    return roleIntent
                }
            }
        }
        val homeSettings = Intent(Settings.ACTION_HOME_SETTINGS)
        if (canResolveActivity(homeSettings)) return homeSettings
        val defaultAppsSettings = Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS)
        if (canResolveActivity(defaultAppsSettings)) return defaultAppsSettings
        return Intent(Settings.ACTION_SETTINGS)
    }

    private fun canResolveActivity(intent: Intent): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.resolveActivity(intent, PackageManager.ResolveInfoFlags.of(0L)) != null
            } else {
                @Suppress("DEPRECATION")
                pm.resolveActivity(intent, 0) != null
            }
        } catch (_: Exception) {
            false
        }
    }
}
