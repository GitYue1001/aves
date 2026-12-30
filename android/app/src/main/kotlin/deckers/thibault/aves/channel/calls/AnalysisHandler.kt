package deckers.thibault.aves.channel.calls

import io.flutter.plugin.common.MethodCall
import io.flutter.plugin.common.MethodChannel

class AnalysisHandler<T>(@Suppress("unused") private val activity: T, @Suppress("unused") private val onAnalysisCompleted: () -> Unit) : MethodChannel.MethodCallHandler {
    override fun onMethodCall(call: MethodCall, result: MethodChannel.Result) {
        when (call.method) {
            "registerCallback" -> result.success(false)
            "startAnalysis" -> result.error("analysis-disabled", "background analysis is disabled", null)
            else -> result.notImplemented()
        }
    }

    fun attachToActivity() {}

    companion object {
        const val CHANNEL = "deckers.thibault/aves/analysis"
    }
}
