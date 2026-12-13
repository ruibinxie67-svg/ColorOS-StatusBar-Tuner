package io.colortuner.statusbar

import android.provider.Settings
import android.util.Log
import android.view.View
import android.view.ViewGroup
import io.github.libxposed.api.XposedModule
import io.github.libxposed.api.XposedModuleInterface
import java.util.concurrent.ConcurrentHashMap

class StatusBarTuner : XposedModule() {

    companion object {
        private const val TAG = "ColorTuner"
        private const val SYSTEMUI = "com.android.systemui"
        private const val KEY_SPACING = "colortuner_spacing_dp"
        private const val KEY_SCALE = "colortuner_icon_scale"
        private val processedLoaders = ConcurrentHashMap<ClassLoader, Boolean>()
    }

    override fun onModuleLoaded(param: XposedModuleInterface.ModuleLoadedParam) {
        log(Log.INFO, TAG, "module loaded in process=${param.processName}")
    }

    override fun onPackageLoaded(param: XposedModuleInterface.PackageLoadedParam) {
        if (param.packageName != SYSTEMUI) return

        // 使用官方 API：defaultClassLoader，而不是 classLoader
        val cl = param.defaultClassLoader
        if (processedLoaders.putIfAbsent(cl, true) != null) return

        log(Log.INFO, TAG, "SystemUI loaded, starting adaptive hook engine")

        val candidates = listOf(
            "com.android.systemui.statusbar.phone.NotificationIconContainer",
            "com.oplus.systemui.statusbar.phone.NotificationIconContainer",
            "com.coloros.systemui.statusbar.phone.NotificationIconContainer",
            "com.android.systemui.statusbar.phone.NotificationIconAreaController"
        )

        for (name in candidates) {
            try {
                val clazz = cl.loadClass(name)
                log(Log.INFO, TAG, "candidate found: $name")
                hookCandidate(clazz)
            } catch (_: Throwable) {
                log(Log.DEBUG, TAG, "candidate missing: $name")
            }
        }
    }

    private fun hookCandidate(clazz: Class<*>) {
        val targets = listOf(
            "onMeasure",
            "calculateIconTranslations",
            "calculateIconXTranslations"
        )
        for (m in clazz.declaredMethods) {
            if (m.name !in targets) continue
            try {
                hook(m).intercept { chain ->
                    val result = chain.proceed()
                    if (m.name != "onMeasure") {
                        applyModification(chain.thisObject)
                    }
                    result
                }
                log(Log.INFO, TAG, "HOOKED ${clazz.simpleName}.${m.name}(${m.parameterTypes.joinToString(",")})")
            } catch (t: Throwable) {
                log(Log.WARN, TAG, "hook failed ${clazz.simpleName}.${m.name}: ${t.message}")
            }
        }
    }

    private fun applyModification(thisObject: Any?) {
        val view = thisObject as? View ?: return
        try {
            val cr = view.context.contentResolver
            val spacingDp = Settings.Global.getString(cr, KEY_SPACING)?.toFloatOrNull() ?: 0f
            val scale = Settings.Global.getString(cr, KEY_SCALE)?.toFloatOrNull() ?: 1.0f
            if (spacingDp == 0f && scale == 1.0f) return

            val density = view.resources.displayMetrics.density
            val offsetPx = spacingDp * density
            // 使用安全的类型转换，避免 ClassCastException
            val vg = view as? ViewGroup ?: return
            val count = vg.childCount
            
            for (i in 0 until count) {
                val child = vg.getChildAt(i) ?: continue
                if (offsetPx != 0f) {
                    child.translationX = child.translationX + offsetPx
                }
                if (scale != 1.0f) {
                    child.scaleX = scale
                    child.scaleY = scale
                }
            }
            log(Log.DEBUG, TAG, "modified $count children offsetPx=$offsetPx scale=$scale")
        } catch (t: Throwable) {
            log(Log.WARN, TAG, "applyModification failed: ${t.message}")
        }
    }
}
