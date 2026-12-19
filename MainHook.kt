
import android.view.View
import de.robv.android.xposed.IXposedHookLoadPackage
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.XposedHelpers
import de.robv.android.xposed.callbacks.XC_LoadPackage

class MainHook : IXposedHookLoadPackage {
    override fun handleLoadPackage(lpparam: XC_LoadPackage.LoadPackageParam) {
        if (lpparam.packageName != "com.miui.home") return

        try {
            val clazz = XposedHelpers.findClass("com.android.launcher3.BubbleTextView", lpparam.classLoader)
            XposedBridge.hookAllMethods(clazz, "onDraw", object : XC_MethodHook() {
                override fun beforeHookedMethod(param: MethodHookParam) {
                    val view = param.thisObject as View
                    val desc = view.contentDescription?.toString() ?: ""
                    
                    // 检测是否为双开应用图标
                    if (desc.contains("双开", true) || desc.contains("clone", true)) {
                        // 清除内部角标状态对象，阻止后续绘制
                        try {
                            XposedHelpers.setObjectField(view, "mBadgeInfo", null)
                        } catch (t: Throwable) {
                            // 若字段名被混淆则跳过
                        }
                    }
                }
            })
        } catch (e: Throwable) {
            XposedBridge.log("MiuiHome Hook failed: ${e.message}")
        }
    }
}
