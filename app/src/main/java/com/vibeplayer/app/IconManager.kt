package com.vibeplayer.app

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager

enum class AppIcon(val alias: String, val label: String, val previewRes: Int, val enabledByDefault: Boolean = false) {
    BRAND(".IconBrand", "Фирменная градиентная", R.mipmap.ic_launcher, true),
    MATERIAL(".IconMaterial", "Material You монохромная", R.mipmap.ic_launcher_material),
    NEON(".IconNeon", "Неоновая тёмная", R.mipmap.ic_launcher_neon),
    LIGHT(".IconLight", "Минималистичная светлая", R.mipmap.ic_launcher_light)
}

object IconManager {
    private const val PKG = "com.vibeplayer.app"

    private fun component(icon: AppIcon) = ComponentName(PKG, PKG + icon.alias)

    fun current(ctx: Context): AppIcon {
        val pm = ctx.packageManager
        return AppIcon.values().firstOrNull {
            when (pm.getComponentEnabledSetting(component(it))) {
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED -> true
                PackageManager.COMPONENT_ENABLED_STATE_DEFAULT -> it.enabledByDefault
                else -> false
            }
        } ?: AppIcon.BRAND
    }

    fun apply(ctx: Context, target: AppIcon) {
        val pm = ctx.packageManager
        pm.setComponentEnabledSetting(
            component(target),
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
            PackageManager.DONT_KILL_APP
        )
        AppIcon.values().filter { it != target }.forEach {
            pm.setComponentEnabledSetting(
                component(it),
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                PackageManager.DONT_KILL_APP
            )
        }
    }
}
