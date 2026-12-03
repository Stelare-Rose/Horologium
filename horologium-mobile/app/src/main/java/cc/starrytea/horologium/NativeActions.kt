package cc.starrytea.horologium

object NativeActions {
    init {
        System.loadLibrary("horologium_lib_android")
    }

    @JvmStatic external fun start(
        basePath: String,
        deviceId: String,
        name: String,
        tagsJson: String,
        projectJson: String?,
        body: String?,
        startTime: String?,
    ): String

    @JvmStatic external fun stop(
        basePath: String,
        deviceId: String,
        name: String?,
        body: String?,
        startTime: String?,
    ): String
}
