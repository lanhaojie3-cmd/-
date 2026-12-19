package com.example.hideclonebadge

import android.content.pm.LauncherApps
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.os.UserHandle
import android.view.View
import android.widget.ImageView
import de.robv.android.xposed.IXposedHookLoadPackage
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.XposedHelpers
import de.robv.android.xposed.callbacks.XC_LoadPackage

class MainHook : IXposedHookLoadPackage {

    override fun handleLoadPackage(lpparam: XC_LoadPackage.LoadPackageParam) {
        hookBadgeApis(lpparam.classLoader)
        hookLauncherDrawables(lpparam.classLoader)
    }

    private fun hookBadgeApis(classLoader: ClassLoader) {
        try {
            XposedHelpers.findAndHookMethod(
                PackageManager::class.java.name,
                classLoader,
                "getUserBadgedIcon",
                Drawable::class.java,
                UserHandle::class.java,
                object : XC_MethodHook() {
                    override fun beforeHookedMethod(param: MethodHookParam) {
                        val icon = param.args[0] as? Drawable
                        if (icon != null) {
                            param.result = icon
                        }
                    }
                }
            )
        } catch (t: Throwable) {
            XposedBridge.log("HideCloneBadge: hook getUserBadgedIcon failed: ${t.message}")
        }

        try {
            XposedBridge.hookAllMethods(
                XposedHelpers.findClass(LauncherApps::class.java.name, classLoader),
                "getBadgedIcon",
                object : XC_MethodHook() {
                    override fun afterHookedMethod(param: MethodHookParam) {
                        // 预留扩展点
                    }
                }
            )
        } catch (t: Throwable) {
            XposedBridge.log("HideCloneBadge: hook getBadgedIcon skipped: ${t.message}")
        }
    }

    private fun hookLauncherDrawables(classLoader: ClassLoader) {
        XposedHelpers.findAndHookMethod(
            View::class.java.name,
            classLoader,
            "setVisibility",
            Int::class.javaPrimitiveType,
            object : XC_MethodHook() {
                override fun beforeHookedMethod(param: MethodHookParam) {
                    val view = param.thisObject as View
                    val desc = view.contentDescription?.toString().orEmpty()
                    val tagStr = view.tag?.toString().orEmpty()
                    if (desc.contains("clone", true) || desc.contains("双开") ||
                        tagStr.contains("clone", true) || tagStr.contains("badge", true)
                    ) {
                        param.args[0] = View.GONE
                    }
                }
            }
        )

        val candidateClasses = listOf(
            "com.android.launcher3.BubbleTextView",
            "com.huawei.android.launcher.common.ui.icon.BaseIconView"
        )
        for (clsName in candidateClasses) {
            val clazz = XposedHelpers.findClassIfExists(clsName, classLoader) ?: continue
            XposedBridge.hookAllMethods(clazz, "onDraw", object : XC_MethodHook() {
                override fun beforeHookedMethod(param: MethodHookParam) {
                    val v = param.thisObject as? ImageView ?: return
                    XposedBridge.log("HideCloneBadge: drawing ${v.javaClass.name}")
                }
            })
        }
    }
}
