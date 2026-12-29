package torrentino.core.plugin

import torrentino.plugin.api.PluginProvider
import java.util.ServiceLoader

/** Source of plugin providers, such as the application classpath or a directory with plugin JARs. */
fun interface PluginLoader {
    fun load(): List<PluginProvider>
}

/** Loads providers visible to [classLoader] through [ServiceLoader]. */
class ClasspathPluginLoader(
    private val classLoader: ClassLoader = Thread.currentThread().contextClassLoader,
) : PluginLoader {
    override fun load(): List<PluginProvider> =
        ServiceLoader.load(PluginProvider::class.java, classLoader).toList()
}
