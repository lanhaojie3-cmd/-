package com.example.hideclonebadge

import android.os.Bundle
import de.robv.android.xposed.IXposedHookLoadPackage
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.callbacks.XC_LoadPackage

class MainHook : IXposedHookLoadPackage {
    override fun handleLoadPackage(lpparam: XC_LoadPackage.LoadPackageParam) {
        if (lpparam.packageName != "com.miui.home") return

        // 拦截可能的角标设置方法
        XposedBridge.hookAllMethods(
            lpparam.classLoader.loadClass("com.android.launcher3.icons.IconCache"),
            "getIcon",
            object : XC_MethodHook() {
                override fun afterHookedMethod(param: MethodHookParam) {
                    XposedBridge.log("MiuiHome: Icon loaded for ${param.args[0]}")
                }
            }
        )
    }
}
